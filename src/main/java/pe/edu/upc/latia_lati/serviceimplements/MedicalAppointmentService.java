package pe.edu.upc.latia_lati.serviceimplements;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upc.latia_lati.dtos.MedicalAppointmentDTO;
import pe.edu.upc.latia_lati.entities.HealthProfile;
import pe.edu.upc.latia_lati.entities.MedicalAppointment;
import pe.edu.upc.latia_lati.exceptions.ResourceNotFoundException;
import pe.edu.upc.latia_lati.repositories.IMedicalAppointmentRepository;

import java.util.List;

@Service
public class MedicalAppointmentService {
    private final IMedicalAppointmentRepository appointmentRepository;
    private final ProfileAccessService profileAccessService;

    public MedicalAppointmentService(
            IMedicalAppointmentRepository appointmentRepository,
            ProfileAccessService profileAccessService) {
        this.appointmentRepository = appointmentRepository;
        this.profileAccessService = profileAccessService;
    }

    @Transactional(readOnly = true)
    public List<MedicalAppointmentDTO> listByProfile(Long profileId) {
        profileAccessService.requireOwnedActiveProfile(profileId);
        return appointmentRepository.findByHealthProfile_IdHealthProfileOrderByAppointmentAtAsc(profileId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public MedicalAppointmentDTO getById(Long id) {
        MedicalAppointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la cita solicitada."));
        profileAccessService.requireOwnedActiveProfile(
                appointment.getHealthProfile().getIdHealthProfile());
        return toDto(appointment);
    }

    @Transactional
    public MedicalAppointmentDTO create(MedicalAppointmentDTO request) {
        HealthProfile profile = profileAccessService.requireOwnedActiveProfile(request.getProfileId());
        MedicalAppointment appointment = new MedicalAppointment();
        appointment.setHealthProfile(profile);
        appointment.setSpecialty(request.getSpecialty().trim());
        appointment.setAppointmentAt(request.getAppointmentAt());
        appointment.setLocation(request.getLocation().trim());
        appointment.setReminder(request.getReminder() == null || request.getReminder().isBlank()
                ? null
                : request.getReminder().trim());
        return toDto(appointmentRepository.save(appointment));
    }

    private MedicalAppointmentDTO toDto(MedicalAppointment appointment) {
        MedicalAppointmentDTO dto = new MedicalAppointmentDTO();
        dto.setId(appointment.getId());
        dto.setProfileId(appointment.getHealthProfile().getIdHealthProfile());
        dto.setSpecialty(appointment.getSpecialty());
        dto.setAppointmentAt(appointment.getAppointmentAt());
        dto.setLocation(appointment.getLocation());
        dto.setReminder(appointment.getReminder());
        return dto;
    }
}
