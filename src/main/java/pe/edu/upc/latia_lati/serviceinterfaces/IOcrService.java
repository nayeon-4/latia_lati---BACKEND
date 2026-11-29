package pe.edu.upc.latia_lati.serviceinterfaces;

import org.springframework.web.multipart.MultipartFile;

public interface IOcrService {
    // Envía la imagen a la API externa de OCR y devuelve el texto que reconoció
    public String leerTexto(MultipartFile archivo);
}
