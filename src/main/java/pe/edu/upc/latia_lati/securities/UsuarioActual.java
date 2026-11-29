package pe.edu.upc.latia_lati.securities;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import pe.edu.upc.latia_lati.entities.Users;
import pe.edu.upc.latia_lati.repositories.IUsersRepository;

// Dice quién está logueado y qué puede ver:
// ADMIN y DOCTOR ven todos los registros; PACIENTE (o USER) solo los de sus propios perfiles
@Component
public class UsuarioActual {
    private final IUsersRepository uR;

    public UsuarioActual(IUsersRepository uR) {
        this.uR = uR;
    }

    public boolean veTodo() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return false;
        }
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_DOCTOR"));
    }

    // ADMIN o DOCTOR: devuelve null (ve todo). PACIENTE o USER: devuelve su id (solo ve lo suyo).
    public Long idFiltro() {
        if (veTodo()) {
            return null;
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new AccessDeniedException("Inicia sesión para continuar");
        }
        Users usuario = uR.findByEmail(auth.getName())
                .or(() -> uR.findByUsername(auth.getName()))
                .orElseThrow(() -> new AccessDeniedException("La cuenta de la sesión ya no existe"));
        return usuario.getIdUser();
    }
}
