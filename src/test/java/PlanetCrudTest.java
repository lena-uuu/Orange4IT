import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class PlanetCrudTest {

    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = "https://galaxy.scalar.com";
    }

    public static final String PLANET_NAME = "Mars";
    public static final String DESCRIPTION ="The red planet";


    @Test
    public void planetCrudFlow_shouldCreateReadDeleteAndVerify() {

        // 1. CREATE – pievienot planētu
        JsonPath createResponse =
                given()
                        .contentType(ContentType.JSON)
                        .body("{\n" +
                              "  \"name\": \"" + PLANET_NAME + "\",\n" +
                              "  \"description\": \"" + DESCRIPTION + "\"\n" +
                              "}")
                        .when()
                        .post("/planets")
                        .then()
                        .statusCode(201)
                        .body("id", notNullValue())
                        .body("name", equalTo(PLANET_NAME))
                        .body("description", equalTo(DESCRIPTION))
                        .extract()
                        .jsonPath();

        int planetId = createResponse.getInt("id");

        // 2. READ – izgūt planētu pēc ID
        given()
                .when()
                .get("/planets/{id}", planetId)
                .then()
                .statusCode(200)
                .body("id", equalTo(planetId))
                .body("name", equalTo(PLANET_NAME));


        // 3. DELETE – izdzēst planētu
        given()
                .when()
                .delete("/planets/{id}", planetId)
                .then()
                .statusCode(204);

        // 4. VERIFY – pārliecināties, ka planēta nav sarakstā. Pieņemts, ka atbilde ir masīvs ar planētu objektiem, kam ir lauks "id"
        given()
                .when()
                .get("/planets")
                .then()
                .statusCode(200)
                .body("id", not(hasItem(planetId)));


    }

}
