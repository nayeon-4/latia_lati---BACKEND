package pe.edu.upc.latia_lati.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upc.latia_lati.entities.MedicalDocuments;
import pe.edu.upc.latia_lati.entities.HealthProfile;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface IMedicalDocumentsRepository extends JpaRepository<MedicalDocuments, Long> {
    public List<MedicalDocuments> findByDocumentDate(LocalDate documentDate);
    List<MedicalDocuments> findByHealthProfile_IdHealthProfileOrderByDocumentDateDesc(Long profileId);

    @Query(value = """
    SELECT md.*
    FROM medical_documents md
    JOIN health_profiles hp
      ON hp.id_health_profile = md.id_health_profile
    WHERE hp.id_owner_user = :userId
    """, nativeQuery = true)
    List<MedicalDocuments> buscarDocumentosPorUsuario(@Param("userId") Long userId);

    // Línea de tiempo de un perfil: documentos entre dos fechas y, si se indica, de un tipo.
    // ownerId en null = ADMIN o DOCTOR (ven todos los perfiles)
    @Query(value = """
    SELECT md.*
    FROM medical_documents md
    JOIN health_profiles hp
      ON hp.id_health_profile = md.id_health_profile
    WHERE hp.id_health_profile = :profileId
      AND (CAST(:ownerId AS BIGINT) IS NULL OR hp.id_owner_user = :ownerId)
      AND md.document_date BETWEEN :startDate AND :endDate
      AND strpos(lower(md.document_type), lower(:documentType)) > 0
    ORDER BY md.document_date DESC, md.id_medical_documents DESC
    """, nativeQuery = true)
    List<MedicalDocuments> buscarLineaDeTiempo(@Param("profileId") Long profileId, @Param("ownerId") Long ownerId,
                                               @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate,
                                               @Param("documentType") String documentType);

    // Reporte: cantidad de documentos por mes con los mismos filtros
    @Query(value = """
    SELECT CAST(date_part('year', md.document_date) AS INTEGER),
           CAST(date_part('month', md.document_date) AS INTEGER),
           COUNT(*)
    FROM medical_documents md
    JOIN health_profiles hp
      ON hp.id_health_profile = md.id_health_profile
    WHERE hp.id_health_profile = :profileId
      AND (CAST(:ownerId AS BIGINT) IS NULL OR hp.id_owner_user = :ownerId)
      AND md.document_date BETWEEN :startDate AND :endDate
      AND strpos(lower(md.document_type), lower(:documentType)) > 0
    GROUP BY 1, 2
    ORDER BY 1, 2
    """, nativeQuery = true)
    List<Object[]> contarPorMes(@Param("profileId") Long profileId, @Param("ownerId") Long ownerId,
                                @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate,
                                @Param("documentType") String documentType);
}
