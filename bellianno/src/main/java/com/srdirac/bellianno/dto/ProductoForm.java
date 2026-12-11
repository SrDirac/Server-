package com.srdirac.bellianno.dto;

import com.srdirac.bellianno.modelo.EstadoProducto;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class ProductoForm {
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    private String nombre;

    @Size(max = 10, message = "La talla no puede superar los 10 caracteres")
    private String talla;

    @NotBlank(message = "El color es obligatorio")
    @Size(max = 30, message = "El color no puede superar los 30 caracteres")
    private String color;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor que 0")
    @Digits(integer = 8, fraction = 2, message = "El precio admite como máximo 8 cifras enteras y 2 decimales")
    private BigDecimal precio;

    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    private Integer stock;

    @NotNull(message = "El estado es obligatorio")
    private EstadoProducto estado;

    @NotNull(message = "La categoría es obligatoria")
    private Long  categoriaId;

    @Size(max = 500)
    private String imagenUrl;

}
