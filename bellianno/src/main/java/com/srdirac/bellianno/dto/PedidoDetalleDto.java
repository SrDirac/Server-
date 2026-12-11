package com.srdirac.bellianno.dto;

import com.srdirac.bellianno.modelo.EstadoPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// DTO de salida para la página de detalle de un pedido: datos del pedido, de su cliente
// y la lista de productos (relación N:M). Reutiliza ProductoListadoDto para cada producto.
// Se rellena en el servicio dentro de la transacción, después de cargar el pedido con JOIN FETCH.
public record PedidoDetalleDto(
        Long id,
        LocalDateTime fecha,
        EstadoPedido estado,
        BigDecimal total,
        String clienteNombre,
        String clienteEmail,
        List<ProductoListadoDto> productos
){

}
