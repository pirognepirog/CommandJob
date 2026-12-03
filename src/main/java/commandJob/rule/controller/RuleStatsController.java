package commandJob.rule.controller;

import commandJob.rule.repository.RuleStatRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/rule")
public class RuleStatsController {

    private final RuleStatRepository repo;

    public RuleStatsController(RuleStatRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/stats")
    public Map<String, List<Map<String, String>>> stats() {
        List<Map<String, String>> stats = repo.findAllWithCounts().stream()
                .map(v -> Map.of(
                        "rule_id", v.getRuleId().toString(),
                        "count", String.valueOf(v.getCount())))
                .toList();
        return Map.of("stats", stats);
    }
}