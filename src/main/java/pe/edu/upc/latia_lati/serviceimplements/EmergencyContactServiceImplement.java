package pe.edu.upc.latia_lati.serviceimplements;

import java.util.List;
import java.util.Optional;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import pe.edu.upc.latia_lati.securities.UsuarioActual;
import pe.edu.upc.latia_lati.entities.*;
import pe.edu.upc.latia_lati.repositories.*;
import pe.edu.upc.latia_lati.exceptions.*;
import pe.edu.upc.latia_lati.serviceinterfaces.IEmergencyContactService;

@Service
public class EmergencyContactServiceImplement implements IEmergencyContactService {
    private static final int MAXIMO_CONTACTOS = 5;

    private final IEmergencyContactRepository ecR;
    private final UsuarioActual ua;

    public EmergencyContactServiceImplement(IEmergencyContactRepository ecR, UsuarioActual ua) {
        this.ecR = ecR;
        this.ua = ua;
    }

    // ADMIN y DOCTOR ven todo; el PACIENTE solo los contactos de sus propios perfiles
    private boolean esPropio(EmergencyContact ec, Long dueno) {
        return dueno == null || ec.getHealthProfile().getOwnerUser().getIdUser().equals(dueno);
    }

    private void verificarPerfilPropio(EmergencyContact ec) {
        if (!esPropio(ec, ua.idFiltro())) {
            throw new AccessDeniedException("Ese perfil de salud no te pertenece");
        }
    }

    // Regla del negocio: cada perfil de salud puede tener como máximo 5 contactos de emergencia
    private void verificarMaximo(EmergencyContact ec) {
        Long idPerfil = ec.getHealthProfile().getIdHealthProfile();
        long cantidad = ec.getIdEmergencyContact() == null
                ? ecR.countByHealthProfile_IdHealthProfile(idPerfil)
                : ecR.countByHealthProfile_IdHealthProfileAndIdEmergencyContactNot(idPerfil, ec.getIdEmergencyContact());
        if (cantidad >= MAXIMO_CONTACTOS) {
            throw new BusinessRuleException(
                    "Este perfil ya tiene " + MAXIMO_CONTACTOS + " contactos de emergencia, que es el máximo permitido");
        }
    }

    @Override
    public void insert(EmergencyContact emergencyContact) {
        verificarPerfilPropio(emergencyContact);
        verificarMaximo(emergencyContact);
        ecR.save(emergencyContact);
    }

    @Override
    public List<EmergencyContact> list() {
        Long dueno = ua.idFiltro();
        return dueno == null ? ecR.findAll() : ecR.findByHealthProfile_OwnerUser_IdUser(dueno);
    }

    @Override
    public void update(EmergencyContact emergencyContact) {
        verificarPerfilPropio(emergencyContact);
        verificarMaximo(emergencyContact);
        ecR.save(emergencyContact);
    }

    @Override
    public void delete(Long idEmergencyContact) {
        ecR.deleteById(idEmergencyContact);
    }

    @Override
    public Optional<EmergencyContact> listId(Long id) {
        Long dueno = ua.idFiltro();
        return ecR.findById(id).filter(ec -> esPropio(ec, dueno));
    }

    @Override
    public List<EmergencyContact> listarPrincipales() {
        Long dueno = ua.idFiltro();
        return dueno == null
                ? ecR.findByPrimaryContactTrue()
                : ecR.findByPrimaryContactTrueAndHealthProfile_OwnerUser_IdUser(dueno);
    }

    @Override
    public List<Object[]> fichaEmergencia() {
        return ecR.getEmergencyCards(ua.idFiltro());
    }

    @Override
    public List<Object[]> cantidadPorParentesco() {
        return ecR.getTotalContactsByRelationship(ua.idFiltro());
    }

    @Override
    public List<Object[]> cantidadPorPerfil() {
        return ecR.getTotalContactsByProfile(ua.idFiltro());
    }
}