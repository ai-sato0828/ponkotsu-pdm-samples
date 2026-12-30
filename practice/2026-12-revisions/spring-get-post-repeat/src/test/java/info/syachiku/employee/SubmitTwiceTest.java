package info.syachiku.employee;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "sample.suite=submit-twice")
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class SubmitTwiceTest {
    @Autowired MockMvc mvc;
    @Autowired EmployeeDirectory employees;

    @Test
    void 一覧のGETと入力エラーのPOSTはどちらも200で登録はされない() throws Exception {
        assertThat(employees.findAll()).extracting(Employee::name).containsExactly("田中");
        mvc.perform(get("/employees").param("name", "鈴木"))
                .andExpect(status().isOk()).andExpect(view().name("employees/list"));
        assertThat(employees.findAll()).hasSize(1);
        mvc.perform(post("/employees").param("name", " "))
                .andExpect(status().isOk()).andExpect(view().name("employees/form"))
                .andExpect(model().attributeHasFieldErrors("employeeForm", "name"));
        assertThat(employees.findAll()).hasSize(1);
    }

    @Test
    void 詳細を二度GETしても登録は一回で同じPOSTの再送では二回になる() throws Exception {
        assertThat(employees.findAll()).hasSize(1);
        mvc.perform(post("/employees").param("name", "鈴木"))
                .andExpect(status().isFound()).andExpect(redirectedUrl("/employees/11"));
        assertThat(employees.findAll()).hasSize(2);
        for (int i = 0; i < 2; i++) {
            mvc.perform(get("/employees/11")).andExpect(status().isOk());
            assertThat(employees.findAll()).hasSize(2);
        }
        mvc.perform(post("/employees").param("name", "鈴木"))
                .andExpect(status().isFound()).andExpect(redirectedUrl("/employees/12"));
        assertThat(employees.findAll()).extracting(Employee::name)
                .containsExactly("田中", "鈴木", "鈴木");
    }

    @Test
    void 削除を繰り返したとき最終状態は同じでも応答が異なる() throws Exception {
        assertThat(employees.findAll()).extracting(Employee::id).containsExactly(10L);
        mvc.perform(delete("/api/employees/10")).andExpect(status().isNoContent());
        assertThat(employees.findAll()).isEmpty();
        mvc.perform(delete("/api/employees/10")).andExpect(status().isNotFound());
        assertThat(employees.findAll()).isEmpty();
    }
}
