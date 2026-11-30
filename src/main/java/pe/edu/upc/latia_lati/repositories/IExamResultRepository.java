package pe.edu.upc.latia_lati.repositories;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.upc.latia_lati.entities.ExamResult;
import pe.edu.upc.latia_lati.entities.ClinicalRecord;

import java.util.List;

@Repository
public interface IExamResultRepository extends JpaRepository<ExamResult, Long> {
    List<ExamResult> findByClinicalRecord_IdClinicalRecord(Long clinicalRecordId);

    // Reporte: cantidad de resultados de examen por parámetro
    @Query("SELECT e.parameterName, COUNT(e) FROM ExamResult e GROUP BY e.parameterName ORDER BY COUNT(e) DESC")
    List<Object[]> cantidadPorParametro();
}
