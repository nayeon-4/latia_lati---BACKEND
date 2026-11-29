package pe.edu.upc.latia_lati.serviceimplements;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import pe.edu.upc.latia_lati.entities.Users;
import pe.edu.upc.latia_lati.repositories.IHealthProfileRepository;
import pe.edu.upc.latia_lati.repositories.IUsersRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProfileAccessServiceTest {
    private final IHealthProfileRepository profileRepository = mock(IHealthProfileRepository.class);
    private final IUsersRepository usersRepository = mock(IUsersRepository.class);
    private final ProfileAccessService service =
            new ProfileAccessService(profileRepository, usersRepository);

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deniesProfileThatIsNotOwnedByAuthenticatedUser() {
        String email = "user@example.test";
        Users user = new Users();
        user.setIdUser(7L);
        user.setEmail(email);
        user.setActive(true);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(email, "test", List.of()));
        when(usersRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(profileRepository.findByIdHealthProfileAndOwnerUser_IdUserAndActiveTrue(81L, 7L))
                .thenReturn(Optional.empty());

        assertThrows(AccessDeniedException.class, () -> service.requireOwnedActiveProfile(81L));
    }
}
