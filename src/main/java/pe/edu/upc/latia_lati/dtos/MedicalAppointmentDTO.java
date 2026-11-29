package pe.edu.upc.latia_lati.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class MedicalAppointmentDTO {
    private Long id;

    @NotNull(message = "El perfil es obligatorio")
    @Positive(message = "El perfil no es válido")
    private Long profileId;

    @NotBlank(message = "La especialidad o el motivo es obligatorio")
    @Size(max = 120, message = "La especialidad admite hasta 120 caracteres")
    private String specialty;

    @NotNull(message = "La fecha y hora son obligatorias")
    private LocalDateTime appointmentAt;

    @NotBlank(message = "El lugar es obligatorio")
    @Size(max = 180, message = "El lugar admite hasta 180 caracteres")
    private String location;

    @Size(max = 120, message = "El recordatorio admite hasta 120 caracteres")
    private String reminder;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProfileId() {
        return profileId;
    }

    public void setProfileId(Long profileId) {
        this.profileId = profileId;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public LocalDateTime getAppointmentAt() {
        return appointmentAt;
    }

    public void setAppointmentAt(LocalDateTime appointmentAt) {
        this.appointmentAt = appointmentAt;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getReminder() {
        return reminder;
    }

    public void setReminder(String reminder) {
        this.reminder = reminder;
    }
}
