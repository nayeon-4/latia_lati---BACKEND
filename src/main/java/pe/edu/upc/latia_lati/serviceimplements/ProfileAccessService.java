package pe.edu.upc.latia_lati.serviceimplements;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import pe.edu.upc.latia_lati.entities.HealthProfile;
import pe.edu.upc.latia_lati.entities.Users;
import pe.edu.upc.latia_lati.repositories.IHealthProfileRepository;
import pe.edu.upc.latia_lati.repositories.IUsersRepository;

@Service
public class ProfileAccessService {
    private final IHealthProfileRepository healthProfileRepository;
    private final IUsersRepository usersRepository;

    public ProfileAccessService(
            IHealthProfileRepository healthProfileRepository,
            IUsersRepository usersRepository) {
        this.healthProfileRepository = healthProfileRepository;
        this.usersRepository = usersRepository;
    }

    public HealthProfile requireOwnedActiveProfile(Long profileId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            throw new AccessDeniedException("Inicia sesión para consultar este perfil.");
        }

        String username = authentication.getName();
        Users user = usersRepository.findByEmail(username)
                .or(() -> usersRepository.findByUsername(username))
                .filter(candidate -> Boolean.TRUE.equals(candidate.getActive()))
                .orElseThrow(() -> new AccessDeniedException("La cuenta no está disponible."));

        return healthProfileRepository
                .findByIdHealthProfileAndOwnerUser_IdUserAndActiveTrue(profileId, user.getIdUser())
                .orElseThrow(() -> new AccessDeniedException("No tienes acceso a este perfil."));
    }
}
