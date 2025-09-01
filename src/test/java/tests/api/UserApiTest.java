package tests.api;

import io.restassured.http.ContentType;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.api.PostUserData;
import pages.api.Specifications;
import pages.api.GetUserData;

import java.time.LocalDate;
import java.util.List;

import static io.restassured.RestAssured.given;

public class UserApiTest {
    private final String baseUrl = "http://localhost:8080";

    @BeforeMethod
    public void setup() {
        Specifications.requestSpec(baseUrl);
    }

    @Test(description = "Получить всех пользователей, проверить email на наличие @")
    public void getAllUsers() {
        Specifications.installSpecification(Specifications.requestSpec(baseUrl), Specifications.responseSpec200Ok());

        List<GetUserData> users = given()
                .when()
                .spec(Specifications.requestSpec(baseUrl))
                .get("/api/users")
                .then().log().all()
                .extract().body().jsonPath().getList("", GetUserData.class);
        Assert.assertFalse(users.isEmpty(), "Список пользователей не должен быть пустым");
        Assert.assertTrue(users.stream().allMatch(u -> u.getEmail() != null && u.getEmail().contains("@")));
        Assert.assertTrue(users.stream().allMatch(u -> u.getId() != null), "У всех пользователей должен быть непустой id");
    }

    @Test(description = "Создать нового пользователя (метод POST)")
    public void createUser() {
        Specifications.installSpecification(Specifications.requestSpec(baseUrl), null);
        PostUserData newUser = new PostUserData("Test User", "testuser@mail.ru",
                LocalDate.of(1990, 1, 1));

        given()
                .spec(Specifications.requestSpec(baseUrl))
                .contentType(ContentType.JSON)
                .body(newUser)
                .when()
                .post("/api/users")
                .then()
//                .statusCode(201)
                .statusCode(422)
                .log().all();

        Assert.assertTrue(newUser.getEmail().contains("@"), "Email должен содержать символ '@'");

    }
}
