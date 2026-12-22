# Film Festival Submission Portal — Spring Boot Lab 02

Spring Boot REST API for a directory of filmmakers (`FilmmakerProfile`) and the draft film
entries they manage (`FilmEntry`, exposed as `/api/listings`). One profile can own many entries.

- Base package: `edu.sst.filmfestivalsubmissionportal`
- Entry point: `FilmFestivalSubmissionPortalApplication`
- Stack: Java 21, Spring Boot 4.2, Spring Web MVC, Spring Data JPA (Hibernate), Bean Validation, H2 (file mode)

## Project structure

```
src/main/java/edu/sst/filmfestivalsubmissionportal/
├── FilmFestivalSubmissionPortalApplication.java
├── controller/   FilmmakerProfileController (/api/profiles), FilmEntryController (/api/listings)
├── service/      FilmmakerProfileService, FilmEntryService, Normalize (input clean-up helper)
├── repository/   FilmmakerProfileRepository, FilmEntryRepository
├── entity/       FilmmakerProfile, FilmEntry
└── dto/          *CreateRequest, *ReplaceRequest, *PatchRequest, *Response (Java records)
src/test/java/.../ApiIntegrationTests.java   MockMvc tests for every verification item
postman/film-festival-lab02.postman_collection.json
```

## Setup

Requirements: JDK 21 or newer. Maven is not needed; the wrapper downloads it.

```bash
./mvnw spring-boot:run        # start on http://localhost:8080
./mvnw test                   # run the test suite (uses an in-memory database)
```

## Database

The app uses H2 in **file mode**, so records survive a restart:

| Setting | Value |
|---|---|
| JDBC URL | `jdbc:h2:file:./data/filmfestival;AUTO_SERVER=TRUE` |
| User / password | `sa` / *(empty)* |
| Data file | `./data/filmfestival.mv.db`, relative to the folder you start the app from (git-ignored) |
| Schema | Created and updated by Hibernate (`spring.jpa.hibernate.ddl-auto=update`) |
| Console | http://localhost:8080/h2-console (use the JDBC URL above) |

To start over with an empty database, stop the app and delete the `./data` folder.
Tests override the URL with `jdbc:h2:mem:…`, so they never touch your data file.

### Tables

| Table | Columns | Notes |
|---|---|---|
| `filmmaker_profile` | `id` (identity PK), `name`, `email`, `bio` | unique constraint `uk_filmmaker_profile_email` on `email` |
| `filmmaker_profile_tag` | `profile_id` (FK), `tag` | genre tags, one row per tag |
| `film_entry` | `id` (identity PK), `title`, `synopsis`, `owner_id` | `owner_id` NOT NULL, FK `fk_film_entry_owner` → `filmmaker_profile.id` |
| `film_entry_tag` | `entry_id` (FK), `tag` | genre or format tags |

The relationship is a JPA `@ManyToOne(optional = false)` from `FilmEntry.owner` to `FilmmakerProfile`.
It is kept one-directional: the profile side does not need a collection, because listings of an
owner are fetched with `FilmEntryRepository.findByOwner_Id`.

## Endpoints

| HTTP | Path | Controller method | Success |
|---|---|---|---|
| POST | `/api/profiles` | `create` | 201 |
| GET | `/api/profiles` | `findAll` | 200 |
| GET | `/api/profiles/{id}` | `findById` | 200 |
| PUT | `/api/profiles/{id}` | `replace` | 200 |
| PATCH | `/api/profiles/{id}` | `patch` | 200 |
| GET | `/api/profiles/search?tag=…` | `searchByTag` | 200 |
| POST | `/api/listings` | `create` | 201 |
| GET | `/api/listings` | `findAll` | 200 |
| GET | `/api/listings/{id}` | `findById` | 200 |
| PUT | `/api/listings/{id}` | `replace` | 200 |
| PATCH | `/api/listings/{id}` | `patch` | 200 |
| GET | `/api/listings/search?tag=…` | `searchByTag` | 200 |
| GET | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` | 200 |

Error statuses: **400** for invalid input (failed validation, malformed JSON, a missing or blank `tag`,
a non-numeric id); **404** for a missing profile, listing, or owner; **409** when the contact email is
already used. A list or search with no matches returns `[]` with 200.

Lab 02 has no global error handler. Services throw `ResponseStatusException`, Spring MVC turns
validation failures into 400, and Spring Boot's default error body is returned with the reason
included (`spring.web.error.include-message=always`, `include-binding-errors=always`):

```json
{"timestamp":"…","status":409,"error":"Conflict",
 "message":"Contact email mira@example.test is already used by another profile","path":"/api/profiles"}
```

### Examples (the sample walkthrough)

```bash
# 1. Create Mira Sen -> 201
curl -X POST localhost:8080/api/profiles -H 'Content-Type: application/json' -d '{
  "name": "Mira Sen", "email": "mira@example.test",
  "bio": "Independent documentary filmmaker", "tags": ["documentary"] }'
# {"id":1,"name":"Mira Sen","email":"mira@example.test","bio":"Independent documentary filmmaker","tags":["documentary"]}

# 2. Create Night Market under that profile -> 201
curl -X POST localhost:8080/api/listings -H 'Content-Type: application/json' -d '{
  "title": "Night Market", "synopsis": "Short documentary about an evening market",
  "tags": ["short-film"], "ownerId": 1 }'
# {"id":1,"title":"Night Market","synopsis":"Short documentary about an evening market","tags":["short-film"],"ownerId":1}

# 3. Find each record by tag -> 200
curl 'localhost:8080/api/profiles/search?tag=documentary'
# [{"id":1,"name":"Mira Sen",…,"tags":["documentary"]}]
curl 'localhost:8080/api/listings/search?tag=short-film'
# [{"id":1,"title":"Night Market",…,"ownerId":1}]

# 4. Retrieve the listing through its owner -> 200
curl localhost:8080/api/listings/by-owner/1
# [{"id":1,"title":"Night Market","synopsis":"Short documentary about an evening market","tags":["short-film"],"ownerId":1}]
```

### Examples (updates)

```bash
# PUT: full editable state. bio omitted/null => bio cleared. The id in the path is kept.
curl -X PUT localhost:8080/api/profiles/2 -H 'Content-Type: application/json' -d '{
  "name": "Arjun Rao", "email": "arjun.rao@example.test", "bio": null, "tags": ["animation","experimental"] }'

# PATCH: only the bio changes; name, email and tags are preserved.
curl -X PATCH localhost:8080/api/profiles/1 -H 'Content-Type: application/json' -d '{
  "bio": "Independent documentary filmmaker based in Kolkata" }'
# {"id":1,"name":"Mira Sen","email":"mira@example.test","bio":"Independent documentary filmmaker based in Kolkata","tags":["documentary"]}

# PATCH a listing's title only; synopsis, tags and owner are preserved.
curl -X PATCH localhost:8080/api/listings/1 -H 'Content-Type: application/json' -d '{"title": "Night Market (Director'"'"'s Cut)"}'
```

## DTO decisions

All DTOs are Java `record`s in `edu.sst.filmfestivalsubmissionportal.dto`. Controllers accept only
request DTOs and return only response DTOs; entities never leave the service layer.

| DTO | Fields | Rules |
|---|---|---|
| `FilmmakerProfileCreateRequest` | `name`, `email`, `bio`, `tags` | `name` and `email` required (`@NotBlank`, `@Email`); `bio`, `tags` optional |
| `FilmmakerProfileReplaceRequest` | `name`, `email`, `bio`, `tags` | `name`, `email`, `tags` required (`tags` may be `[]`); missing or null `bio` clears it |
| `FilmmakerProfilePatchRequest` | `name`, `email`, `bio`, `tags` | all optional; a supplied field must be valid (for example, a supplied `name` can't be blank) |
| `FilmmakerProfileResponse` | `id`, `name`, `email`, `bio`, `tags` | |
| `FilmEntryCreateRequest` | `title`, `synopsis`, `tags`, `ownerId` | `title` and `ownerId` required; owner must exist (404) |
| `FilmEntryReplaceRequest` | `title`, `synopsis`, `tags`, `ownerId` | `title`, `tags`, `ownerId` required; missing or null `synopsis` clears it; `ownerId` can move the listing |
| `FilmEntryPatchRequest` | `title`, `synopsis`, `tags`, `ownerId` | all optional; a supplied `ownerId` must exist (404) |
| `FilmEntryResponse` | `id`, `title`, `synopsis`, `tags`, `ownerId` | owner is exposed as its id only, not as a nested entity |

- **No `id` in request DTOs.** IDs are generated by the database and come from the URL on PUT and
  PATCH, so a client can't change or forge them. An `id` in a request body is ignored.
- **`ownerId` instead of a nested owner.** The request names the owner by id; the service loads the
  `FilmmakerProfile` and returns 404 if it doesn't exist. Responses also return just `ownerId`,
  which avoids lazy-loading and circular-serialization issues.
- **Tags.** Stored as a set (`@ElementCollection`), trimmed and lower-cased, so `"Documentary"` and
  `"documentary "` are the same tag. Responses list tags in alphabetical order. Each tag can be up to
  50 characters, with at most 20 per record.
- **Email.** Trimmed and lower-cased before saving, and checked with `findByEmailIgnoreCase`
  (409 if another profile already has it). The DB unique constraint is a second guard: a
  constraint violation on flush is also turned into 409.
- **Free text.** Values are trimmed; a blank `bio` or `synopsis` is stored as `null`.

### Update rules and explicit `null`

- **PUT** replaces the full editable state. Required fields must be present (otherwise 400);
  the optional text field (`bio` / `synopsis`) is cleared when it is missing or `null`.
- **PATCH** changes only the fields supplied. **A field that is missing or explicitly `null`
  is left unchanged.** `null` is not used to clear anything because the required fields
  (`name`, `email`, `title`, `ownerId`) must never become null. To clear an optional
  field with PATCH, send `""` for `bio`/`synopsis` or `[]` for `tags`, or use PUT.
- Both keep the generated `id`.

## Repositories

| Repository | Method | How |
|---|---|---|
| `FilmmakerProfileRepository` | `findByEmailIgnoreCase(String)` | derived query |
| `FilmmakerProfileRepository` | `findDistinctByTag(String)` | JPQL `select distinct p from FilmmakerProfile p join p.tags t where lower(t) = lower(:tag)` |
| `FilmEntryRepository` | `findDistinctByTag(String)` | JPQL `select distinct e from FilmEntry e join e.tags t where lower(t) = lower(:tag)` |
| `FilmEntryRepository` | `findByOwner_Id(Long)` | derived query through the `owner` association |

The JPQL queries use a bound `:tag` parameter, compare the complete tag regardless of case (`docu`
does not match `documentary`), and use `distinct` so each record is returned once. Before
`findByOwner_Id`, the service checks that the profile exists, so an unknown owner gives 404 rather
than `[]`. Inherited `save`, `findById` and `findAll` are reused.

## Verification results

### Automated

`./mvnw test` runs 17 tests, and all pass. `ApiIntegrationTests` covers: the sample walkthrough,
DTO-only response fields, PUT replacing the full state and keeping the id, PATCH preserving the other
fields and ignoring explicit nulls, mixed-case, partial and no-result tag search, the 400/404/409 cases,
and by-owner lookups for an owner with listings, an owner with none, and an unknown owner.

### Manual (curl against the running app, file database)

| Check | Request | Result |
|---|---|---|
| Create profile | `POST /api/profiles` Mira Sen | 201, `id: 1` |
| Create listing | `POST /api/listings` Night Market, `ownerId: 1` | 201, `id: 1`, `ownerId: 1` |
| List | `GET /api/profiles`, `GET /api/listings` | 200, arrays of DTOs |
| Retrieve | `GET /api/profiles/1`, `GET /api/listings/1` | 200, only DTO fields (`ownerId`, no nested owner) |
| Search | `?tag=documentary`, `?tag=short-film` | 200, one match each |
| Mixed-case search | `?tag=DocUmentary`, `?tag=SHORT-FILM` | 200, same single match |
| Partial tag | `/api/profiles/search?tag=docu` | 200, `[]` |
| No results | `/api/listings/search?tag=animation` | 200, `[]` |
| Replace | `PUT /api/profiles/2` with `bio: null` | 200, id 2 kept, bio cleared, new tags |
| Replace | `PUT /api/listings/1` | 200, tags `["documentary","short-film"]` |
| Patch one field | `PATCH /api/profiles/1 {"bio": …}` | 200, name/email/tags unchanged |
| Explicit null | `PATCH /api/profiles/1 {"name":null,"tags":null}` | 200, nothing changed |
| Patch one field | `PATCH /api/listings/1 {"title": …}` | 200, synopsis/tags/owner unchanged |
| Existing owner | `GET /api/listings/by-owner/1` | 200, Night Market |
| Owner with no listings | `GET /api/listings/by-owner/2` | 200, `[]` |
| Unknown owner | `GET /api/listings/by-owner/99` | 404 "Filmmaker profile 99 not found" |
| Missing record | `GET /api/profiles/99`, `GET /api/listings/99` | 404 |
| Listing for unknown owner | `POST /api/listings {"ownerId":99,…}` | 404 |
| Duplicate email | `POST /api/profiles {"email":"MIRA@example.test"}` | 409 |
| Duplicate email on update | `PATCH /api/profiles/2 {"email":"mira@example.test"}` | 409 |
| Invalid input | `POST /api/profiles {"name":"","email":"not-an-email"}` | 400 with both field errors |
| Invalid input | `PATCH /api/listings/1 {"title":"  "}` | 400 |
| Invalid input | `PUT /api/listings/1` without `ownerId` | 400 |
| Invalid input | `GET /api/profiles/search` (no tag), `GET /api/profiles/abc` | 400 |
| **Survives restart** | stop the app, start it again, `GET /api/profiles`, `GET /api/listings` | both profiles and the patched Night Market are still there with the same ids |

## Postman collection

Import [`postman/film-festival-lab02.postman_collection.json`](postman/film-festival-lab02.postman_collection.json)
and run it in order against an **empty database** (delete `./data` first). It has 30 requests in four
folders: *Sample walkthrough*, *Profiles*, *Listings*, and *Errors*. Each request has a status-code test,
and the requests save `profileId`, `profile2Id` and `entryId` into collection variables for later steps.
`baseUrl` defaults to `http://localhost:8080`.

## Out of scope for Lab 02

Submission deadlines, screening links, poster uploads, jury assignments, publication,
authentication, pagination, and a global error handler are left for later labs.
