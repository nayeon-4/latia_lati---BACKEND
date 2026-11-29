package pe.edu.upc.latia_lati.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upc.latia_lati.entities.MedicalAppointment;

import java.util.List;

public interface IMedicalAppointmentRepository extends JpaRepository<MedicalAppointment, Long> {
    List<MedicalAppointment> findByHealthProfile_IdHealthProfileOrderByAppointmentAtAsc(Long profileId);
}
