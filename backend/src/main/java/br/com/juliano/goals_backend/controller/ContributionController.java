package br.com.juliano.goals_backend.controller;

import br.com.juliano.goals_backend.dto.request.ContributionRequestDTO;
import br.com.juliano.goals_backend.dto.response.ContributionResponseDTO;
import br.com.juliano.goals_backend.service.ContributionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Endpoints de aportes vinculados a uma meta.
 *
 * POST /api/goals/{goalId}/contributions → registra aporte (201 + Location)
 * GET  /api/goals/{goalId}/contributions → lista aportes da meta
 */
@RestController
@RequestMapping("/api/goals/{goalId}/contributions")
public class ContributionController {

    private final ContributionService contributionService;

    public ContributionController(ContributionService contributionService) {
        this.contributionService = contributionService;
    }

    @PostMapping
    public ResponseEntity<ContributionResponseDTO> addContribution(
            @PathVariable Long goalId,
            @Valid @RequestBody ContributionRequestDTO dto) {

        ContributionResponseDTO created = contributionService.addContribution(goalId, dto);

        // Location aponta para a lista de aportes da meta (não há endpoint de aporte individual)
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .build()
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public ResponseEntity<List<ContributionResponseDTO>> listByGoal(@PathVariable Long goalId) {
        return ResponseEntity.ok(contributionService.listByGoal(goalId));
    }
}
