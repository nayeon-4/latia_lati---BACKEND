package pe.edu.upc.latia_lati.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.latia_lati.dtos.AgendaMedicationDTO;
import pe.edu.upc.latia_lati.serviceimplements.AgendaMedicationService;

import java.util.List;

@RestController
@RequestMapping("/api/agenda")
public class AgendaController {
    private final AgendaMedicationService agendaMedicationService;

    public AgendaController(AgendaMedicationService agendaMedicationService) {
        this.agendaMedicationService = agendaMedicationService;
    }

    @GetMapping("/profile/{profileId}/medications")
    public ResponseEntity<List<AgendaMedicationDTO>> listMedicationReminders(
            @PathVariable Long profileId) {
        return ResponseEntity.ok(agendaMedicationService.listForProfile(profileId));
    }
}
