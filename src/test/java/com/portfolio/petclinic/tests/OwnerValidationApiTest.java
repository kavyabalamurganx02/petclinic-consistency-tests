package com.portfolio.petclinic.tests;

import com.portfolio.petclinic.api.OwnerApi;
import com.portfolio.petclinic.db.OwnerDb;
import com.portfolio.petclinic.models.Owner;
import com.portfolio.petclinic.utils.FieldCase;
import com.portfolio.petclinic.utils.TestDataFactory;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

import static com.portfolio.petclinic.utils.TestDataFactory.randomDigits;
import static com.portfolio.petclinic.utils.TestDataFactory.randomLetters;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Boundary tests of the API rules: values just inside and just outside every limit.
 * Accepted values must reach the database unchanged; rejected values must not reach it at all.
 */
@Feature("Validation")
@Story("API rules")
public class OwnerValidationApiTest {

    private final OwnerApi ownerApi = new OwnerApi();
    private final OwnerDb ownerDb = new OwnerDb();
    private final List<String> usedLastNames = new ArrayList<>();

    @AfterMethod(alwaysRun = true)
    public void deleteTestOwners() {
        usedLastNames.forEach(ownerApi::deleteOwnersByLastName);
        usedLastNames.clear();
    }

    @DataProvider
    public Object[] validValues() {
        return new Object[]{
                valid("telephone", randomDigits(10), "exactly 10 digits"),
                valid("telephone", "0123456789", "leading zero is kept"),

                valid("firstName", randomLetters(1), "shortest allowed"),
                valid("firstName", randomLetters(30), "longest allowed"),
                valid("firstName", "Mary Ann", "space between parts"),
                valid("firstName", "Anne-Marie", "hyphen between parts"),
                valid("firstName", "D'Arcy", "apostrophe between parts"),
                valid("firstName", "Anna Maria Luisa", "3 parts are the maximum"),
                valid("firstName", "José", "accented letter"),

                valid("lastName", randomLetters(1), "shortest allowed"),
                valid("lastName", randomLetters(30), "longest allowed"),
                valid("lastName", "Van " + randomLetters(8), "space between parts"),
                valid("lastName", "Smith-" + randomLetters(8), "hyphen between parts"),
                valid("lastName", "O'" + randomLetters(8), "apostrophe between parts"),
                valid("lastName", "Muñoz" + randomLetters(8), "accented letter"),
                valid("lastName", randomLetters(8) + " Jr.", "period at the end"),

                valid("address", randomLetters(1), "shortest allowed"),
                valid("address", randomLetters(255), "longest allowed"),
                valid("city", randomLetters(1), "shortest allowed"),
                valid("city", randomLetters(80), "longest allowed"),
        };
    }

    @DataProvider
    public Object[] invalidValues() {
        return new Object[]{
                invalid("telephone", "", "empty"),
                invalid("telephone", randomDigits(9), "one digit too short"),
                invalid("telephone", randomDigits(11), "one digit too long"),
                invalid("telephone", "12345abcde", "letters"),
                invalid("telephone", "12345 6789", "space inside"),

                invalid("firstName", "", "empty"),
                invalid("firstName", "   ", "only spaces"),
                invalid("firstName", randomLetters(31), "one letter too long"),
                invalid("firstName", "J0hn", "digit inside"),
                invalid("firstName", "Ann Bea Cat Dee", "4 parts"),
                invalid("firstName", "John.", "period at the end"),

                invalid("lastName", "", "empty"),
                invalid("lastName", "   ", "only spaces"),
                invalid("lastName", randomLetters(31), "one letter too long"),
                invalid("lastName", randomLetters(8) + "1x", "digit inside"),
                invalid("lastName", "Van Der Berg " + randomLetters(6), "4 parts"),

                invalid("address", "", "empty"),
                invalid("address", "   ", "only spaces"),
                invalid("address", randomLetters(256), "one character too long"),
                invalid("city", "", "empty"),
                invalid("city", "   ", "only spaces"),
                invalid("city", randomLetters(81), "one character too long"),
        };
    }

    @Test(dataProvider = "validValues")
    public void validValueIsStoredUnchanged(FieldCase row) {
        Owner input = ownerWith(row);

        Owner created = ownerApi.createOwner(input);   // fails if the answer is not 201

        assertThat(created).as("API answer vs input")
                .usingRecursiveComparison().ignoringFields("id").isEqualTo(input);
        assertThat(ownerDb.findById(created.getId())).as("Database vs API")
                .get().usingRecursiveComparison().isEqualTo(created);
    }

    @Test(dataProvider = "invalidValues")
    public void invalidValueIsRejectedAndNotStored(FieldCase row) {
        Owner input = ownerWith(row);

        int status = ownerApi.createOwnerRaw(input).statusCode();

        assertThat(status).as("Status code").isEqualTo(400);
        assertThat(ownerDb.findByLastName(input.getLastName())).as("Database rows").isEmpty();
    }

    private static FieldCase valid(String field, String value, String reason) {
        return new FieldCase(field, value, "201", reason);
    }

    private static FieldCase invalid(String field, String value, String reason) {
        return new FieldCase(field, value, "400", reason);
    }

    /** A valid random owner in which only the one field of this row is replaced. */
    private Owner ownerWith(FieldCase row) {
        Owner owner = TestDataFactory.randomOwner();
        switch (row.field()) {
            case "firstName" -> owner.setFirstName(row.value());
            case "lastName" -> owner.setLastName(row.value());
            case "address" -> owner.setAddress(row.value());
            case "city" -> owner.setCity(row.value());
            case "telephone" -> owner.setTelephone(row.value());
            default -> throw new IllegalArgumentException("Unknown field: " + row.field());
        }
        usedLastNames.add(owner.getLastName());
        return owner;
    }
}
