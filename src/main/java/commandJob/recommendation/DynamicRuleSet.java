package commandJob.recommendation;

import commandJob.dto.RecommendationDto;
import commandJob.rule.entity.DynamicRuleEntity;
import commandJob.rule.model.RuleQuery;
import commandJob.rule.repository.DynamicRuleRepository;
import commandJob.rule.service.RuleStatService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class DynamicRuleSet implements RecommendationRuleSet {

    private final DynamicRuleRepository ruleRepo;
    private final RuleStatService ruleStatService;
    private final JdbcTemplate h2Jdbc;
    private final ObjectMapper mapper = new ObjectMapper();

    public DynamicRuleSet(DynamicRuleRepository ruleRepo,
                          RuleStatService ruleStatService,
                          @Qualifier("recommendationsJdbcTemplate") JdbcTemplate h2Jdbc) {
        this.ruleRepo = ruleRepo;
        this.ruleStatService = ruleStatService;
        this.h2Jdbc = h2Jdbc;
    }

    @Override
    public Optional<RecommendationDto> check(UUID userId) {
        List<DynamicRuleEntity> rules = ruleRepo.findAll();
        for (DynamicRuleEntity rule : rules) {
            if (matches(rule, userId)) {
                ruleStatService.increment(rule.getId());
                return Optional.of(new RecommendationDto(
                        rule.getProductId(),
                        rule.getProductName(),
                        rule.getProductText()));
            }
        }
        return Optional.empty();
    }

    private boolean matches(DynamicRuleEntity rule, UUID userId) {
        try {
            List<RuleQuery> queries = mapper.readValue(
                    rule.getRuleJson(),
                    new TypeReference<List<RuleQuery>>() {});

            for (RuleQuery q : queries) {
                // Подставляем userId + аргументы правила в SQL
                Object[] params = buildParams(userId, q.getArguments());

                Integer count = h2Jdbc.queryForObject(q.getQuery(), Integer.class, params);
                if (count == null) count = 0;

                boolean ok = q.isNegate() ? count == 0 : count > 0;
                if (!ok) return false;
            }
            return !queries.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    private Object[] buildParams(UUID userId, List<String> args) {
        int extra = args == null ? 0 : args.size();
        Object[] params = new Object[1 + extra];
        params[0] = userId;
        if (args != null) {
            for (int i = 0; i < args.size(); i++) {
                params[i + 1] = args.get(i);
            }
        }
        return params;
    }
}