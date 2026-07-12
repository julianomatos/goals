package br.com.juliano.goals_backend.controller;

import br.com.juliano.goals_backend.dto.request.GoalRequestDTO;
import br.com.juliano.goals_backend.dto.response.GoalResponseDTO;
import br.com.juliano.goals_backend.dto.response.ProjectionResponseDTO;
import br.com.juliano.goals_backend.service.GoalService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Endpoints de metas financeiras.
 *
 * GET    /api/goals              → lista todas as metas
 * POST   /api/goals              → cria nova meta (201 + Location)
 * GET    /api/goals/{id}         → detalhe de uma meta
 * PUT    /api/goals/{id}         → atualiza uma meta
 * DELETE /api/goals/{id}         → remove uma meta (204)
 * GET    /api/goals/{id}/projection → projeção de conclusão + sugestão de aporte
 */
@RestController
@RequestMapping("/api/goals")
public class GoalController {

    private final GoalService goalService;

    public GoalController(GoalService goalService) {
        this.goalService = goalService;
    }

    @GetMapping
    public ResponseEntity<List<GoalResponseDTO>> listAll() {
        return ResponseEntity.ok(goalService.listAll());
    }

    @PostMapping
    public ResponseEntity<GoalResponseDTO> create(@Valid @RequestBody GoalRequestDTO dto) {
        GoalResponseDTO created = goalService.create(dto);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GoalResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(goalService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GoalResponseDTO> update(@PathVariable Long id,
                                                   @Valid @RequestBody GoalRequestDTO dto) {
        return ResponseEntity.ok(goalService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        goalService.delete(id);
        return ResponseEntity.noContent().build(); // 204
    }

    @GetMapping("/{id}/projection")
    public ResponseEntity<ProjectionResponseDTO> getProjection(@PathVariable Long id) {
        return ResponseEntity.ok(goalService.getProjection(id));
    }
}
