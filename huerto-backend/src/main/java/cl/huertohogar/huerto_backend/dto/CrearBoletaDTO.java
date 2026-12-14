
package cl.huertohogar.huerto_backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import java.util.List;

public record CrearBoletaDTO(
        @NotEmpty(message = "La compra debe tener al menos un producto")
        @Valid
        List<DetalleCompraDTO> detalles,

        @Pattern(
                regexp = "APROBADO|RECHAZADO",
                message = "El resultado del pago debe ser APROBADO o RECHAZADO"
        )
        String resultadoPago
) {
}
