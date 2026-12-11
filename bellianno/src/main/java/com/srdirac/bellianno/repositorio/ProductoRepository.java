package com.srdirac.bellianno.repositorio;

import com.srdirac.bellianno.dto.ProductoListadoDto;
import com.srdirac.bellianno.modelo.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface ProductoRepository extends JpaRepository<Producto, Long> {

//    [CHECKLIST DE DEPURACIÓN — Repositorio: buscarConFiltros]
//    La consulta pasa por Spring Data JPA, luego Hibernate y por último el driver JDBC de MariaDB
//    Con show-sql=true, al listar una página salen solo 2 consultas, un SELECT con JOIN a categoría que se
//    proyecta al DTO y un SELECT COUNT, así que no hay N+1 (aparte sale otro SELECT de categorías para el select)
//    Tenía c.nombre y p.imagenUrl cambiados de orden en el SELECT new, compilaba porque los dos son String
//    pero la tarjeta mostraba la URL como categoría, el orden tiene que ser el mismo que en el record
//    buscarConFiltros es una @Query JPQL con su countQuery
    @Query(value = """
        SELECT new com.srdirac.bellianno.dto.ProductoListadoDto(p.id, p.nombre, p.talla, p.color, p.precio, p.stock, p.estado, c.nombre, p.imagenUrl)
        FROM Producto p
        JOIN p.categoria c
        WHERE (:texto IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :texto, '%')))
        AND (:categoriaId IS NULL OR c.id = :categoriaId)
        """,
            countQuery = """
        SELECT COUNT(p)
        FROM Producto p
        JOIN p.categoria c
        WHERE (:texto IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :texto, '%')))
        AND (:categoriaId IS NULL OR c.id = :categoriaId)
        """)
    Page<ProductoListadoDto> buscarConFiltros(@Param("texto") String texto,
                                              @Param("categoriaId") Long categoriaId,
                                              Pageable pageable);
}
