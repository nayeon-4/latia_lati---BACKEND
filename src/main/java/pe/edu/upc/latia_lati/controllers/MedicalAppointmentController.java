package pe.edu.upc.latia_lati.controllers;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.latia_lati.dtos.MedicalAppointmentDTO;
import pe.edu.upc.latia_lati.serviceimplements.MedicalAppointmentService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class MedicalAppointmentController {
    private final MedicalAppointmentService appointmentService;

    public MedicalAppointmentController(MedicalAppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping("/profile/{profileId}")
    public ResponseEntity<List<MedicalAppointmentDTO>> listByProfile(@PathVariable Long profileId) {
        return ResponseEntity.ok(appointmentService.listByProfile(profileId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicalAppointmentDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.getById(id));
    }

    @PostMapping
    public ResponseEntity<MedicalAppointmentDTO> create(
            @Valid @RequestBody MedicalAppointmentDTO request) {
        MedicalAppointmentDTO created = appointmentService.create(request);
        return ResponseEntity.created(URI.create("/api/appointments/" + created.getId())).body(created);
    }
}
