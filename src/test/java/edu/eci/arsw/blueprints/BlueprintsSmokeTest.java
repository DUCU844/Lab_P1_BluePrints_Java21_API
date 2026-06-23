package edu.eci.arsw.blueprints;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BlueprintsSmokeTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void contextLoads() {}

    @Test
    void getAllBlueprintsReturns200() throws Exception {
        mvc.perform(get("/api/v1/blueprints"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void getBlueprintsByKnownAuthorReturns200() throws Exception {
        mvc.perform(get("/api/v1/blueprints/john"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void getBlueprintsByUnknownAuthorReturns404() throws Exception {
        mvc.perform(get("/api/v1/blueprints/nobody_xyz"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404));
    }

    @Test
    void getBlueprintByAuthorAndNameReturns200() throws Exception {
        mvc.perform(get("/api/v1/blueprints/john/house"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.author").value("john"))
                .andExpect(jsonPath("$.data.name").value("house"));
    }

    @Test
    void getMissingBlueprintReturns404() throws Exception {
        mvc.perform(get("/api/v1/blueprints/john/nonexistent"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404));
    }

    @Test
    void createNewBlueprintReturns201() throws Exception {
        String body = """
                {"author":"smoketest","name":"plan1","points":[{"x":1,"y":1},{"x":2,"y":2}]}
                """;
        mvc.perform(post("/api/v1/blueprints")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(201));
    }

    @Test
    void createDuplicateBlueprintReturns409() throws Exception {
        String body = """
                {"author":"john","name":"house","points":[{"x":1,"y":1}]}
                """;
        mvc.perform(post("/api/v1/blueprints")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409));
    }

    @Test
    void addPointToBlueprintReturns202() throws Exception {
        mvc.perform(put("/api/v1/blueprints/john/house/points")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"x\":99,\"y\":99}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.code").value(202));
    }

    @Test
    void addPointToMissingBlueprintReturns404() throws Exception {
        mvc.perform(put("/api/v1/blueprints/nobody/nothing/points")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"x\":1,\"y\":1}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404));
    }
}
