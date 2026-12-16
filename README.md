# Film Festival Submission Portal — Spring Boot Lab 02

Spring Boot REST API for filmmaker profiles and their film entries.

- Base package: `edu.sst.filmfestivalsubmissionportal`
- Entry point: `FilmFestivalSubmissionPortalApplication`
- Stack: Java 21, Spring Boot 4.2, Spring Web, Spring Data JPA, Bean Validation, H2 (file-based)

## Project structure

```
src/main/java/edu/sst/filmfestivalsubmissionportal/
├── FilmFestivalSubmissionPortalApplication.java
├── controller/   FilmmakerProfileController, FilmEntryController
├── service/      FilmmakerProfileService, FilmEntryService
├── repository/   FilmmakerProfileRepository, FilmEntryRepository
├── entity/       FilmmakerProfile, FilmEntry
└── dto/          *CreateRequest, *ReplaceRequest, *PatchRequest, *Response
postman/          Postman collection (to be added)
```

## Setup

```bash
./mvnw spring-boot:run
```

The app runs on http://localhost:8080. Data is stored in `./data/filmfestival.mv.db`
(H2 file mode), so records survive a restart. H2 console: http://localhost:8080/h2-console
(JDBC URL `jdbc:h2:file:./data/filmfestival`, user `sa`, empty password).

## Endpoints

_TODO: endpoint examples, DTO decisions, and verification results._
