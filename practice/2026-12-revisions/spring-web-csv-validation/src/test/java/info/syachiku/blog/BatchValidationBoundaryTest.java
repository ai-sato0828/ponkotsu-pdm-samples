package info.syachiku.blog;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BatchValidationBoundaryTest {
    @Autowired MockMvc mockMvc;
    @Autowired UserService userService;
    @Autowired Validator validator;
    @MockitoBean UserRepository userRepository;

    private static final CsvRegistrationInput INVALID =
            new CsvRegistrationInput("", "invalid", "DEV");
    private static final CsvRegistrationInput VALID =
            new CsvRegistrationInput("山田", "csv@example.com", "DEV");

    record CsvRegistrationInput(@NotBlank @Size(max = 50) String name,
                                @NotBlank @Email String email,
                                String departmentCode) {
        UserRegisterCommand toCommand() {
            return new UserRegisterCommand(name, email, departmentCode);
        }
    }

    private long registerCsv(CsvRegistrationInput row) {
        Set<ConstraintViolation<CsvRegistrationInput>> violations = validator.validate(row);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
        return userService.register(row.toCommand());
    }

    @Test
    void invalidWebJsonReturns400AndNeverChecksOrSaves() throws Exception {
        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"name":"","email":"invalid","departmentCode":"DEV"}
                            """))
                .andExpect(status().isBadRequest());
        verify(userRepository, never()).existsByEmail(any());
        verify(userRepository, never()).save(any());
        System.out.println("BATCH_BOUNDARY web-invalid status=400 businessCheck=0 save=0");
    }

    @Test
    void callingServiceDirectlyDoesNotTriggerWebValidation() {
        UserRegisterCommand command = new UserRegisterCommand("", "invalid", "DEV");
        when(userRepository.existsByEmail("invalid")).thenReturn(false);
        when(userRepository.save(command)).thenReturn(42L);

        assertThat(userService.register(command)).isEqualTo(42L);
        verify(userRepository).existsByEmail("invalid");
        verify(userRepository).save(command);
        System.out.println("BATCH_BOUNDARY direct-invalid id=42 businessCheck=1 save=1 (mock repository)");
    }

    @Test
    void invalidCsvRowIsRejectedBeforeBusinessCheckOrSave() {
        var failure = assertThrows(ConstraintViolationException.class, () -> registerCsv(INVALID));
        assertThat(failure.getConstraintViolations())
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactlyInAnyOrder("name", "email");
        verify(userRepository, never()).existsByEmail(any());
        verify(userRepository, never()).save(any());
        System.out.println("BATCH_BOUNDARY csv-invalid fields=email,name businessCheck=0 save=0");
    }

    @Test
    void validCsvRowUsesTheSameServiceAndSavesOnce() {
        var command = new UserRegisterCommand("山田", "csv@example.com", "DEV");
        when(userRepository.existsByEmail("csv@example.com")).thenReturn(false);
        when(userRepository.save(command)).thenReturn(43L);

        assertThat(registerCsv(VALID)).isEqualTo(43L);
        verify(userRepository).existsByEmail("csv@example.com");
        verify(userRepository).save(command);
        System.out.println("BATCH_BOUNDARY csv-valid id=43 businessCheck=1 save=1 (mock repository)");
    }
}
