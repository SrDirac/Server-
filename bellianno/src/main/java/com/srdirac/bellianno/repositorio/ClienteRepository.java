package com.srdirac.bellianno.repositorio;

import com.srdirac.bellianno.dto.ClienteListadoDto;
import com.srdirac.bellianno.modelo.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    boolean existsByEmail(String email);

//    [CHECKLIST DE DEPURACIÓN — Repositorio: listarConPedidos]
//    En consola sale una sola consulta con LEFT JOIN a pedido, COUNT y SUM, así cada cliente trae cuántos
//    pedidos tiene y cuánto ha gastado sin hacer una consulta por cliente
//    Con LEFT JOIN también sale Marta, que no tiene pedidos, con 0 pedidos
    @Query("""
            SELECT new com.srdirac.bellianno.dto.ClienteListadoDto(c.id, c.nombre, c.email, c.telefono, COUNT(p), SUM(p.total))
            FROM Cliente c
            LEFT JOIN c.pedidos p
            GROUP BY c.id, c.nombre, c.email, c.telefono
            ORDER BY c.nombre
            """)
    List<ClienteListadoDto> listarConPedidos();
}
