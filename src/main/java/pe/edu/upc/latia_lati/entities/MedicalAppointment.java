package pe.edu.upc.latia_lati.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "medical_appointments")
public class MedicalAppointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "idHealthProfile", nullable = false)
    private HealthProfile healthProfile;

    @Column(name = "specialty", nullable = false, length = 120)
    private String specialty;

    @Column(name = "appointmentAt", nullable = false)
    private LocalDateTime appointmentAt;

    @Column(name = "location", nullable = false, length = 180)
    private String location;

    @Column(name = "reminder", length = 120)
    private String reminder;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public HealthProfile getHealthProfile() {
        return healthProfile;
    }

    public void setHealthProfile(HealthProfile healthProfile) {
        this.healthProfile = healthProfile;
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
