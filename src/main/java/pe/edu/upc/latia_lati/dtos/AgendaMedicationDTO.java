package pe.edu.upc.latia_lati.dtos;

import java.time.LocalDateTime;
import java.time.LocalDate;

public record AgendaMedicationDTO(
        Long id,
        String medicationName,
        String dose,
        String administrationRoute,
        LocalDateTime reminderTime,
        Integer intervalHours,
        LocalDate startDate,
        LocalDate endDate
) {
}
