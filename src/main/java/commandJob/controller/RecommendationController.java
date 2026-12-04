package commandJob.controller;

import commandJob.dto.RecommendationDto;
import commandJob.recommendation.RecommendationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/recommendation")
public class RecommendationController {

    private final RecommendationService service;

    public RecommendationController(RecommendationService service) {
        this.service = service;
    }

    @GetMapping("/{user_id}")
    public ResponseEntity<List<RecommendationDto>> getRecommendations(
            @PathVariable("user_id") UUID userId,
            Authentication auth) {

        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {
            // Проверяем, что username из Security соответствует user_id из пути
            // Для этого нужно узнать username для userId из H2
            String usernameForId = "" /* запрос в H2 */;
            if (!auth.getName().equals(usernameForId)) {
                return ResponseEntity.status(403).build();
            }
        }

        List<RecommendationDto> result = service.getRecommendations(userId);
        if (result.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(result);
    }
}