package com.portfolio.petclinic.api;

import com.portfolio.petclinic.config.ConfigReader;
import com.portfolio.petclinic.models.Owner;
import com.portfolio.petclinic.models.Pet;
import com.portfolio.petclinic.models.Visit;
import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static io.restassured.RestAssured.given;

/**
 * Talks to the PetClinic REST API: owners, and the pets and visits that belong to them.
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
        deleteOwnerRaw(id).then().statusCode(204);
    }

    @Step("API: try to delete owner {id}")
    public Response deleteOwnerRaw(int id) {
        return given().spec(spec)
                .when().delete("/owners/{id}", id);
    }

    /** Adds a pet to an owner and returns the new pet's id. */
    @Step("API: add a pet to owner {ownerId}")
    public int addPet(int ownerId, Pet pet) {
        // The API wants the id of the pet type, so look it up by its name first.
        int typeId = given().spec(spec)
                .when().get("/pettypes")
                .then().statusCode(200)
                .extract().jsonPath().getInt("find { it.name == '" + pet.type() + "' }.id");

        return given().spec(spec)
                .body(Map.of("name", pet.name(), "birthDate", pet.birthDate(),
                        "type", Map.of("id", typeId, "name", pet.type())))
                .when().post("/owners/{ownerId}/pets", ownerId)
                .then().statusCode(201)
                .extract().jsonPath().getInt("id");
    }

    @Step("API: add a visit for pet {petId}")
    public void addVisit(int ownerId, int petId, Visit visit) {
        given().spec(spec)
                .body(visit)
                .when().post("/owners/{ownerId}/pets/{petId}/visits", ownerId, petId)
                .then().statusCode(201);
    }

    /** The API returns an owner's pets and their visits as part of the owner. */
    @Step("API: read the pets of owner {ownerId}")
    public List<Pet> getPets(int ownerId) {
        List<Map<String, Object>> pets = getOwnerRaw(ownerId).jsonPath().getList("pets");
        return pets.stream()
                .map(pet -> new Pet((String) pet.get("name"), (String) pet.get("birthDate"),
                        (String) ((Map<?, ?>) pet.get("type")).get("name")))
                .toList();
    }

    @Step("API: read the pet ids of owner {ownerId}")
    public List<Integer> getPetIds(int ownerId) {
        return getOwnerRaw(ownerId).jsonPath().getList("pets.id");
    }

    @Step("API: read the visits of owner {ownerId}")
    public List<Visit> getVisits(int ownerId) {
        // Every pet has its own list of visits; flatten() turns them into one list.
        List<Map<String, Object>> visits = getOwnerRaw(ownerId).jsonPath().getList("pets.visits.flatten()");
        return visits.stream()
                .map(visit -> new Visit((String) visit.get("date"), (String) visit.get("description")))
                .toList();
    }

    /**
     * Test clean-up: deletes the owner(s) with exactly this last name. The app refuses to delete
     * an owner who still has pets, so the pets go first. Deleting a pet also deletes its visits.
     */
    @Step("API clean-up: delete owners named \"{lastName}\"")
    public void deleteOwnersByLastName(String lastName) {
        for (Owner owner : findByLastName(lastName)) {
            if (lastName.equals(owner.getLastName())) {
                getPetIds(owner.getId()).forEach(petId -> given().spec(spec)
                        .when().delete("/pets/{id}", petId)
                        .then().statusCode(204));
                deleteOwner(owner.getId());
            }
        }
    }
}