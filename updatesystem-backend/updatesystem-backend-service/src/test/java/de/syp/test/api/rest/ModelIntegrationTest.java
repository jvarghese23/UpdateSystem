package de.syp.test.api.rest;

import de.syp.api.rest.ModelEndpoint;
import de.syp.infrastructure.persistence.entity.ModelEntity;
import de.syp.infrastructure.persistence.repository.ModelRepositoryImpl;
import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.*;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
@TestHTTPEndpoint(ModelEndpoint.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ModelIntegrationTest {

    @Inject
    ModelRepositoryImpl modelRepository;

    @BeforeEach
    @Transactional
    public void setup(){
        ModelEntity modelEntity = new ModelEntity();
        modelEntity.setId(1);
        modelEntity.setName("Test");
        modelRepository.persist(modelEntity);
    }

    @AfterEach
    @Transactional
    public void cleanup(){
        modelRepository.deleteAll();
    }

    @Test
    public void testGetAllModels() {
        given()
                .when()
                .get()
                .then()
                .statusCode(200);
    }

    @Test
    public void testFindById() {
        given()
                .pathParam("id", 1)
                .when()
                .get("/{id}")
                .then()
                .statusCode(200)
                .body("id", equalTo(1))
                .body("name", equalTo("Test"));
    }

    @Test
    public void testCreate() {
        ModelEntity newEntity = new ModelEntity();
        newEntity.setId(2);
        newEntity.setName("Neues Modell");

        given()
                .contentType(ContentType.JSON)
                .body(newEntity)
                .when()
                .post()
                .then()
                .statusCode(201)
                .body("id", equalTo(newEntity.getId()))
                .body("name", equalTo(newEntity.getName()));
    }

    @Test
    public void testUpdate() {
        ModelEntity updateEntity = new ModelEntity();
        updateEntity.setId(1);
        updateEntity.setName("Aktualisierter Name");

        given()
                .contentType(ContentType.JSON)
                .body(updateEntity)
                .pathParam("id", updateEntity.getId())
                .when()
                .put("/{id}")
                .then()
                .statusCode(200)
                .body("name", equalTo(updateEntity.getName()));
    }

    @Test
    public void testDelete() {
        given()
                .pathParam("id", 1)
                .when()
                .delete("/{id}")
                .then()
                .statusCode(204);

        given()
                .pathParam("id", 1)
                .when()
                .get("/{id}")
                .then()
                .statusCode(404);
    }
}
