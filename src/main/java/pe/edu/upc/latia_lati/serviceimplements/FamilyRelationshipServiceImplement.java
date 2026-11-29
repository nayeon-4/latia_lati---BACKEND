package pe.edu.upc.latia_lati.serviceimplements;

import java.util.List;
import java.util.Optional;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import pe.edu.upc.latia_lati.securities.UsuarioActual;
import pe.edu.upc.latia_lati.entities.FamilyRelationship;
import pe.edu.upc.latia_lati.repositories.IFamilyRelationshipRepository;
import pe.edu.upc.latia_lati.serviceinterfaces.IFamilyRelationshipService;

@Service
public class FamilyRelationshipServiceImplement implements IFamilyRelationshipService {
    private final IFamilyRelationshipRepository frR;
    private final UsuarioActual ua;

    public FamilyRelationshipServiceImplement(IFamilyRelationshipRepository frR, UsuarioActual ua) {
        this.frR = frR;
        this.ua = ua;
    }

    // ADMIN y DOCTOR ven todo; el PACIENTE solo las relaciones donde alguno de los dos perfiles es suyo
    private boolean esPropia(FamilyRelationship fr, Long dueno) {
        return dueno == null
                || fr.getOriginProfile().getOwnerUser().getIdUser().equals(dueno)
                || fr.getRelativeProfile().getOwnerUser().getIdUser().equals(dueno);
    }

    private void verificarPropia(FamilyRelationship fr) {
        if (!esPropia(fr, ua.idFiltro())) {
            throw new AccessDeniedException("Esos perfiles de salud no te pertenecen");
        }
    }

    @Override
    public void insert(FamilyRelationship familyRelationship) {
        verificarPropia(familyRelationship);
        frR.save(familyRelationship);
    }

    @Override
    public List<FamilyRelationship> list() {
        Long dueno = ua.idFiltro();
        return dueno == null
                ? frR.findAll()
                : frR.findByOriginProfile_OwnerUser_IdUserOrRelativeProfile_OwnerUser_IdUser(dueno, dueno);
    }

    @Override
    public void update(FamilyRelationship familyRelationship) {
        verificarPropia(familyRelationship);
        frR.save(familyRelationship);
    }

    @Override
    public void delete(Long idFamilyRelationship) {
        frR.deleteById(idFamilyRelationship);
    }

    @Override
    public Optional<FamilyRelationship> listId(Long id) {
        Long dueno = ua.idFiltro();
        return frR.findById(id).filter(fr -> esPropia(fr, dueno));
    }

    // Usado por la HU73 (relaciones de un perfil, como origen o como familiar)
    @Override
    public List<FamilyRelationship> listarPorPerfil(Long idHealthProfile) {
        Long dueno = ua.idFiltro();
        return frR.findByOriginProfile_IdHealthProfileOrRelativeProfile_IdHealthProfile(
                        idHealthProfile, idHealthProfile)
                .stream()
                .filter(fr -> esPropia(fr, dueno))
                .toList();
    }

    @Override
    public boolean existeRelacion(Long idOriginProfile, Long idRelativeProfile) {
        return frR.existsByOriginProfile_IdHealthProfileAndRelativeProfile_IdHealthProfile(
                idOriginProfile, idRelativeProfile);
    }

    @Override
    public List<Object[]> cantidadPorTipo() {
        return frR.getTotalRelationshipsByType(ua.idFiltro());
    }

    @Override
    public List<Object[]> cantidadPorPerfil() {
        return frR.getTotalRelativesByProfile(ua.idFiltro());
    }
}