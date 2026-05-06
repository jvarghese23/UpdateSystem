package de.syp.domain.repository;

import de.syp.infrastructure.persistence.entity.RuleEntity;

import java.util.List;
import java.util.UUID;

public interface RuleRepository {

    List<RuleEntity> listAllRules(Integer modelId, Integer buildNr, Boolean active);
    List<RuleEntity> getRules(Integer modelId, String channel);
    RuleEntity findRuleById(UUID id);
    RuleEntity createRule(RuleEntity ruleEntity);
    RuleEntity toggleRuleActive(UUID id, Boolean active);
    boolean deleteRule(UUID id);
}
