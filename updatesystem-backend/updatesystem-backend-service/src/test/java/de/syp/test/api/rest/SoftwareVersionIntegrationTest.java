package de.syp.test.api.rest;

import de.syp.api.rest.SoftwareVersionEndpoint;
import de.syp.infrastructure.persistence.entity.ChannelType;
import de.syp.infrastructure.persistence.entity.ModelEntity;
import de.syp.infrastructure.persistence.entity.SoftwareVersionEntity;
import de.syp.infrastructure.persistence.repository.ModelRepositoryImpl;
import de.syp.infrastructure.persistence.repository.SoftwareVersionRepositoryImpl;
import de.syp.spec.dto.Model;
import de.syp.spec.dto.SoftwareVersion;
import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
@TestHTTPEndpoint(SoftwareVersionEndpoint.class)
class SoftwareVersionIntegrationTest {

    @Inject
    ModelRepositoryImpl modelRepository;

    @Inject
    SoftwareVersionRepositoryImpl softwareVersionRepository;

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
    }

    @AfterEach
    @Transactional
    void cleanup() {
        softwareVersionRepository.deleteAll();
        modelRepository.deleteAll();
    }

    @Test
    void testGetAllSoftwareVersions() {
        given()
                .pathParam("modelId", 1)
                .when()
                .get()
                .then()
                .statusCode(200);
    }

    @Test
    void testFindById() {
        given()
                .pathParam("modelId", 1)
                .pathParam("buildNr", 1)
                .when()
                .get("/{buildNr}")
                .then()
                .statusCode(200)
                .body("buildNr", is(1))
                .body("model.id", is(1));
    }

    @Test
    void testCreate() {
        SoftwareVersion newEntity = new SoftwareVersion();
        newEntity.setBuildNr(2);
        newEntity.setMajor(2);
        newEntity.setMinor(2);
        newEntity.setPatch(2);
        newEntity.setChannel(SoftwareVersion.ChannelEnum.STABLE);
        newEntity.setUrl("https://test");
        newEntity.setModel(new Model(1, "Test"));

        given()
                .contentType(ContentType.JSON)
                .body(newEntity)
                .pathParam("modelId", newEntity.getModel().getId())
                .when()
                .post()
                .then()
                .statusCode(201)
                .body("major", is(newEntity.getMajor()))
                .body("model.id", is(newEntity.getModel().getId()));
    }

    @Test
    void testUpdate() {
        SoftwareVersion updateEntity = new SoftwareVersion();
        updateEntity.setBuildNr(1);
        updateEntity.setMajor(8);
        updateEntity.setMinor(0);
        updateEntity.setPatch(0);
        updateEntity.setChannel(SoftwareVersion.ChannelEnum.BETA);
        updateEntity.setUrl("https://test/neu");
        updateEntity.setModel(new Model(1,"Test"));

        given()
                .contentType(ContentType.JSON)
                .body(updateEntity)
                .pathParam("modelId", updateEntity.getModel().getId())
                .pathParam("buildNr", updateEntity.getBuildNr())
                .when()
                .put("/{buildNr}")
                .then()
                .statusCode(200)
                .body("major", is(updateEntity.getMajor()))
                .body("channel", is(updateEntity.getChannel().value()))
                .body("url", is(updateEntity.getUrl()));
    }

    @Test
    void testDelete() {
        given()
                .pathParam("modelId", 1)
                .pathParam("buildNr", 1)
                .when()
                .delete("/{buildNr}")
                .then()
                .statusCode(204);

        given()
                .pathParam("modelId", 1)
                .pathParam("buildNr", 1)
                .when()
                .get("/{buildNr}")
                .then()
                .statusCode(404);
    }
}
