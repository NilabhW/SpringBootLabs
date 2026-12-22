package edu.sst.filmfestivalsubmissionportal;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.concurrent.atomic.AtomicInteger;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end checks of the Lab 02 verification list, against an in-memory H2 database.
 * Each test creates its own data with unique e-mails, so tests are independent of order.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:api;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class ApiIntegrationTests {

    private static final AtomicInteger SEQ = new AtomicInteger();

    @Autowired
    private MockMvc mvc;

    // ---------- helpers ----------

    private ResultActions send(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder req,
                               String json) throws Exception {
        return mvc.perform(req.contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private static String uniqueEmail(String prefix) {
        return prefix + SEQ.incrementAndGet() + "@example.test";
    }

    private long createProfile(String name, String email, String bio, String tagsJson) throws Exception {
        String body = send(post("/api/profiles"), """
                {"name":"%s","email":"%s","bio":"%s","tags":%s}
                """.formatted(name, email, bio, tagsJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createEntry(String title, String synopsis, String tagsJson, long ownerId) throws Exception {
        String body = send(post("/api/listings"), """
                {"title":"%s","synopsis":"%s","tags":%s,"ownerId":%d}
                """.formatted(title, synopsis, tagsJson, ownerId))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    // ---------- the walkthrough from the brief ----------

    @Test
    void sampleWalkthrough_miraSenAndNightMarket() throws Exception {
        String email = uniqueEmail("mira");
        long miraId = createProfile("Mira Sen", email, "Independent documentary filmmaker", "[\"documentary\"]");
        long entryId = createEntry("Night Market", "Short documentary about an evening market",
                "[\"short-film\"]", miraId);

        mvc.perform(get("/api/profiles/search").param("tag", "documentary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem((int) miraId)));

        mvc.perform(get("/api/listings/search").param("tag", "short-film"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem((int) entryId)));

        mvc.perform(get("/api/listings/by-owner/{ownerId}", miraId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(entryId))
                .andExpect(jsonPath("$[0].title").value("Night Market"))
                .andExpect(jsonPath("$[0].ownerId").value(miraId));
    }

    // ---------- create / list / retrieve: responses are DTOs ----------

    @Test
    void profileCreateListRetrieve_returnDtoFields() throws Exception {
        String email = uniqueEmail("dto");
        long id = createProfile("Dto Person", email, "Bio", "[\"Drama\", \"drama\", \" Comedy \"]");

        mvc.perform(get("/api/profiles/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Dto Person"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.bio").value("Bio"))
                // tags are trimmed, lower-cased, de-duplicated and sorted
                .andExpect(jsonPath("$.tags", contains("comedy", "drama")));

        mvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem((int) id)));
    }

    @Test
    void entryCreateListRetrieve_returnDtoFields() throws Exception {
        long owner = createProfile("Owner", uniqueEmail("owner"), "b", "[]");
        long id = createEntry("Title", "Synopsis", "[\"Feature\"]", owner);

        mvc.perform(get("/api/listings/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value("Title"))
                .andExpect(jsonPath("$.synopsis").value("Synopsis"))
                .andExpect(jsonPath("$.tags", contains("feature")))
                .andExpect(jsonPath("$.ownerId").value(owner))
                // the entity's owner object is not leaked, only its id
                .andExpect(jsonPath("$.owner").doesNotExist());

        mvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem((int) id)));
    }

    // ---------- PUT / PATCH ----------

    @Test
    void profilePut_replacesWholeStateAndKeepsId() throws Exception {
        long id = createProfile("Old", uniqueEmail("put"), "Old bio", "[\"old\"]");
        String newEmail = uniqueEmail("put-new");

        send(put("/api/profiles/{id}", id), """
                {"id":999,"name":"New","email":"%s","tags":["new"]}
                """.formatted(newEmail))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("New"))
                .andExpect(jsonPath("$.email").value(newEmail))
                .andExpect(jsonPath("$.bio").value(nullValue()))   // omitted in PUT => cleared
                .andExpect(jsonPath("$.tags", contains("new")));
    }

    @Test
    void profilePut_missingRequiredField_is400() throws Exception {
        long id = createProfile("P", uniqueEmail("put400"), "b", "[]");
        send(put("/api/profiles/{id}", id), """
                {"name":"Only name"}
                """).andExpect(status().isBadRequest());
    }

    @Test
    void profilePatch_oneFieldPreservesTheRest_andExplicitNullIsIgnored() throws Exception {
        String email = uniqueEmail("patch");
        long id = createProfile("Patch Me", email, "Keep this bio", "[\"documentary\"]");

        send(patch("/api/profiles/{id}", id), """
                {"name":"Patched Name"}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Patched Name"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.bio").value("Keep this bio"))
                .andExpect(jsonPath("$.tags", contains("documentary")));

        // explicit null means "no change", same as leaving the field out
        send(patch("/api/profiles/{id}", id), """
                {"bio":null,"tags":null}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio").value("Keep this bio"))
                .andExpect(jsonPath("$.tags", contains("documentary")));

        // empty string clears the optional bio; empty list clears tags
        send(patch("/api/profiles/{id}", id), """
                {"bio":"","tags":[]}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio").value(nullValue()))
                .andExpect(jsonPath("$.tags", hasSize(0)))
                .andExpect(jsonPath("$.name").value("Patched Name"));
    }

    @Test
    void profilePatch_blankName_is400() throws Exception {
        long id = createProfile("P", uniqueEmail("patch400"), "b", "[]");
        send(patch("/api/profiles/{id}", id), """
                {"name":"   "}
                """).andExpect(status().isBadRequest());
    }

    @Test
    void entryPutAndPatch() throws Exception {
        long owner = createProfile("O", uniqueEmail("eo"), "b", "[]");
        long other = createProfile("O2", uniqueEmail("eo2"), "b", "[]");
        long id = createEntry("T", "S", "[\"a\"]", owner);

        send(patch("/api/listings/{id}", id), """
                {"title":"T2","synopsis":null}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value("T2"))
                .andExpect(jsonPath("$.synopsis").value("S"))
                .andExpect(jsonPath("$.tags", contains("a")))
                .andExpect(jsonPath("$.ownerId").value(owner));

        send(put("/api/listings/{id}", id), """
                {"title":"T3","tags":["b"],"ownerId":%d}
                """.formatted(other))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value("T3"))
                .andExpect(jsonPath("$.synopsis").value(nullValue()))
                .andExpect(jsonPath("$.tags", contains("b")))
                .andExpect(jsonPath("$.ownerId").value(other));

        send(put("/api/listings/{id}", id), """
                {"title":"T3","tags":["b"]}
                """).andExpect(status().isBadRequest());

        send(patch("/api/listings/{id}", id), """
                {"ownerId":999999}
                """).andExpect(status().isNotFound());
    }

    // ---------- search ----------

    @Test
    void tagSearch_isCaseInsensitiveCompleteMatchAndDistinct() throws Exception {
        String tag = "noir" + SEQ.incrementAndGet();
        long id = createProfile("Noir", uniqueEmail("noir"), "b", "[\"" + tag + "\", \"other\"]");
        long entry = createEntry("Noir film", "s", "[\"" + tag + "\"]", id);

        mvc.perform(get("/api/profiles/search").param("tag", tag.toUpperCase()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(id));

        mvc.perform(get("/api/listings/search").param("tag", "  " + tag.toUpperCase() + " "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(entry));

        // a partial tag is not a match
        mvc.perform(get("/api/profiles/search").param("tag", tag.substring(0, 3)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", not(hasItem((int) id))));
    }

    @Test
    void tagSearch_noResults_returnsEmptyArray() throws Exception {
        mvc.perform(get("/api/profiles/search").param("tag", "no-such-tag-xyz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/listings/search").param("tag", "no-such-tag-xyz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void tagSearch_missingOrBlankTag_is400() throws Exception {
        mvc.perform(get("/api/profiles/search")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/listings/search").param("tag", " ")).andExpect(status().isBadRequest());
    }

    // ---------- errors ----------

    @Test
    void invalidInput_is400() throws Exception {
        send(post("/api/profiles"), """
                {"name":"","email":"not-an-email"}
                """).andExpect(status().isBadRequest());
        send(post("/api/profiles"), "{ broken json").andExpect(status().isBadRequest());
        send(post("/api/listings"), """
                {"title":"No owner"}
                """).andExpect(status().isBadRequest());
        mvc.perform(get("/api/profiles/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void missingRecord_is404() throws Exception {
        mvc.perform(get("/api/profiles/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/listings/999999")).andExpect(status().isNotFound());
        send(put("/api/profiles/999999"), """
                {"name":"n","email":"%s","tags":[]}
                """.formatted(uniqueEmail("ghost"))).andExpect(status().isNotFound());
        send(patch("/api/listings/999999"), "{}").andExpect(status().isNotFound());
    }

    @Test
    void createEntryForUnknownOwner_is404() throws Exception {
        send(post("/api/listings"), """
                {"title":"Orphan","tags":[],"ownerId":999999}
                """).andExpect(status().isNotFound());
    }

    @Test
    void duplicateEmail_is409_caseInsensitive() throws Exception {
        String email = uniqueEmail("dup");
        long first = createProfile("First", email, "b", "[]");
        long second = createProfile("Second", uniqueEmail("dup2"), "b", "[]");

        send(post("/api/profiles"), """
                {"name":"Again","email":"%s"}
                """.formatted(email.toUpperCase())).andExpect(status().isConflict());

        send(patch("/api/profiles/{id}", second), """
                {"email":"%s"}
                """.formatted(email)).andExpect(status().isConflict());

        // re-saving a profile with its own email is not a conflict
        send(patch("/api/profiles/{id}", first), """
                {"email":"%s"}
                """.formatted(email.toUpperCase())).andExpect(status().isOk());
    }

    @Test
    void byOwner_existingOwnerWithAndWithoutListings_andUnknownOwner() throws Exception {
        long owner = createProfile("Many", uniqueEmail("many"), "b", "[]");
        long empty = createProfile("None", uniqueEmail("none"), "b", "[]");
        long e1 = createEntry("One", "s", "[]", owner);
        long e2 = createEntry("Two", "s", "[]", owner);

        mvc.perform(get("/api/listings/by-owner/{id}", owner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", containsInAnyOrder((int) e1, (int) e2)));

        mvc.perform(get("/api/listings/by-owner/{id}", empty))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mvc.perform(get("/api/listings/by-owner/999999"))
                .andExpect(status().isNotFound());
    }
}
