package pe.edu.upc.latia_lati.serviceimplements;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;
import pe.edu.upc.latia_lati.exceptions.BusinessRuleException;
import pe.edu.upc.latia_lati.serviceinterfaces.IOcrService;

// API externa: OCR.space (reconoce el texto de una imagen o PDF)
@Service
public class OcrServiceImplement implements IOcrService {
    private final RestClient restClient;

    public OcrServiceImplement() {
        // Con tiempos máximos para que la app no se quede esperando si el servicio externo no responde
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(10_000);
        fabrica.setReadTimeout(30_000);
        // Buffering: manda el tamaño del archivo (Content-Length) en vez de enviarlo por partes
        this.restClient = RestClient.builder().requestFactory(new BufferingClientHttpRequestFactory(fabrica)).build();
    }

    // La clave va en la variable de entorno OCR_API_KEY. "helloworld" es la clave de prueba pública del servicio.
    @Value("${ocr.api.url:https://api.ocr.space/parse/image}")
    private String url;

    @Value("${ocr.api.key:${OCR_API_KEY:helloworld}}")
    private String key;

    @Override
    public String leerTexto(MultipartFile archivo) {
        MultiValueMap<String, Object> cuerpo = new LinkedMultiValueMap<>();
        cuerpo.add("language", "spa");
        cuerpo.add("isOverlayRequired", "false");
        try {
            byte[] bytes = archivo.getBytes();
            cuerpo.add("file", new ByteArrayResource(bytes) {
                @Override
                public String getFilename() {
                    return archivo.getOriginalFilename();
                }
            });
        } catch (IOException e) {
            throw new BusinessRuleException("No se pudo leer el archivo enviado");
        }

        Map<?, ?> respuesta;
        try {
            respuesta = restClient.post()
                    .uri(url)
                    .header("apikey", key)
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(cuerpo)
                    .retrieve()
                    .body(Map.class);
        } catch (RestClientException e) {
            throw new BusinessRuleException("No se pudo conectar con el servicio de OCR, intenta de nuevo");
        }

        if (respuesta == null) {
            throw new BusinessRuleException("El servicio de OCR no respondió");
        }
        if (Boolean.TRUE.equals(respuesta.get("IsErroredOnProcessing"))) {
            throw new BusinessRuleException("El servicio de OCR no pudo leer el archivo: " + respuesta.get("ErrorMessage"));
        }

        StringBuilder texto = new StringBuilder();
        if (respuesta.get("ParsedResults") instanceof List<?> resultados) {
            for (Object resultado : resultados) {
                if (resultado instanceof Map<?, ?> r && r.get("ParsedText") != null) {
                    texto.append(r.get("ParsedText"));
                }
            }
        }
        return texto.toString().trim();
    }
}
