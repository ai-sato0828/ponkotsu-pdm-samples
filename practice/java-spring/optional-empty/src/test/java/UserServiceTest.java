import org.junit.jupiter.api.Test;
import java.util.Optional;
import java.util.NoSuchElementException;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {
    private final UserRepository repository = mock(UserRepository.class);
    private final UserService service = new UserService(repository);

    @Test
    void 利用者が存在しない場合は業務例外() {
        when(repository.findById("U999"))
                .thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> service.getUser("U999"));

        assertEquals("U999", exception.getUserId());
    }

    @Test
    void 利用者がいればそのまま返す() {
        User user = new User("U001");
        when(repository.findById("U001")).thenReturn(Optional.of(user));

        assertSame(user, service.getUser("U001"));
    }

    @Test
    void 空の結果から直接getすると例外になる() {
        when(repository.findById("U999")).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> repository.findById("U999").get());
    }
}
