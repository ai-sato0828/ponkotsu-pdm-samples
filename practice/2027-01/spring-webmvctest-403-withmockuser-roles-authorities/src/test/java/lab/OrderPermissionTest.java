package lab;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
@ContextConfiguration(classes = {OrderController.class, OrderPolicy.class,
        OrderPermissionTest.TestOrders.class, InMemoryUserDetailsManager.class})
class OrderPermissionTest {
    static class TestOrders implements OrderController.OrderService {
        int calls;

        @Override
        public String list() {
            calls++;
            return "order-42";
        }
    }

    @Autowired MockMvc mvc;
    @Autowired TestOrders orders;

    @BeforeEach
    void clearCalls() {
        orders.calls = 0;
    }

    private void checkAuthority(String expected) {
        var user = SecurityContextHolder.getContext().getAuthentication();
        assertThat(user.isAuthenticated()).isTrue();
        assertThat(user.getAuthorities()).extracting(GrantedAuthority::getAuthority)
                .containsExactly(expected);
    }

    @Test
    void anonymous() throws Exception {
        mvc.perform(get("/orders")).andExpect(status().isUnauthorized());
        assertThat(orders.calls).isZero();
    }

    @Test
    @WithMockUser(roles = "ORDER_READ")
    void roleDoesNotMatch() throws Exception {
        checkAuthority("ROLE_ORDER_READ");
        mvc.perform(get("/orders")).andExpect(status().isForbidden());
        assertThat(orders.calls).isZero();
    }

    @Test
    @WithMockUser(authorities = "ORDER_READ")
    void readAllowed() throws Exception {
        checkAuthority("ORDER_READ");
        mvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(content().string("order-42"));
        assertThat(orders.calls).isOne();
    }

    @Test
    @WithMockUser(authorities = "ORDER_WRITE")
    void writeIsNotRead() throws Exception {
        checkAuthority("ORDER_WRITE");
        mvc.perform(get("/orders")).andExpect(status().isForbidden());
        assertThat(orders.calls).isZero();
    }
}
