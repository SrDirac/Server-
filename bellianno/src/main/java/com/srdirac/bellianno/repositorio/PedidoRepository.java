package com.srdirac.bellianno.repositorio;

import com.srdirac.bellianno.dto.PedidoListadoDto;
import com.srdirac.bellianno.modelo.EstadoPedido;
import com.srdirac.bellianno.modelo.Pedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    // Listado paginado con proyección a DTO: una sola consulta trae cada pedido con el nombre
    // de su cliente y cuántos productos tiene (COUNT sobre la relación N:M), sin N+1.
    // LEFT JOIN en productos para no perder un pedido que no tenga ninguno.
    // Al usar COUNT hay que agrupar por el resto de columnas del SELECT.
    // El countQuery cuenta pedidos (no filas de productos), por eso no lleva el join ni el GROUP BY.
//    [CHECKLIST DE DEPURACIÓN — Repositorio: buscarConFiltros de pedidos]
//    Con show-sql=true al listar los pedidos sale un solo SELECT con el JOIN al cliente y el COUNT de productos,
//    como solo hay una página Spring no lanza el countQuery, no hay N+1
    @Query(value = """
            SELECT new com.srdirac.bellianno.dto.PedidoListadoDto(p.id, p.fecha, p.estado, p.total, c.nombre, c.email, COUNT(pr))
            FROM Pedido p
            JOIN p.cliente c
            LEFT JOIN p.productos pr
            WHERE (:estado IS NULL OR p.estado = :estado)
            AND (:email IS NULL OR LOWER(c.email) LIKE LOWER(CONCAT('%', :email, '%')))
            GROUP BY p.id, p.fecha, p.estado, p.total, c.nombre, c.email
            """,
            countQuery = """
            SELECT COUNT(p)
            FROM Pedido p
            JOIN p.cliente c
            WHERE (:estado IS NULL OR p.estado = :estado)
            AND (:email IS NULL OR LOWER(c.email) LIKE LOWER(CONCAT('%', :email, '%')))
            """)
    Page<PedidoListadoDto> buscarConFiltros(@Param("estado") EstadoPedido estado,
                                            @Param("email") String email,
                                            Pageable pageable);

    // Detalle: JOIN FETCH carga el pedido junto con su cliente y sus productos en una sola consulta.
    // Sin el FETCH, las relaciones LAZY no estarían cargadas y, con open-in-view=false,
    // leerlas fuera de la transacción lanzaría LazyInitializationException.
    @Query("""
            SELECT p FROM Pedido p
            JOIN FETCH p.cliente
            LEFT JOIN FETCH p.productos pr
            LEFT JOIN FETCH pr.categoria
            WHERE p.id = :id
            """)
    Optional<Pedido> buscarDetalle(@Param("id") Long id);


}
