<h1 align="center">Kata 4 · Random Videogame Service</h1>

<p align="center"><strong>A Java web service with Javalin</strong><br>
Request a random selection of videogames and get their titles and release years as JSON.</p>

<p align="center">
  <img alt="Java 26" src="https://img.shields.io/badge/Java-26-F89820?style=flat-square">
  <img alt="Maven 3.9.16" src="https://img.shields.io/badge/Maven-3.9.16-C71A36?style=flat-square">
  <img alt="Javalin 7.2.4" src="https://img.shields.io/badge/Javalin-7.2.4-1769AA?style=flat-square">
  <img alt="Gson 2.15.0" src="https://img.shields.io/badge/Gson-2.15.0-6A4BC6?style=flat-square">
</p>

<p align="center">
  <a href="#build-and-run">Quick start</a> ·
  <a href="#http-contract">HTTP contract</a> ·
  <a href="#explanatory-video">Video demo</a> ·
  <a href="#verification-and-tests">Tests</a>
</p>

## Table of contents

|     | Section |     | Section |
| :-: | ------- | :-: | ------- |
| 1 | [Objective](#objective) | 5 | [Structure and responsibilities](#structure-and-responsibilities) |
| 2 | [Requirements and dependencies](#requirements-and-dependencies) | 6 | [Versions and commit history](#versions-and-commit-history) |
| 3 | [Build and run](#build-and-run) | 7 | [Verification and tests](#verification-and-tests) |
| 4 | [HTTP contract](#http-contract) | 8 | [Explanatory video](#explanatory-video) |

## Objective

Expose a Java operation as an HTTP service using Javalin. The service selects videogames at random from a local catalog and returns their titles and release years as JSON.

The catalog contains 100 distinct videogames in [videogame.json](src/main/resources/videogame.json). Each request selects the requested number of videogames without duplicates. Separate requests may return different selections or include some of the same videogames.

## Requirements and dependencies

| Requirement or dependency | Version | Purpose |
|---|---|---|
| JDK | 26 | Compile and run the service |
| Maven | 3.9.16 | Build the project and run tests |
| Javalin | 7.2.4 | HTTP server and routing |
| Gson | 2.15.0 | Read the catalog and write JSON responses |
| SLF4J Simple | 2.0.20 | Server logging |
| JUnit Jupiter | 5.11.4 | Automated tests |

Run `mvn --version` to check that Apache Maven 3.9.16 is using JDK 26. Maven downloads the dependencies declared in [`pom.xml`](pom.xml) on the first build.

## Build and run

Clone the repository and select this branch:

```sh
git clone https://github.com/ikigachi/kata4.git
cd kata4
git switch videogame-version
mvn --version
mvn clean compile
```

Open the project in IntelliJ IDEA, import pom.xml as a Maven project, and select JDK 26 as the project SDK. Open [Main.java](src/main/java/software/ulpgc/katas/Main.java) and run its main method.

Keep the process running while sending requests. Javalin listens on port 8080, configured by start(8080) in Main. Stop the process with IntelliJ's Stop button when finished.

## HTTP contract

Base URL: http://localhost:8080

| Method | Route | Required query parameter | Success response |
|---|---|---|---|
| GET | /videogames | n, an integer between 1 and 100 | HTTP 200, application/json |

The response is a JSON array. Each object has a string title and an integer year. GET reads the catalog and leaves it unchanged.

### Successful request

In PowerShell, use curl.exe to invoke the curl executable:

```powershell
curl.exe -i "http://localhost:8080/videogames?n=3"
```

On Linux or macOS, use curl in place of curl.exe. Alternatively, open http://localhost:8080/videogames?n=3 in a browser to inspect the JSON.

Expect HTTP 200 and a Content-Type beginning with application/json. An illustrative body, formatted for readability, is:

```json
[
  {"title": "Pong", "year": 1972},
  {"title": "Space Invaders", "year": 1978},
  {"title": "Pac-Man", "year": 1980}
]
```

The actual titles and order depend on the random selection. The array must contain exactly three distinct videogames from the catalog.

### Invalid requests

```powershell
curl.exe -i -H "Accept: text/plain" "http://localhost:8080/videogames?n=0"
curl.exe -i -H "Accept: text/plain" "http://localhost:8080/videogames?n=abc"
curl.exe -i -H "Accept: text/plain" "http://localhost:8080/videogames"
```

| Input | Status | Explanation included in the response |
|---|---|---|
| Missing n, empty n, text, a decimal, or an integer outside Java's int range | 400 | Provide an integer for the 'n' query parameter. |
| n below 1 or above 100 | 400 | Choose between 1 and 100 videogames. |

Main translates integer conversion errors and out-of-range counts into Javalin BadRequestResponse exceptions. A rejected request leaves the catalog available for the next valid query.

## Structure and responsibilities

The base package is software.ulpgc.katas.

| Component | Responsibility |
|---|---|
| Main | Load the catalog, connect collaborators, register GET /videogames, and translate expected errors into HTTP responses |
| architecture/domain/Videogame | Represent a videogame and validate its title and positive release year |
| architecture/UseCase | Define execution through Input and Output |
| architecture/ports/Input and Output | Abstract request parameters and the textual result |
| architecture/ports/VideogameListSerializer | Define videogame-list serialization independently of Gson |
| architecture/usecases/SelectRandomVideogamesUseCase | Validate n, shuffle a copy of the catalog, and select the requested videogames |
| infrastructure/adapters/ContextInput | Read the requested query parameter by name from Javalin's request context |
| infrastructure/adapters/JsonVideogameCatalog | Load videogame.json from the classpath using UTF-8 and Gson |
| infrastructure/adapters/GsonVideogameListSerializer | Implement VideogameListSerializer and turn the selected videogames into JSON |

The request follows ContextInput -> UseCase.execute(Input) -> Output.result() -> HTTP response. The model and use cases depend on Java types and application ports. Javalin and Gson are used by Main and the infrastructure adapters.

## Versions and commit history

The project applies the same approach to three catalogs. Each version uses a Javalin route, an input adapter, a selection use case and a Gson serializer. The catalogs each contain 100 distinct entries with a title and year.

| Branch | Catalog | Example request | Tests |
|---|---|---|---|
| [master](https://github.com/ikigachi/kata4/tree/master) · Movie version shown in the video | `movie.json` | `GET /movies?n=5` | 26 |
| [book-version](https://github.com/ikigachi/kata4/tree/book-version) · Books | `book.json` | `GET /books?n=5` | 20 |
| [videogame-version](https://github.com/ikigachi/kata4/tree/videogame-version) · Videogames | `videogame.json` | `GET /videogames?n=5` | 20 |

Each branch's commits show the catalog and selection use case, the HTTP route, and the tests. In all three versions, an integer `n` between 1 and 100 returns HTTP 200 and a JSON array of distinct entries. Missing, malformed or out-of-range values produce HTTP 400 with an explanation.

## Verification and tests

Run from the project root:

```sh
mvn clean test
```

The videogame version has 20 test cases:

| Test class | Cases | What it verifies |
|---|---|---|
| SelectRandomVideogamesUseCaseTest | 6 | Requested counts, distinct selections, catalog membership, and rejection of out-of-range counts |
| VideogameJsonTest | 2 | Loading 100 distinct catalog videogames, UTF-8 titles, and JSON serialization |
| ContextInputTest | 1 | Reads title and year by name when the same request also includes n |
| VideogamesEndpointTest | 11 | Real HTTP 200/400 responses, JSON content type, valid counts, malformed parameters, and a successful request after an error |

The HTTP tests start Javalin on a free local port and stop it when finished. They use the bundled catalog and require no external API. Maven writes the results to target/surefire-reports.

For manual verification, start Main and execute the valid and invalid curl requests above. Check both the HTTP status and the response body.

## Explanatory video

The video demonstrates the movie version on `master`. It shows the HTTP request flow, error handling, and tests shared by the three versions.

<a href="https://youtu.be/AtOqi0HgS5Y"><img src="https://i.ytimg.com/vi/AtOqi0HgS5Y/maxresdefault.jpg" alt="Kata 4 · Random Movie Service video" width="480"></a>

[Watch the explanatory video on YouTube](https://youtu.be/AtOqi0HgS5Y).
