package pe.edu.upc.latia_lati.controllers;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import pe.edu.upc.latia_lati.dtos.OcrResponseDTO;
import pe.edu.upc.latia_lati.exceptions.BusinessRuleException;
import pe.edu.upc.latia_lati.serviceinterfaces.IOcrService;

@RestController
@RequestMapping("/api/ocr")
public class OcrController {
    private final IOcrService oS;

    public OcrController(IOcrService oS) {
        this.oS = oS;
    }

    // API externa: leer el texto de un documento (imagen o PDF de hasta 1 MB; el front comprime las fotos grandes)
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PACIENTE', 'USER')")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<OcrResponseDTO> leer(@RequestParam("file") MultipartFile file) {

        if (file.isEmpty()) {
            throw new BusinessRuleException("Selecciona un archivo para leer");
        }
        String tipo = file.getContentType();
        if (tipo == null || !(tipo.startsWith("image/") || tipo.equals("application/pdf"))) {
            throw new BusinessRuleException("Solo se aceptan imágenes o PDF");
        }

        // La API gratuita de OCR.space acepta archivos de hasta 1 MB (el front comprime las fotos antes de enviarlas)
        if (file.getSize() > 1024 * 1024) {
            throw new BusinessRuleException("El archivo pesa más de 1 MB. Usa una foto o un PDF más liviano");
        }

        String texto = oS.leerTexto(file);
        return ResponseEntity.ok(new OcrResponseDTO(file.getOriginalFilename(), texto));
    }
}
