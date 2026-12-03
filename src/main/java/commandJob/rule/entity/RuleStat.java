package commandJob.rule.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "rule_stats")
public class RuleStat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rule_id", nullable = false, unique = true)
    private DynamicRuleEntity rule;

    @Column(name = "count", nullable = false)
    private long count = 0;

    // getters/setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public DynamicRuleEntity getRule() {
        return rule;
    }

    public void setRule(DynamicRuleEntity rule) {
        this.rule = rule;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }
}