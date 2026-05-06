package de.syp.test.infrastructure.persistence.repository;

import de.syp.infrastructure.persistence.entity.*;
import de.syp.infrastructure.persistence.repository.RuleRepositoryImpl;
import de.syp.infrastructure.persistence.repository.ModelRepositoryImpl;
import de.syp.infrastructure.persistence.repository.SoftwareVersionRepositoryImpl;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class RuleCacheTest {

    @Inject
    RuleRepositoryImpl ruleRepository;

    @Inject
    ModelRepositoryImpl modelRepository;

    @Inject
    SoftwareVersionRepositoryImpl softwareVersionRepository;

    @BeforeEach
    @Transactional
    public void setup() {
        ModelEntity modelEntity = new ModelEntity();
        modelEntity.setId(1);
        modelEntity.setName("Test");
        modelRepository.persist(modelEntity);

        SoftwareVersionEntity softwareVersionEntity = new SoftwareVersionEntity();
        softwareVersionEntity.setBuild_number(1);
        softwareVersionEntity.setVersion_major(7);
        softwareVersionEntity.setVersion_minor(5);
        softwareVersionEntity.setVersion_patch(0);
        softwareVersionEntity.setChannel(ChannelType.STABLE);
        softwareVersionEntity.setUrl("https://example.com/fw.bin");
        softwareVersionEntity.setModel(modelEntity);
        softwareVersionRepository.persist(softwareVersionEntity);

        RuleEntity ruleEntityReplaced = new RuleEntity();
        ruleEntityReplaced.setUuid(null);
        ruleEntityReplaced.setActive(true);
        ruleEntityReplaced.setDescription("Alt");
        ruleEntityReplaced.setSoftware_version(softwareVersionEntity);
        ruleRepository.persist(ruleEntityReplaced);

        RuleEntity ruleEntity = new RuleEntity();
        ruleEntity.setUuid(null);
        ruleEntity.setActive(false);
        ruleEntity.setDescription("Test");
        ruleEntity.setSoftware_version(softwareVersionEntity);
        ruleEntity.setRule(ruleEntityReplaced);
        ruleRepository.persist(ruleEntity);
    }

    @AfterEach
    @Transactional
    void cleanup(){
        ruleRepository.invalidateCache();
        ruleRepository.deleteAll();
        softwareVersionRepository.deleteAll();
        modelRepository.deleteAll();
    }

    @Test
    void testCacheFirstCall() {

        assertEquals(0, ruleRepository.cacheSize());

        ruleRepository.getRules(1, "stable");

        assertEquals(1, ruleRepository.cacheSize());
        assertTrue(ruleRepository.isCached(1, "stable"));
    }

    @Test
    void testCacheSameCall() {

        ruleRepository.getRules(1, "stable");
        int cacheSizeAfterFirst = ruleRepository.cacheSize();

        ruleRepository.getRules(1, "stable");

        assertEquals(cacheSizeAfterFirst, ruleRepository.cacheSize());
    }

    @Test
    @Transactional
    void testCacheIsInvalidated() {

        ruleRepository.getRules(1, "stable");
        RuleEntity rule = ruleRepository.getRules(1, "stable").getFirst();

        rule.setActive(false);
        ruleRepository.deleteRule(rule.getUuid());

        assertEquals(0, ruleRepository.cacheSize());
    }
}
