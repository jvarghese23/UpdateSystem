package de.syp.test.api.rest;

import de.syp.api.rest.DeviceEndpoint;
import de.syp.infrastructure.persistence.entity.*;
import de.syp.infrastructure.persistence.repository.ModelRepositoryImpl;
import de.syp.infrastructure.persistence.repository.RuleRepositoryImpl;
import de.syp.infrastructure.persistence.repository.SoftwareVersionRepositoryImpl;
import de.syp.spec.dto.PollForUpdatesRequest;
import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

@QuarkusTest
@TestHTTPEndpoint(DeviceEndpoint.class)
public class DeviceIntegrationTest {

    @Inject
    ModelRepositoryImpl modelRepository;

    @Inject
    SoftwareVersionRepositoryImpl softwareVersionRepository;

    @Inject
    RuleRepositoryImpl ruleRepository;

    @BeforeEach
    @Transactional
    public void setup(){
        ModelEntity modelUpd = new ModelEntity();
        modelUpd.setId(1);
        modelUpd.setName("Test");

        ModelEntity modelNoUpd = new ModelEntity();
        modelNoUpd.setId(2);
        modelNoUpd.setName("No Update");

        modelRepository.persist(modelUpd);
        modelRepository.persist(modelNoUpd);

        SoftwareVersionEntity softwareVersion1 = new SoftwareVersionEntity();
        softwareVersion1.setBuild_number(1);
        softwareVersion1.setVersion_major(7);
        softwareVersion1.setVersion_minor(5);
        softwareVersion1.setVersion_patch(0);
        softwareVersion1.setChannel(ChannelType.STABLE);
        softwareVersion1.setUrl("https://example.com/fw.bin");
        softwareVersion1.setModel(modelUpd);

        SoftwareVersionEntity softwareVersion2 = new SoftwareVersionEntity();
        softwareVersion2.setBuild_number(2);
        softwareVersion2.setVersion_major(7);
        softwareVersion2.setVersion_minor(5);
        softwareVersion2.setVersion_patch(0);
        softwareVersion2.setChannel(ChannelType.STABLE);
        softwareVersion2.setUrl("https://example.com/fw.bin");
        softwareVersion2.setModel(modelUpd);

        softwareVersionRepository.persist(softwareVersion1);
        softwareVersionRepository.persist(softwareVersion2);

        RuleEntity rule1 = new RuleEntity();
        rule1.setUuid(null);
        rule1.setActive(true);
        rule1.setDescription("Test");
        rule1.setSoftware_version(softwareVersion1);

        RuleEntity rule2 = new RuleEntity();
        rule2.setUuid(null);
        rule2.setActive(true);
        rule2.setDescription("Test");
        rule2.setSoftware_version(softwareVersion2);

        List<ConditionEntity> conditionEntityList1 = new ArrayList<>();
        ConditionEntity condition1 = new ConditionEntity();
        condition1.setUuid(null);
        condition1.setAttribute("Provider");
        condition1.setOperator(OperatorType.EQUALS);
        condition1.setValue("Telekom");
        condition1.setRule(rule1);

        ConditionEntity condition2 = new ConditionEntity();
        condition2.setUuid(null);
        condition2.setAttribute("Country");
        condition2.setOperator(OperatorType.EQUALS);
        condition2.setValue("Germany");
        condition2.setRule(rule1);

        conditionEntityList1.add(condition1);
        conditionEntityList1.add(condition2);

        rule1.setConditionEntityList(conditionEntityList1);

        List<ConditionEntity> conditionEntityList2 = new ArrayList<>();
        ConditionEntity condition3 = new ConditionEntity();
        condition3.setUuid(null);
        condition3.setAttribute("Provider");
        condition3.setOperator(OperatorType.EQUALS);
        condition3.setValue("Telekom");
        condition3.setRule(rule2);

        conditionEntityList2.add(condition3);

        rule2.setConditionEntityList(conditionEntityList2);

        ruleRepository.persist(rule1);
        ruleRepository.persist(rule2);
    }

    @AfterEach
    @Transactional
    public void cleanup(){
        ruleRepository.deleteAll();
        softwareVersionRepository.deleteAll();
        modelRepository.deleteAll();
    }

    @Test
    public void updateMaxCond(){
        PollForUpdatesRequest pollForUpdatesRequest = new PollForUpdatesRequest();
        pollForUpdatesRequest.setModelId(1);
        pollForUpdatesRequest.setChannel(PollForUpdatesRequest.ChannelEnum.STABLE);
        pollForUpdatesRequest.setCurrentBuildNr(0);

        Map<String, String> attributes = new HashMap<>();
        attributes.put("Provider", "Telekom");
        attributes.put("Country", "Germany");

        pollForUpdatesRequest.setAttributes(attributes);

        given()
                .contentType(ContentType.JSON)
                .body(pollForUpdatesRequest)
                .when()
                .post()
                .then()
                .statusCode(200)
                .body("buildNr", is(1));
    }

    @Test
    public void updateMinCond(){
        PollForUpdatesRequest pollForUpdatesRequest = new PollForUpdatesRequest();
        pollForUpdatesRequest.setModelId(1);
        pollForUpdatesRequest.setChannel(PollForUpdatesRequest.ChannelEnum.STABLE);
        pollForUpdatesRequest.setCurrentBuildNr(0);

        Map<String, String> attributes = new HashMap<>();
        attributes.put("Provider", "Telekom");

        pollForUpdatesRequest.setAttributes(attributes);

        given()
                .contentType(ContentType.JSON)
                .body(pollForUpdatesRequest)
                .when()
                .post()
                .then()
                .statusCode(200)
                .body("buildNr", is(2));
    }

    @Test
    public void noUpdateCurrentBuildNr(){
        PollForUpdatesRequest pollForUpdatesRequest = new PollForUpdatesRequest();
        pollForUpdatesRequest.setModelId(1);
        pollForUpdatesRequest.setChannel(PollForUpdatesRequest.ChannelEnum.STABLE);
        pollForUpdatesRequest.setCurrentBuildNr(1);

        Map<String, String> attributes = new HashMap<>();
        attributes.put("Provider", "Telekom");
        attributes.put("Country", "Germany");

        pollForUpdatesRequest.setAttributes(attributes);

        given()
                .contentType(ContentType.JSON)
                .body(pollForUpdatesRequest)
                .when()
                .post()
                .then()
                .statusCode(204);
    }

    @Test
    public void noUpdateSoftwareVersion(){
        PollForUpdatesRequest pollForUpdatesRequest = new PollForUpdatesRequest();
        pollForUpdatesRequest.setModelId(2);
        pollForUpdatesRequest.setChannel(PollForUpdatesRequest.ChannelEnum.STABLE);
        pollForUpdatesRequest.setCurrentBuildNr(0);

        Map<String, String> attributes = new HashMap<>();
        attributes.put("Provider", "Telekom");
        attributes.put("Country", "Germany");

        pollForUpdatesRequest.setAttributes(attributes);

        given()
                .contentType(ContentType.JSON)
                .body(pollForUpdatesRequest)
                .when()
                .post()
                .then()
                .statusCode(204);
    }
}
