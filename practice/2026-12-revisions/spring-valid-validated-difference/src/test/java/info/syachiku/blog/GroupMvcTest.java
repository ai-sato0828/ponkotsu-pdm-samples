package info.syachiku.blog;

import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import static info.syachiku.blog.VerificationApplication.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GroupMvcTest {
    @RestController
    static class GroupProbe {
        @PostMapping("/valid")
        public boolean valid(@Valid @ModelAttribute GroupForm form, BindingResult result) {
            return result.hasFieldErrors("name");
        }

        @PostMapping("/legacy")
        public boolean legacy(@Validated(LegacyCreateGroup.class)
                              @ModelAttribute GroupForm form, BindingResult result) {
            return result.hasFieldErrors("name");
        }

        @PostMapping("/create")
        public boolean create(@Validated(CreateGroup.class)
                              @ModelAttribute GroupForm form, BindingResult result) {
            return result.hasFieldErrors("name");
        }

        @PostMapping("/both")
        public boolean both(@Validated({Default.class, LegacyCreateGroup.class})
                            @ModelAttribute GroupForm form, BindingResult result) {
            return result.hasFieldErrors("name");
        }
    }

    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new GroupProbe()).build();

    @ParameterizedTest
    @CsvSource({"/valid,true", "/legacy,false", "/create,true", "/both,true"})
    void emptyNameHasAnError(String path, boolean expected) throws Exception {
        mvc.perform(post(path).param("name", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(Boolean.toString(expected)));
    }
}
