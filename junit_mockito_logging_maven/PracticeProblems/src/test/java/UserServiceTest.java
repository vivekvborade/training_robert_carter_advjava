import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository repository;

    @InjectMocks
    private UserService userService;

    @Test
    void returnsUserNameForExistingUser() {
        when(repository.findById(1)).thenReturn(
                Optional.of(new User(1, "Alice"))
        );

        assertEquals("Alice", userService.getUserName(1));
        verify(repository).findById(1);
    }

    @Test
    void throwsExceptionForMissingUser() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.getUserName(99)
        );
        verify(repository).findById(99);
    }
}
