package pe.edu.upc.latia_lati.serviceimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.latia_lati.dtos.MonthlyDocumentCountDTO;
import pe.edu.upc.latia_lati.entities.HealthProfile;
import pe.edu.upc.latia_lati.entities.MedicalDocuments;
import pe.edu.upc.latia_lati.exceptions.BusinessRuleException;
import pe.edu.upc.latia_lati.exceptions.ResourceNotFoundException;
import pe.edu.upc.latia_lati.repositories.IHealthProfileRepository;
import pe.edu.upc.latia_lati.repositories.IMedicalDocumentsRepository;
import pe.edu.upc.latia_lati.securities.UsuarioActual;
import pe.edu.upc.latia_lati.serviceinterfaces.IMedicalDocumentsService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class MedicalDocumentsServiceImplement implements IMedicalDocumentsService {
    private final IMedicalDocumentsRepository mDR;
    private final IHealthProfileRepository hpR;
    private final UsuarioActual usuarioActual;
    public MedicalDocumentsServiceImplement(IMedicalDocumentsRepository mDR, IHealthProfileRepository hpR, UsuarioActual usuarioActual) {
        this.mDR = mDR;
        this.hpR = hpR;
        this.usuarioActual = usuarioActual;
    }
    @Override
    public void insert(MedicalDocuments medicalDocuments) {
        mDR.save(medicalDocuments);
    }

    @Override
    public List<MedicalDocuments> list() {
        return mDR.findAll();
    }

    @Override
    public void update(MedicalDocuments medicalDocuments) {
        mDR.save(medicalDocuments);
    }

    @Override
    public void delete(Long idMedicalDocuments) {
        mDR.deleteById(idMedicalDocuments);
    }



    @Override
    public Optional<MedicalDocuments> listId(Long id) {
        return mDR.findById(id);
    }

    @Override
    public List<MedicalDocuments> buscarDocumentosPorFecha(LocalDate documentDate) {
        return mDR.findByDocumentDate(documentDate);
    }

    @Override
    public List<MedicalDocuments> buscarDocumentosPorUsuario(Long userId) {
        return mDR.buscarDocumentosPorUsuario(userId);
    }

    @Override
    public List<MedicalDocuments> buscarLineaDeTiempo(Long profileId, LocalDate startDate, LocalDate endDate, String documentType) {
        String tipo = validarFiltros(startDate, endDate, documentType);
        Long ownerId = validarPerfil(profileId);
        return mDR.buscarLineaDeTiempo(profileId, ownerId, startDate, endDate, tipo);
    }

    @Override
    public List<MonthlyDocumentCountDTO> contarPorMes(Long profileId, LocalDate startDate, LocalDate endDate, String documentType) {
        String tipo = validarFiltros(startDate, endDate, documentType);
        Long ownerId = validarPerfil(profileId);
        List<MonthlyDocumentCountDTO> lista = new ArrayList<>();
        for (Object[] fila : mDR.contarPorMes(profileId, ownerId, startDate, endDate, tipo)) {
            lista.add(new MonthlyDocumentCountDTO(((Number) fila[0]).intValue(),
                    ((Number) fila[1]).intValue(), ((Number) fila[2]).longValue()));
        }
        return lista;
    }

    // Fechas obligatorias, la final no antes que la inicial y como máximo 60 meses
    private String validarFiltros(LocalDate startDate, LocalDate endDate, String documentType) {
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw new BusinessRuleException("La fecha final debe ser igual o posterior a la inicial");
        }
        if (startDate.plusMonths(60).isBefore(endDate)) {
            throw new BusinessRuleException("Elige un intervalo de hasta 60 meses");
        }
        String tipo = documentType == null ? "" : documentType.trim();
        if (tipo.length() > 50) {
            throw new BusinessRuleException("El tipo de documento admite hasta 50 caracteres");
        }
        return tipo;
    }

    // ADMIN y DOCTOR ven cualquier perfil; el PACIENTE solo los suyos
    private Long validarPerfil(Long profileId) {
        HealthProfile perfil = hpR.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el perfil de salud con el id: " + profileId));
        Long ownerId = usuarioActual.idFiltro();
        if (ownerId != null && !perfil.getOwnerUser().getIdUser().equals(ownerId)) {
            throw new ResourceNotFoundException("No existe el perfil de salud con el id: " + profileId);
        }
        return ownerId;
    }
}
