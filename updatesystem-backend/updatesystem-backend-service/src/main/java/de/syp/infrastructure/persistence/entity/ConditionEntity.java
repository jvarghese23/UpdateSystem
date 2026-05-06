package de.syp.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "condition")
public class ConditionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID uuid;

    @Column(nullable = false)
    private String attribute;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private OperatorType operator;

    @Column(nullable = false)
    private String value;

    @ManyToOne
    @JoinColumn(name = "rule_id")
        private RuleEntity rule;

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(final UUID uuid) {
        this.uuid = uuid;
    }

    public String getAttribute() {
        return attribute;
    }

    public void setAttribute(final String attribute) {
        this.attribute = attribute;
    }

    public OperatorType getOperator() {
        return operator;
    }

    public void setOperator(final OperatorType operator) {
        this.operator = operator;
    }

    public String getValue() {
        return value;
    }

    public void setValue(final String value) {
        this.value = value;
    }

    public RuleEntity getRule() {
        return rule;
    }

    public void setRule(final RuleEntity rule) {
        this.rule = rule;
    }
}
