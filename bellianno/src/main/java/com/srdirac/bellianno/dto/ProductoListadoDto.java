package com.srdirac.bellianno.dto;

import com.srdirac.bellianno.modelo.EstadoProducto;

import java.math.BigDecimal;

public record ProductoListadoDto(
        Long id,
        String nombre,
        String talla,
        String color,
        BigDecimal precio,
        Integer stock,
        EstadoProducto estado,
        String categoriaNombre,
        String imagenUrl
){

}
