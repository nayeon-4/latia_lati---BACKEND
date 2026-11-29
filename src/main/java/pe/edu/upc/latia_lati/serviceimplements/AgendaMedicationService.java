package pe.edu.upc.latia_lati.serviceimplements;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upc.latia_lati.dtos.AgendaMedicationDTO;
import pe.edu.upc.latia_lati.entities.MedicationSchedule;
import pe.edu.upc.latia_lati.repositories.IMedicationScheduleRepository;

import java.util.List;

@Service
public class AgendaMedicationService {
    private final IMedicationScheduleRepository scheduleRepository;
    private final ProfileAccessService profileAccessService;

    public AgendaMedicationService(
            IMedicationScheduleRepository scheduleRepository,
            ProfileAccessService profileAccessService) {
        this.scheduleRepository = scheduleRepository;
        this.profileAccessService = profileAccessService;
    }

    @Transactional(readOnly = true)
    public List<AgendaMedicationDTO> listForProfile(Long profileId) {
        profileAccessService.requireOwnedActiveProfile(profileId);
        return scheduleRepository.findByTreatment_ClinicalRecord_HealthProfile_IdHealthProfile(profileId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    private AgendaMedicationDTO toDto(MedicationSchedule schedule) {
        var treatment = schedule.getTreatment();
        var medication = treatment.getMedication();
        return new AgendaMedicationDTO(
                schedule.getId(),
                medication.getNameMedications(),
                treatment.getDose(),
                treatment.getAdministrationRoute(),
                schedule.getReminderTime(),
                schedule.getIntervalHours(),
                treatment.getStartDate(),
                treatment.getEndDate());
    }
}
