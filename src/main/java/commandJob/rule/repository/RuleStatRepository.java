package commandJob.rule.repository;

import commandJob.rule.entity.RuleStat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface RuleStatRepository extends JpaRepository<RuleStat, Long> {

    @Modifying
    @Query("UPDATE RuleStat s SET s.count = s.count + 1 WHERE s.rule.id = :ruleId")
    int incrementByRuleId(@Param("ruleId") UUID ruleId);

    @Query("""
        SELECT r.id AS ruleId, COALESCE(s.count, 0) AS count
        FROM DynamicRuleEntity r
        LEFT JOIN RuleStat s ON s.rule.id = r.id
        """)
    java.util.List<RuleStatView> findAllWithCounts();

    interface RuleStatView {
        UUID getRuleId();
        Long getCount();
    }

}