package br.com.juliano.goals_backend.service;

import br.com.juliano.goals_backend.model.Contribution;
import br.com.juliano.goals_backend.model.Goal;
import br.com.juliano.goals_backend.model.CategoriaMeta;
import br.com.juliano.goals_backend.model.StatusMeta;
import br.com.juliano.goals_backend.repository.ContributionRepository;
import br.com.juliano.goals_backend.repository.GoalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Testes unitários do GoalService cobrindo todos os casos de borda definidos no CONTEXT.md.
 *
 * Clock.fixed() é usado para controlar o "hoje" de forma determinística:
 * → "hoje" fixado em 2026-07-11 para todos os testes.
 *
 * GoalRepository e ContributionRepository são mockados com Mockito
 * para isolar completamente a lógica do service.
 */
@ExtendWith(MockitoExtension.class)
class GoalServiceTest {

    // "Hoje" fixo para todos os testes — determinístico e controlável
    private static final LocalDate HOJE = LocalDate.of(2026, 7, 11);
    private static final Clock CLOCK_FIXO = Clock.fixed(
            Instant.from(HOJE.atStartOfDay(ZoneId.systemDefault())),
            ZoneId.systemDefault()
    );

    @Mock
    private GoalRepository goalRepository;

    @Mock
    private ContributionRepository contributionRepository;

    @InjectMocks
    private GoalService goalService;

    @BeforeEach
    void configurarClock() {
        // Injeta o Clock fixo no service via reflection (campo privado final injetado pelo construtor)
        // O @InjectMocks do Mockito usa o construtor — mas Clock não é mock, então precisamos
        // criar o service manualmente com o clock fixo.
        goalService = new GoalService(goalRepository, contributionRepository, CLOCK_FIXO);
    }

    // =========================================================================
    // calculateProgress
    // =========================================================================

    @Nested
    @DisplayName("calculateProgress — cálculo de progresso percentual")
    class CalculateProgressTest {

        @Test
        @DisplayName("Deve retornar 0% quando valorAtual é zero (meta sem aportes)")
        void semAportes_deveRetornarZero() {
            BigDecimal progresso = goalService.calculateProgress(BigDecimal.ZERO, new BigDecimal("10000"));
            assertThat(progresso).isEqualByComparingTo("0.00");
        }

        @Test
        @DisplayName("Deve calcular progresso com 2 casas decimais (HALF_UP)")
        void progressoParcial_deveArredondarCorretamente() {
            // 3333.33 / 10000 * 100 = 33.3333 → arredondado para 33.33
            BigDecimal progresso = goalService.calculateProgress(
                    new BigDecimal("3333.33"), new BigDecimal("10000.00"));
            assertThat(progresso).isEqualByComparingTo("33.33");
        }

        @Test
        @DisplayName("Deve retornar 100% quando valorAtual igual ao valorAlvo")
        void metaConcluida_deveRetornar100() {
            BigDecimal progresso = goalService.calculateProgress(
                    new BigDecimal("10000"), new BigDecimal("10000"));
            assertThat(progresso).isEqualByComparingTo("100.00");
        }

        @Test
        @DisplayName("Deve retornar mais de 100% quando valorAtual supera valorAlvo")
        void valorAcimaDaMeta_deveRetornarAcimaDE100() {
            BigDecimal progresso = goalService.calculateProgress(
                    new BigDecimal("12000"), new BigDecimal("10000"));
            assertThat(progresso).isGreaterThan(new BigDecimal("100"));
        }

        @Test
        @DisplayName("Deve retornar 0% se valorAlvo for zero (tratamento defensivo)")
        void valorAlvoZero_deveRetornarZeroDefensivamente() {
            BigDecimal progresso = goalService.calculateProgress(BigDecimal.ZERO, BigDecimal.ZERO);
            assertThat(progresso).isEqualByComparingTo("0.00");
        }
    }

    // =========================================================================
    // calculateStatus
    // =========================================================================

    @Nested
    @DisplayName("calculateStatus — status derivado da meta")
    class CalculateStatusTest {

        @Test
        @DisplayName("Deve retornar CONCLUIDA quando valorAtual >= valorAlvo")
        void valorAtualIgualAlvo_deveConcluir() {
            StatusMeta status = goalService.calculateStatus(
                    new BigDecimal("10000"), new BigDecimal("10000"),
                    HOJE.plusMonths(6));
            assertThat(status).isEqualTo(StatusMeta.CONCLUIDA);
        }

        @Test
        @DisplayName("Deve retornar CONCLUIDA mesmo com dataAlvo no passado se valorAtual >= valorAlvo")
        void valorAtualAtingido_deveSerConcluidaMesmoVencida() {
            LocalDate dataPassada = HOJE.minusMonths(2);
            StatusMeta status = goalService.calculateStatus(
                    new BigDecimal("10000"), new BigDecimal("10000"), dataPassada);
            // CONCLUIDA tem prioridade sobre ATRASADA
            assertThat(status).isEqualTo(StatusMeta.CONCLUIDA);
        }

        @Test
        @DisplayName("Deve retornar ATRASADA quando hoje > dataAlvo e meta não concluída")
        void dataAlvoPassada_deveSerAtrasada() {
            LocalDate dataPassada = HOJE.minusDays(1);
            StatusMeta status = goalService.calculateStatus(
                    new BigDecimal("5000"), new BigDecimal("10000"), dataPassada);
            assertThat(status).isEqualTo(StatusMeta.ATRASADA);
        }

        @Test
        @DisplayName("Deve retornar EM_ANDAMENTO quando há progresso e prazo futuro")
        void progressoNormal_deveSerEmAndamento() {
            StatusMeta status = goalService.calculateStatus(
                    new BigDecimal("5000"), new BigDecimal("10000"),
                    HOJE.plusMonths(3));
            assertThat(status).isEqualTo(StatusMeta.EM_ANDAMENTO);
        }

        @Test
        @DisplayName("Deve retornar EM_ANDAMENTO quando meta sem aportes e prazo futuro")
        void semAportes_prazoFuturo_deveSerEmAndamento() {
            StatusMeta status = goalService.calculateStatus(
                    BigDecimal.ZERO, new BigDecimal("10000"),
                    HOJE.plusMonths(12));
            assertThat(status).isEqualTo(StatusMeta.EM_ANDAMENTO);
        }
    }

    // =========================================================================
    // calcularSugestaoAporteMensal
    // =========================================================================

    @Nested
    @DisplayName("calcularSugestaoAporteMensal — sugestão de aporte mensal")
    class SugestaoAporteTest {

        @Test
        @DisplayName("Deve retornar null quando mesesRestantes <= 0 (meta vencida)")
        void metaVencida_deveRetornarNull() {
            LocalDate dataPassada = HOJE.minusMonths(1);
            BigDecimal sugestao = goalService.calcularSugestaoAporteMensal(
                    new BigDecimal("5000"), new BigDecimal("10000"), HOJE, dataPassada);
            assertThat(sugestao).isNull();
        }

        @Test
        @DisplayName("Deve retornar null quando dataAlvo é no mesmo mês (0 meses restantes)")
        void mesmsMes_deveRetornarNull() {
            // ChronoUnit.MONTHS.between(hoje, hoje) == 0
            BigDecimal sugestao = goalService.calcularSugestaoAporteMensal(
                    new BigDecimal("5000"), new BigDecimal("10000"), HOJE, HOJE);
            assertThat(sugestao).isNull();
        }

        @Test
        @DisplayName("Deve retornar zero quando meta já concluída (valorRestante <= 0)")
        void metaJaConcluida_deveRetornarZero() {
            BigDecimal sugestao = goalService.calcularSugestaoAporteMensal(
                    new BigDecimal("10000"), new BigDecimal("10000"),
                    HOJE, HOJE.plusMonths(6));
            assertThat(sugestao).isEqualByComparingTo(BigDecimal.ZERO);
        }

        @Test
        @DisplayName("Deve calcular sugestão corretamente: (10000 - 4000) / 6 meses = 1000.00")
        void calculoCorreto() {
            BigDecimal sugestao = goalService.calcularSugestaoAporteMensal(
                    new BigDecimal("4000"), new BigDecimal("10000"),
                    HOJE, HOJE.plusMonths(6));
            assertThat(sugestao).isEqualByComparingTo("1000.00");
        }
    }

    // =========================================================================
    // getProjection — casos de borda
    // =========================================================================

    @Nested
    @DisplayName("getProjection — projeção de conclusão")
    class GetProjectionTest {

        private Goal criarMeta(BigDecimal valorAlvo, BigDecimal valorAtual, LocalDate dataAlvo) {
            Goal goal = new Goal("Meta Teste", valorAlvo, dataAlvo, CategoriaMeta.OUTRO);
            goal.setValorAtual(valorAtual);
            return goal;
        }

        private Contribution criarAporte(Goal goal, BigDecimal valor, LocalDate data) {
            return new Contribution(goal, valor, data, null);
        }

        @Test
        @DisplayName("Deve retornar dadosInsuficientes=true quando não há aportes")
        void semAportes_dadosInsuficientes() {
            Goal goal = criarMeta(new BigDecimal("10000"), BigDecimal.ZERO, HOJE.plusMonths(12));
            when(goalRepository.findById(1L)).thenReturn(Optional.of(goal));
            when(contributionRepository.findByGoalIdAndDataAfter(1L, HOJE.minusMonths(3)))
                    .thenReturn(List.of());
            when(contributionRepository.findByGoalIdOrderByDataDesc(1L))
                    .thenReturn(List.of());

            var projecao = goalService.getProjection(1L);

            assertThat(projecao.dadosInsuficientes()).isTrue();
            assertThat(projecao.dataEstimadaConclusao()).isNull();
            assertThat(projecao.mediaAporteMensal()).isNull();
        }

        @Test
        @DisplayName("Deve retornar mesesRestantes=0 e dadosInsuficientes=false quando meta já concluída")
        void metaJaConcluida_mesesRestantesZero() {
            Goal goal = criarMeta(new BigDecimal("10000"), new BigDecimal("10000"), HOJE.plusMonths(6));
            when(goalRepository.findById(1L)).thenReturn(Optional.of(goal));
            // contribuições recentes para calcular média
            List<Contribution> aportes = List.of(
                    criarAporte(goal, new BigDecimal("3000"), HOJE.minusMonths(2)),
                    criarAporte(goal, new BigDecimal("4000"), HOJE.minusMonths(1)),
                    criarAporte(goal, new BigDecimal("3000"), HOJE)
            );
            when(contributionRepository.findByGoalIdAndDataAfter(1L, HOJE.minusMonths(3)))
                    .thenReturn(aportes);

            var projecao = goalService.getProjection(1L);

            assertThat(projecao.dadosInsuficientes()).isFalse();
            assertThat(projecao.mesesRestantes()).isEqualTo(0L);
            assertThat(projecao.sugestaoAporteMensal()).isNull(); // concluída → sem sugestão
        }

        @Test
        @DisplayName("Deve projetar data estimada com base na média dos últimos 3 meses")
        void projecaoComHistorico3Meses() {
            // valorAlvo=10000, valorAtual=7000, restante=3000, média=3000/3=1000/mês → ~3 meses
            Goal goal = criarMeta(new BigDecimal("10000"), new BigDecimal("7000"), HOJE.plusMonths(12));
            when(goalRepository.findById(1L)).thenReturn(Optional.of(goal));
            List<Contribution> aportes = List.of(
                    criarAporte(goal, new BigDecimal("1000"), HOJE.minusMonths(2)),
                    criarAporte(goal, new BigDecimal("1000"), HOJE.minusMonths(1)),
                    criarAporte(goal, new BigDecimal("1000"), HOJE)
            );
            when(contributionRepository.findByGoalIdAndDataAfter(1L, HOJE.minusMonths(3)))
                    .thenReturn(aportes);

            var projecao = goalService.getProjection(1L);

            assertThat(projecao.dadosInsuficientes()).isFalse();
            assertThat(projecao.mesesRestantes()).isEqualTo(3L);
            assertThat(projecao.dataEstimadaConclusao()).isEqualTo(HOJE.plusMonths(3));
            assertThat(projecao.mediaAporteMensal()).isEqualByComparingTo("1000.00");
        }
    }
}
