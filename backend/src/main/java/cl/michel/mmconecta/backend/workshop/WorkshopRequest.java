package cl.michel.mmconecta.backend.workshop;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record WorkshopRequest(
        @NotBlank(message = "El título es obligatorio") String title,
        @NotBlank(message = "La categoría es obligatoria") String category,
        @NotBlank(message = "La descripción es obligatoria") @Size(max = 800) String description
) {
}
