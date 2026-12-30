package ma.fstsettat.workflowrh.security;

import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.entity.User;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;

public class CustomUserDetailsServiceTest {

    @Test
    void loadUserByUsername_disabledAccount_shouldBeDisabled() {
        UserRepository userRepository = Mockito.mock(UserRepository.class);
        CustomUserDetailsService service = new CustomUserDetailsService(userRepository);

        User u = new User();
        u.setEmail("disabled@localhost");
        u.setPassword("secret");
        u.setActive(false);
        Role r = new Role(RoleName.EMPLOYE);
        u.setRole(r);

        Mockito.when(userRepository.findByEmail("disabled@localhost")).thenReturn(Optional.of(u));

        UserDetails ud = service.loadUserByUsername("disabled@localhost");
        assertThat(ud.isEnabled()).isFalse();
        assertThat(ud.getUsername()).isEqualTo("disabled@localhost");
    }
}
