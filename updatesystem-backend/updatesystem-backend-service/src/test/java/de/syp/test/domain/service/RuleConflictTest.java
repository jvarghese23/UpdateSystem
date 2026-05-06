package de.syp.test.domain.service;

import de.syp.domain.service.RuleService;
import de.syp.infrastructure.persistence.entity.*;
import de.syp.infrastructure.persistence.repository.ModelRepositoryImpl;
import de.syp.infrastructure.persistence.repository.RuleRepositoryImpl;
import de.syp.infrastructure.persistence.repository.SoftwareVersionRepositoryImpl;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class RuleConflictTest {

    @Inject
    RuleService ruleService;

    @Inject
    RuleRepositoryImpl ruleRepository;

    @Inject
    ModelRepositoryImpl modelRepository;

    @Inject
    SoftwareVersionRepositoryImpl softwareVersionRepository;

    @BeforeEach
    @Transactional
    public void setup(){
        ModelEntity model = new ModelEntity();
        model.setId(1);
        model.setName("Test");
        modelRepository.persist(model);

        SoftwareVersionEntity softwareVersion = new SoftwareVersionEntity();
        softwareVersion.setBuild_number(1);
        softwareVersion.setVersion_major(7);
        softwareVersion.setVersion_minor(5);
        softwareVersion.setVersion_patch(0);
        softwareVersion.setChannel(ChannelType.STABLE);
        softwareVersion.setUrl("https://example.com/fw.bin");
        softwareVersion.setModel(model);
        softwareVersionRepository.persist(softwareVersion);

        RuleEntity rule = new RuleEntity();
        rule.setUuid(null);
        rule.setActive(true);
        rule.setDescription("Test");
        rule.setSoftware_version(softwareVersion);

        List<ConditionEntity> conditionList = new ArrayList<>();
        ConditionEntity condition = new ConditionEntity();
        condition.setUuid(null);
        condition.setAttribute("Provider");
        condition.setOperator(OperatorType.EQUALS);
        condition.setValue("Telekom");
        condition.setRule(rule);
        conditionList.add(condition);

        rule.setConditionEntityList(conditionList);
        ruleRepository.persist(rule);
    }

    @AfterEach
    @Transactional
    public void cleanup(){
        ruleRepository.deleteAll();
        softwareVersionRepository.deleteAll();
        modelRepository.deleteAll();
    }

    @Test
    public void conflict(){
        RuleEntity rule = new RuleEntity();
        rule.setUuid(null);
        rule.setActive(true);
        rule.setDescription("Test");

        List<ConditionEntity> conditionList = new ArrayList<>();
        ConditionEntity condition = new ConditionEntity();
        condition.setUuid(null);
        condition.setAttribute("Country");
        condition.setOperator(OperatorType.EQUALS);
        condition.setValue("Germany");
        condition.setRule(rule);
        conditionList.add(condition);

        rule.setConditionEntityList(conditionList);

        assertTrue(ruleService.hasRuleConflict(rule, 1));
    }

    @Test
    public void noConflictDuplicate(){
        RuleEntity rule = new RuleEntity();
        rule.setUuid(null);
        rule.setActive(true);
        rule.setDescription("Test");

        List<ConditionEntity> conditionList = new ArrayList<>();
        ConditionEntity condition = new ConditionEntity();
        condition.setUuid(null);
        condition.setAttribute("Provider");
        condition.setOperator(OperatorType.EQUALS);
        condition.setValue("Telekom");
        condition.setRule(rule);
        conditionList.add(condition);

        rule.setConditionEntityList(conditionList);

        assertFalse(ruleService.hasRuleConflict(rule, 1));
    }

    @Test
    public void noConflictMoreCond(){
        RuleEntity rule = new RuleEntity();
        rule.setUuid(null);
        rule.setActive(true);
        rule.setDescription("Test");

        List<ConditionEntity> conditionList = new ArrayList<>();
        ConditionEntity condition1 = new ConditionEntity();
        condition1.setUuid(null);
        condition1.setAttribute("Country");
        condition1.setOperator(OperatorType.EQUALS);
        condition1.setValue("Germany");
        condition1.setRule(rule);

        ConditionEntity condition2 = new ConditionEntity();
        condition2.setUuid(null);
        condition2.setAttribute("Provider");
        condition2.setOperator(OperatorType.NOT_EQUALS);
        condition2.setValue("Telekom");
        condition2.setRule(rule);

        conditionList.add(condition1);
        conditionList.add(condition2);

        rule.setConditionEntityList(conditionList);

        assertFalse(ruleService.hasRuleConflict(rule, 1));
    }
}
