package de.syp.test.api.rest;

import de.syp.api.rest.RuleEndpoint;
import de.syp.infrastructure.persistence.entity.*;
import de.syp.infrastructure.persistence.repository.ModelRepositoryImpl;
import de.syp.infrastructure.persistence.repository.RuleRepositoryImpl;
import de.syp.infrastructure.persistence.repository.SoftwareVersionRepositoryImpl;
import de.syp.spec.dto.ConditionInput;
import de.syp.spec.dto.RuleInput;
import de.syp.spec.dto.ToggleRuleActiveRequest;
import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

@QuarkusTest
@TestHTTPEndpoint(RuleEndpoint.class)
public class RuleIntegrationTest {

    @Inject
    ModelRepositoryImpl modelRepository;

    @Inject
    SoftwareVersionRepositoryImpl softwareVersionRepository;

    @Inject
    RuleRepositoryImpl ruleRepository;

    private UUID id;
    private UUID idReplaced;

    @BeforeEach
    @Transactional
    public void setup(){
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

        List<ConditionEntity> conditionEntityList = new ArrayList<>();
        ConditionEntity conditionEntity = new ConditionEntity();
        conditionEntity.setUuid(null);
        conditionEntity.setAttribute("Provider");
        conditionEntity.setOperator(OperatorType.EQUALS);
        conditionEntity.setValue("Telekom");
        conditionEntity.setRule(ruleEntity);
        conditionEntityList.add(conditionEntity);

        ruleEntity.setConditionEntityList(conditionEntityList);
        ruleRepository.persist(ruleEntity);

        this.id = ruleEntity.getUuid();
        this.idReplaced = ruleEntityReplaced.getUuid();
    }

    @AfterEach
    @Transactional
    void cleanup(){
        ruleRepository.deleteAll();
        softwareVersionRepository.deleteAll();
        modelRepository.deleteAll();
    }

    @Test
    void testGetAllRules(){
        given()
                .pathParam("modelId", 1)
                .pathParam("buildNr", 1)
                .when()
                .get()
                .then()
                .statusCode(200);
    }

    @Test
    void testFindById(){
        given()
                .pathParam("modelId", 1)
                .pathParam("buildNr", 1)
                .pathParam("id", id)
                .when()
                .get("/{id}")
                .then()
                .statusCode(200)
                .body("id", is(id.toString()));
    }

    @Test
    void testCreate(){
        RuleInput ruleInput = new RuleInput();
        ruleInput.setDescription("neue Regel");

        List<ConditionInput> conditionInputList = new ArrayList<>();
        ConditionInput conditionInput = new ConditionInput();
        conditionInput.setAttribute("Provider");
        conditionInput.setOperator(ConditionInput.OperatorEnum.EQUALS);
        conditionInput.setValue("Telekom");
        conditionInputList.add(conditionInput);

        ruleInput.setConditions(conditionInputList);

        given()
                .contentType(ContentType.JSON)
                .body(ruleInput)
                .pathParam("modelId", 1)
                .pathParam("buildNr", 1)
                .when()
                .post()
                .then()
                .statusCode(201)
                .body("active", is(false));
    }

    @Test
    void testToggle(){
        ToggleRuleActiveRequest toggleRuleActiveRequest = new ToggleRuleActiveRequest();
        toggleRuleActiveRequest.setActive(true);

        given()
                .contentType(ContentType.JSON)
                .body(toggleRuleActiveRequest)
                .pathParam("modelId", 1)
                .pathParam("buildNr", 1)
                .pathParam("id", id)
                .when()
                .patch("/{id}")
                .then()
                .statusCode(200)
                .body("active", is(true));

        given()
                .pathParam("modelId", 1)
                .pathParam("buildNr", 1)
                .pathParam("id", idReplaced)
                .when()
                .get("/{id}")
                .then()
                .statusCode(404);
    }

    @Test
    void testDelete(){
        given()
                .pathParam("modelId", 1)
                .pathParam("buildNr", 1)
                .pathParam("id", id)
                .when()
                .delete("/{id}")
                .then()
                .statusCode(204);

        given()
                .pathParam("modelId", 1)
                .pathParam("buildNr", 1)
                .pathParam("id", id)
                .when()
                .get("/{id}")
                .then()
                .statusCode(404);
    }
}
