# Findings

Behaviour of the PetClinic app that surprised me while testing. Every row is **proven**: a
characterization test asserts what the app does today, so the suite tells us if it ever changes.
"Expected" is my view as a tester; PetClinic is a demo app and some of this may be on purpose.

The curl commands need the Docker stack to be running. `API` stands for `http://localhost:9966/petclinic/api`.

| ID | Area | What I did | Expected | Actual | Evidence | Impact |
|----|------|------------|----------|--------|----------|--------|
| F1 | API search | Searched for a last name nobody has: `curl -i "API/owners?lastName=Zzz"` | 200 with an empty list | 404 | `FindingsApiTest.f1SearchWithoutMatchAnswers404` | A client cannot tell "nobody found" from "wrong address" |
| F2 | API docs | Read the answers listed for `GET /owners` in `/petclinic/v3/api-docs` | The 404 from F1 is listed | Only 200, 304 and 500 are listed | `FindingsApiTest.f2DocsDoNotListThe404OfTheSearch` | Developers who follow the docs do not handle the 404 |
| F3 | API search | Searched for an existing last name in lower case (`franklin`) | The owner is found | 404; only `Franklin` works | `FindingsApiTest.f3SearchIsCaseSensitive` | Staff may think a customer is missing and add them twice |
| F4 | API search | Searched for `_` and for `%` (sent correctly encoded as `%25`) | No match: no name can contain them | All owners are returned | `FindingsApiTest.f4UnderscoreAndPercentAreWildcards` | User input is used as an SQL LIKE pattern. This is not SQL injection, but one character returns the whole customer list |
| F5 | UI search | Typed `<last name>&other` into the search box | The whole text is searched, so nobody is found | The UI does not encode the text, so everything after `&` is lost and the owner is found | `FindingsUiTest.f5SearchTextAfterAnAmpersandIsLost` | The result does not match what the user typed |
| F6 | UI form | Typed the 11 digits `12345678901` as the telephone number and saved | "Phone number must be exactly 10 digits" | The last digit is dropped without any message and `1234567890` is saved | `FindingsUiTest.f6TooLongPhoneNumberIsCutOffAndSavedWithoutWarning` | A typing mistake silently becomes a wrong phone number. All five fields have such a limit, so their "too long" messages cannot be reached by typing |
| F7 | API docs | Compared the documented and the real success codes of `PUT` and `DELETE /owners/{id}` | They are the same | The docs say 200, the API answers 204 | `FindingsApiTest.f7DocsListTheWrongSuccessCodeForUpdateAndDelete` | Clients that check for exactly 200 treat a success as a failure |
| F8 | UI search | Typed `%` into the search box | An error message, or a search for "%" | The UI sends a bare `%`, the server answers 500 (`curl -i "API/owners?lastName=%"`), and the UI says "No owners with LastName starting with ..." | `FindingsUiTest.f8SearchForPercentShowsNoOwnersInsteadOfAnError` (UI message), curl (the 500) | A server error looks like an empty result, so real problems stay hidden |
| F9 | API delete | Deleted an owner who has a pet: `DELETE /owners/{id}` | 409 Conflict, with the reason | 404, although the owner exists and stays in the database | `FindingsApiTest.f9DeletingAnOwnerWithAPetAnswers404AlthoughTheOwnerExists` | "Not found" looks like the owner is already gone, so the client never learns that the delete failed |
| F10 | UI pet form | Added a pet with the name `Bruno2` | The form explains that only letters are allowed, as the owner form does | The form accepts it, the API rejects it, and the user sees `server returned code 400 with body "[object Object]"` | `FindingsUiTest.f10PetFormAcceptsANameTheApiRejects` | The user cannot tell what is wrong with the name |

## Not confirmed

Nothing at the moment. Ideas without proof go here, not in the table above.
