package pe.edu.upc.latia_lati.serviceimplements;

import org.junit.jupiter.api.Test;
import pe.edu.upc.latia_lati.dtos.MedicalAppointmentDTO;
import pe.edu.upc.latia_lati.entities.HealthProfile;
import pe.edu.upc.latia_lati.entities.MedicalAppointment;
import pe.edu.upc.latia_lati.exceptions.ResourceNotFoundException;
import pe.edu.upc.latia_lati.repositories.IMedicalAppointmentRepository;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class MedicalAppointmentServiceTest {
    private final IMedicalAppointmentRepository appointmentRepository =
            mock(IMedicalAppointmentRepository.class);
    private final ProfileAccessService profileAccessService = mock(ProfileAccessService.class);
    private final MedicalAppointmentService service =
            new MedicalAppointmentService(appointmentRepository, profileAccessService);

    @Test
    void createsAppointmentForTheAuthorizedActiveProfile() {
        HealthProfile profile = new HealthProfile();
        profile.setIdHealthProfile(12L);
        when(profileAccessService.requireOwnedActiveProfile(12L)).thenReturn(profile);
        when(appointmentRepository.save(any(MedicalAppointment.class)))
                .thenAnswer(invocation -> {
                    MedicalAppointment appointment = invocation.getArgument(0);
                    appointment.setId(44L);
                    return appointment;
                });

        MedicalAppointmentDTO request = new MedicalAppointmentDTO();
        request.setProfileId(12L);
        request.setSpecialty("  Medicina general  ");
        request.setAppointmentAt(LocalDateTime.of(2026, 12, 3, 9, 30));
        request.setLocation("  Consultorio 204  ");
        request.setReminder("  Un día antes  ");

        MedicalAppointmentDTO response = service.create(request);

        assertEquals(44L, response.getId());
        assertEquals(12L, response.getProfileId());
        assertEquals("Medicina general", response.getSpecialty());
        assertEquals("Consultorio 204", response.getLocation());
        verify(profileAccessService).requireOwnedActiveProfile(12L);
    }

    @Test
    void refusesToReturnAppointmentWhenItsProfileIsNotAuthorized() {
        HealthProfile profile = new HealthProfile();
        profile.setIdHealthProfile(99L);
        MedicalAppointment appointment = new MedicalAppointment();
        appointment.setHealthProfile(profile);
        when(appointmentRepository.findById(44L)).thenReturn(Optional.of(appointment));
        when(profileAccessService.requireOwnedActiveProfile(99L))
                .thenThrow(new org.springframework.security.access.AccessDeniedException("denied"));

        assertThrows(org.springframework.security.access.AccessDeniedException.class,
                () -> service.getById(44L));
    }
}
