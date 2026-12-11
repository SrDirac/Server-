package com.srdirac.bellianno.dto;

import com.srdirac.bellianno.modelo.EstadoPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// DTO de salida para la tabla de pedidos. Lo construye directamente la @Query del repositorio,
// así la vista no toca entidades ni relaciones LAZY (compatible con open-in-view=false).
// numeroProductos es Long porque COUNT() en JPQL siempre devuelve Long.
public record PedidoListadoDto(
        Long id,
        LocalDateTime fecha,
        EstadoPedido estado,
        BigDecimal total,
        String clienteNombre,
        String clienteEmail,
        Long numeroProductos
){

}
