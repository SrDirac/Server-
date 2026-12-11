package com.srdirac.bellianno.dto;

import java.math.BigDecimal;

public record ClienteListadoDto(
        Long id,
        String nombre,
        String email,
        String telefono,
        Long numeroPedidos,
        BigDecimal totalGastado
){

}
