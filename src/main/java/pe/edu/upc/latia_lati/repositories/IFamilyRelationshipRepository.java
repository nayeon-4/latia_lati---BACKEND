package pe.edu.upc.latia_lati.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.upc.latia_lati.entities.FamilyRelationship;
import pe.edu.upc.latia_lati.entities.HealthProfile;

import java.util.List;

@Repository
public interface IFamilyRelationshipRepository extends JpaRepository<FamilyRelationship, Long> {
    List<FamilyRelationship> findByOriginProfile_IdHealthProfileOrRelativeProfile_IdHealthProfile(
            Long originProfileId,
            Long relativeProfileId);
    // Relaciones donde alguno de los dos perfiles es de un usuario
    List<FamilyRelationship> findByOriginProfile_OwnerUser_IdUserOrRelativeProfile_OwnerUser_IdUser(
            Long idOwnerOrigin,
            Long idOwnerRelative);

    // HU46/HU49: verificar si ya existe la misma relación
    boolean existsByOriginProfile_IdHealthProfileAndRelativeProfile_IdHealthProfile(
            Long originProfileId,
            Long relativeProfileId);

    // Reporte: cantidad de relaciones familiares por tipo de parentesco
    @Query(value = "SELECT fr.relationship_type, COUNT(fr.id) " +
            "FROM family_relationships fr " +
            "INNER JOIN health_profiles ho " +
            "ON ho.id_health_profile = fr.id_origin_profile " +
            "INNER JOIN health_profiles hr " +
            "ON hr.id_health_profile = fr.id_relative_profile " +
            "WHERE (CAST(:ownerId AS bigint) IS NULL OR ho.id_owner_user = :ownerId OR hr.id_owner_user = :ownerId) " +
            "GROUP BY fr.relationship_type " +
            "ORDER BY COUNT(fr.id) DESC",
            nativeQuery = true)
    List<Object[]> getTotalRelationshipsByType(@Param("ownerId") Long ownerId);

    // Reporte: cantidad de familiares registrados por cada perfil de salud activo
    @Query(value = "SELECT COALESCE(u.first_name || ' ' || u.last_name, 'Perfil ' || hp.id_health_profile), COUNT(fr.id) " +
            "FROM health_profiles hp " +
            "INNER JOIN family_relationships fr " +
            "ON fr.id_origin_profile = hp.id_health_profile " +
            "LEFT JOIN users u " +
            "ON u.id_user = hp.id_holder_user " +
            "WHERE hp.active = true " +
            "AND (CAST(:ownerId AS bigint) IS NULL OR hp.id_owner_user = :ownerId) " +
            "GROUP BY hp.id_health_profile, u.first_name, u.last_name " +
            "ORDER BY COUNT(fr.id) DESC",
            nativeQuery = true)
    List<Object[]> getTotalRelativesByProfile(@Param("ownerId") Long ownerId);
}
