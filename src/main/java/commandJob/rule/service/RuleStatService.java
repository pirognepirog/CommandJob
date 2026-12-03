package commandJob.rule.service;

import commandJob.rule.entity.DynamicRuleEntity;
import commandJob.rule.entity.RuleStat;
import commandJob.rule.repository.DynamicRuleRepository;
import commandJob.rule.repository.RuleStatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class RuleStatService {

    private final RuleStatRepository statRepo;
    private final DynamicRuleRepository ruleRepo;

    public RuleStatService(RuleStatRepository statRepo,
                           DynamicRuleRepository ruleRepo) {
        this.statRepo = statRepo;
        this.ruleRepo = ruleRepo;
    }

    @Transactional("rulesTransactionManager")
    public void increment(UUID ruleId) {
        int updated = statRepo.incrementByRuleId(ruleId);
        if (updated > 0) {
            return; // здесь return допустим, так как это ранний выход
        }

        // записи нет — проверяем, существует ли правило
        Optional<DynamicRuleEntity> rule = ruleRepo.findById(ruleId);
        if (rule.isPresent()) {
            RuleStat stat = new RuleStat();
            stat.setRule(rule.get());
            stat.setCount(1);
            statRepo.save(stat);
        }
        // если rule.isEmpty() — просто ничего не делаем, метод завершится сам
    }
}