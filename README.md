# PetClinic: UI, API and database must agree

**An automated check that owners, their pets and their vet visits look the same on the screen, in the REST API and in the database.**

[![Tests](https://github.com/kavyabalamurganx02/petclinic-consistency-tests/actions/workflows/tests.yml/badge.svg)](https://github.com/kavyabalamurganx02/petclinic-consistency-tests/actions/workflows/tests.yml)

## The idea

A UI test can be green while the wrong value is stored, and an API test can be green while the screen
shows something else. This project changes an owner in one layer of the
[Spring PetClinic](https://github.com/spring-petclinic) app and then reads it back from **all three**.
If a layer disagrees, the test names it, for example `[API vs Database]`.

```mermaid
flowchart LR
    subgraph suite["Test suite (Java, TestNG)"]
        pages["Page objects<br/>Selenium"]
        api["OwnerApi<br/>REST Assured"]
        db["OwnerDb<br/>JDBC, read-only"]
    end
    subgraph stack["PetClinic (Docker Compose)"]
        ui["Angular UI<br/>:8080"]
        rest["Spring REST API<br/>:9966"]
        pg[("PostgreSQL<br/>:5432")]
    end
    pages --> ui
    api --> rest
    db --> pg
    ui --> rest --> pg
```

## See it work

`OwnerJourneyTest` changes owners, pets and visits on the screen, then checks that the API and the database agree.
It took these pictures itself.

| Before the edit | After the edit |
|---|---|
| ![Owner page before the edit](docs/images/before-edit.png) | ![Owner page after the edit, with a new name, address, city and telephone](docs/images/after-edit.png) |

An owner with a pet and a vet visit, both added on the screen:

![Owner page with the dog Bruno and a yearly check-up visit](docs/images/pet-and-visit.png)

## What is tested

| Test class | Tests | What it proves |
|------------|------:|----------------|
| `OwnerJourneyTest` | 2 | **Start here:** two short stories in one window. Owner: add, search, edit, delete. Pet: add a pet and a visit, delete the pet |
| `OwnerConsistencyTest` | 13 | Creating, editing, renaming and deleting an owner, and adding or deleting pets and visits, gives the same result in UI, API and database |
| `SearchConsistencyTest` | 1 | The UI search, the API search and SQL find the same owners |
| `OwnerValidationApiTest` | 42 | Values just inside every limit are stored unchanged; values just outside are rejected and not stored |
| `OwnerValidationUiTest` | 22 | Wrong input shows the right message and cannot be saved |
| `OwnerApiTest` | 7 | Basic API behaviour, including 400 and 404 answers |
| `FindingsApiTest`, `FindingsUiTest` | 10 | The surprising behaviour listed in [docs/FINDINGS.md](docs/FINDINGS.md) |
| `HomePageSmokeTest` | 1 | The app is up and the browser works |

Rows of data-driven tests are counted one by one.

## Findings

Testing the app turned up 10 surprises, each proven by a test. The most interesting ones:

- **F6:** an 11-digit phone number is cut to 10 digits and saved without any warning.
- **F4:** searching the API for `_` returns every owner, because the text is used as an SQL `LIKE` pattern.
- **F8:** searching for `%` makes the server answer 500, but the UI says "No owners".
- **F10:** the pet form accepts the name `Bruno2`, then shows the user `[object Object]` when the server rejects it.

All of them, with evidence and impact: [docs/FINDINGS.md](docs/FINDINGS.md).

## Tech stack

Java 17, Maven, TestNG, AssertJ, Selenium 4, REST Assured, JDBC (PostgreSQL), Allure Report, Docker Compose, GitHub Actions.

## Run it

You need Docker, JDK 17, Maven and Google Chrome.

```bash
docker compose up -d --build     # start PetClinic; the first time takes a few minutes
scripts/wait-for-stack.sh        # wait until the API and the UI answer
mvn test -Dheadless=true -Dslowmo.ms=0   # run everything, hidden and at full speed (about a minute)
mvn allure:serve                 # open the report in the browser (Ctrl+C stops it)
docker compose down -v           # stop PetClinic and delete its data
```

Useful variations:

```bash
mvn test -Dtest=OwnerConsistencyTest                       # one test class
mvn test                                                   # watch everything in one window, in slow motion

# the demo: an owner story and a pet story, and the browser stays open at the end (close it yourself)
mvn test -Dtest=OwnerJourneyTest -Dkeep.browser.open=true
```

Every setting in `src/test/resources/config.properties` can be overridden with `-Dname=value`.
Screenshots are in the `screenshots` folder and in the Allure report: the before and after pictures of
`OwnerJourneyTest`, and one for every UI test that fails in a full run.

The app itself: UI <http://localhost:8080/petclinic>, API docs <http://localhost:9966/petclinic/swagger-ui.html>.

## Project structure

```
docker-compose.yml        PetClinic: database, API and UI
ui/                       builds the Angular UI image
scripts/                  wait-for-stack.sh
testng.xml                the test suite
docs/FINDINGS.md          what the tests discovered
src/test/java/com/portfolio/petclinic/
    api/                  REST calls
    config/               reads config.properties
    db/                   SQL queries (SELECT only)
    listeners/            screenshot when a UI test fails
    models/               Owner, Pet and Visit, shared by all three layers
    pages/                page objects
    tests/                the tests
    utils/                browser start-up and test data
```

## Continuous integration

[tests.yml](.github/workflows/tests.yml) starts the whole stack on every push and pull request to `main`,
runs all tests, and keeps the test results and screenshots as a downloadable artifact.

## Design decisions

- **Page objects** keep locators out of the tests. The add and edit forms share one parent class.
- **The database layer only reads.** The app is the only thing that writes, so a test can never repair the data and hide a bug.
- **Every test makes its own data** with a random last name and removes it through the API, so tests can run in any order.
- **One soft assertion per pair of layers.** A single run lists every mismatch, not only the first.
- **Explicit waits only.** No test relies on `Thread.sleep`; the only one is the slow-motion setting for watching, which CI switches off.
- **One window to watch, fresh windows in CI.** Locally all UI tests share one browser (`reuse.browser=true`); CI gives every test its own, so tests cannot influence each other.
- **Fixed versions of the app.** The API image and the UI source are pinned, so a red test means a real change in this repository.
- **Tests run on the host, not in a container**, which keeps debugging in the IDE simple.

## Limits and ideas

- Pets and visits are added and deleted, but not edited. Vets, pet types and specialties are not covered.
- Chrome is the only browser.
- Tests run one after another; running them in parallel would be faster.
- The page objects split "first last" at the first space, so names with spaces are compared as one text.
