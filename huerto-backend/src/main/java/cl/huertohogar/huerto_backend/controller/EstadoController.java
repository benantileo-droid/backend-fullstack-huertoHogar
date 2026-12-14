
package cl.huertohogar.huerto_backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Estado", description = "Verifica que la API funciona")
public class EstadoController {
    @Operation(summary = "Consultar el estado de la API")
    @GetMapping("/estado")
    public Map<String, String> estado() {
        return Map.of(
                "aplicacion", "Huerto Hogar",
                "estado", "funcionando"
        );
    }
}
