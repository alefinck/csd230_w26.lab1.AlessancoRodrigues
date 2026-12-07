package csd230.lab1;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "app.jwt.secret=testSecretKeyForRenderHostingTestsMustBeAtLeast32Bytes!",
        "spring.datasource.url=jdbc:h2:mem:renderhostingtest;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
@ActiveProfiles("render")
@AutoConfigureMockMvc
class RenderHostingTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void spaDocumentPathsForwardToIndexHtmlWhenAuthenticated() throws Exception {
        String[] paths = {
                "/",
                "/inventory",
                "/add",
                "/magazines",
                "/add-magazine",
                "/discmags",
                "/add-discmag"
        };

        for (String path : paths) {
            mockMvc.perform(get(path))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("http://localhost/login"));
        }
    }

    @Test
    @WithMockUser(roles = "USER")
    void spaDocumentPathsResolveForAuthenticatedUser() throws Exception {
        mockMvc.perform(get("/discmags"))
                .andExpect(forwardedUrl("/index.html"));
    }

    @Test
    void syntheticListGetsReturnJsonUnderRender() throws Exception {
        mockMvc.perform(get("/api/rest/books"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/api/rest/magazines"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/api/rest/discmags"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void anonymousWriteRequestsReturnUnauthorized() throws Exception {
        mockMvc.perform(post("/api/rest/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(put("/api/rest/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(delete("/api/rest/books/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void userWriteRequestsReturnForbidden() throws Exception {
        mockMvc.perform(put("/api/rest/discmags/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void h2ConsoleIsDeniedUnderRender() throws Exception {
        mockMvc.perform(get("/h2-console"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void unknownApiDoesNotForwardToSpa() throws Exception {
        mockMvc.perform(get("/api/rest/does-not-exist"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void mvcLoginEndpointIsAccessibleAndCsrfIsPresent() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/login").with(csrf()))
                .andExpect(status().is3xxRedirection());
    }
}