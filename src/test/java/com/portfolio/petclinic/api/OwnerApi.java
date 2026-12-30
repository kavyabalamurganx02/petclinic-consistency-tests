package com.portfolio.petclinic.api;

import com.portfolio.petclinic.config.ConfigReader;
import com.portfolio.petclinic.models.Owner;
import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static io.restassured.RestAssured.given;

/**
 * Talks to the PetClinic REST API (the "owners" endpoints).
 * Methods ending in "Raw" return the plain response so a test can check any status code.
 */
public class OwnerApi {

    private final RequestSpecification spec;

    public OwnerApi() {
        // If a check fails, print the full request and response to help find out why.
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();

        spec = new RequestSpecBuilder()
                .setBaseUri(ConfigReader.get("api.base.url"))
                .setBasePath(ConfigReader.get("api.base.path"))
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new AllureRestAssured())   // puts every request and answer in the report
                .build();
    }

    /** Creates an owner. Fails if the API does not answer 201 Created. */
    @Step("API: create an owner")
    public Owner createOwner(Owner owner) {
        return given().spec(spec)
                .body(owner)
                .when().post("/owners")
                .then().statusCode(201)
                .extract().as(Owner.class);
    }

    @Step("API: try to create an owner")
    public Response createOwnerRaw(Owner owner) {
        return given().spec(spec)
                .body(owner)
                .when().post("/owners");
    }

    /** Reads one owner. Fails if the API does not answer 200 OK. */
    @Step("API: read owner {id}")
    public Owner getOwner(int id) {
        return given().spec(spec)
                .when().get("/owners/{id}", id)
                .then().statusCode(200)
                .extract().as(Owner.class);
    }

    @Step("API: try to read owner {id}")
    public Response getOwnerRaw(int id) {
        return given().spec(spec)
                .when().get("/owners/{id}", id);
    }

    /**
     * Finds owners whose last name starts with the given text.
     * The API answers 404 when nothing matches; here that becomes an empty list.
     */
    @Step("API: find owners by last name \"{lastName}\"")
    public List<Owner> findByLastName(String lastName) {
        Response response = findByLastNameRaw(lastName);

        if (response.statusCode() == 404) {
            return List.of();
        }
        response.then().statusCode(200);
        return Arrays.asList(response.as(Owner[].class));
    }

    /** Replaces an owner's values. Fails if the API does not answer 204 No Content. */
    @Step("API: update owner {id}")
    public void updateOwner(int id, Owner owner) {
        updateOwnerRaw(id, owner).then().statusCode(204);
    }

    @Step("API: try to update owner {id}")
    public Response updateOwnerRaw(int id, Owner owner) {
        return given().spec(spec)
                .body(owner)
                .when().put("/owners/{id}", id);
    }

    /** The plain answer of the search, for tests that look at the status code itself. */
    @Step("API: search for last name \"{lastName}\"")
    public Response findByLastNameRaw(String lastName) {
        return given().spec(spec)
                .queryParam("lastName", lastName)
                .when().get("/owners");
    }

    /** The status codes the API's own documentation lists for an operation, e.g. "/api/owners", "get". */
    @Step("API docs: status codes of {method} {path}")
    public Set<String> getDocumentedStatusCodes(String path, String method) {
        return given().spec(spec).basePath("/v3/api-docs")
                .when().get()
                .then().statusCode(200)
                .extract().jsonPath()
                .<String, Object>getMap("paths.'" + path + "'." + method + ".responses")
                .keySet();
    }

    /** Deletes one owner. Fails if the API does not answer 204 No Content. */
    @Step("API: delete owner {id}")
    public void deleteOwner(int id) {
        given().spec(spec)
                .when().delete("/owners/{id}", id)
                .then().statusCode(204);
    }

    /** Test clean-up: deletes the owner(s) with exactly this last name. */
    @Step("API clean-up: delete owners named \"{lastName}\"")
    public void deleteOwnersByLastName(String lastName) {
        for (Owner owner : findByLastName(lastName)) {
            if (lastName.equals(owner.getLastName())) {
                deleteOwner(owner.getId());
            }
        }
    }
}