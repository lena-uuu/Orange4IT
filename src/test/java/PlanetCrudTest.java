import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;


import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class PlanetCrudTest {

    private static String token;

    @BeforeAll
    static void setup() {
        // 0. Uzstādām bāzes URL
        RestAssured.baseURI = "https://galaxy.scalar.com";

        // 1. Saņemam JWT tokenu: POST /auth/token
        String addPlanetJson = "{ \"email\": \"marc@scalar.com\", \"password\": \"i-love-scalar\" }";

        token =
                given()
                        .contentType(ContentType.JSON)
                        .body(addPlanetJson)
                        .when()
                        .post("/auth/token")
                        .then()
                        .statusCode(201)
                        .body("token", notNullValue())
                        .extract()
                        .path("token");
    }

    @Test
    void planetCrudFlow_createReadDeleteAndVerify() {

        // 1. CREATE – pievienot planētu -----
        String planetName = "Mars";

        String addPlanetJson = "{ \"name\": \"" + planetName + "\" }";

        int planetId =
                given()
                        .contentType(ContentType.JSON)
                        .header("Authorization", "Bearer " + token)
                        .body(addPlanetJson)
                        .when()
                        .post("/planets")
                        .then()
                        .statusCode(201)
                        .body("id", notNullValue())
                        .body("name", equalTo(planetName))
                        .extract()
                        .path("id");

        //2. READ – izgūt planētu pēc ID -----
        given()
                .when()
                .get("/planets/{planetId}", planetId)
                .then()
                .statusCode(200)
                .body("id", equalTo(planetId))
                .body("name", equalTo(planetName));

        // 3. DELETE – izdzēst planētu -----
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .delete("/planets/{planetId}", planetId)
                .then()
                .statusCode(204);

        // 4. VERIFY – planet Name nevajadzētu būt GET /planets list
        given()
                .when()
                .get("/planets")
                .then()
                .statusCode(200)
                .body("data.name", not(hasItem(planetName)));
    }
}
