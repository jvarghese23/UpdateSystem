package de.syp.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "rule")
public class RuleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID uuid;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private Boolean active;

    @ManyToOne
    @JoinColumn(name = "software_version_build_number")
    private SoftwareVersionEntity software_version;

    @OneToMany(mappedBy = "rule", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<ConditionEntity> conditionEntityList;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "replaces_id")
    private RuleEntity rule;

    @OneToMany(mappedBy = "rule")
    private List<RuleEntity> ruleEntityList;

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(final UUID uuid) {
        this.uuid = uuid;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(final String description) {
        this.description = description;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(final Boolean active) {
        this.active = active;
    }

    public SoftwareVersionEntity getSoftware_version() {
        return software_version;
    }

    public void setSoftware_version(final SoftwareVersionEntity software_version) {
        this.software_version = software_version;
    }

    public List<ConditionEntity> getConditionEntityList() {
        return conditionEntityList;
    }

    public void setConditionEntityList(final List<ConditionEntity> conditionEntityList) {
        this.conditionEntityList = conditionEntityList;
    }

    public RuleEntity getRule() {
        return rule;
    }

    public void setRule(final RuleEntity rule) {
        this.rule = rule;
    }

    public List<RuleEntity> getRuleEntityList() {
        return ruleEntityList;
    }

    public void setRuleEntityList(final List<RuleEntity> ruleEntityList) {
        this.ruleEntityList = ruleEntityList;
    }
}
