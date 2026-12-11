package com.srdirac.bellianno.repositorio;

import com.srdirac.bellianno.dto.CategoriaListadoDto;
import com.srdirac.bellianno.modelo.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

//    Derived Queries, Spring Data crea la consulta a partir del nombre del método
//    findAllByOrderByNombreAsc la uso para cargar los select de categoría ordenados por nombre, en consola sale
//    "select ... from categoria order by nombre"
    List <Categoria> findAllByOrderByNombreAsc();

//    La uso para comprobar si ya existe una categoría con ese nombre sin importar mayúsculas
//    (probado creando "sudaderas" cuando ya existe "Sudaderas")

    boolean existsByNombreIgnoreCase(String nombre);

//    [CHECKLIST DE DEPURACIÓN — Repositorio: listarConNumeroProductos]
//    Antes recorría las categorías y por cada una llamaba a countByCategoriaId, en consola salía 1 SELECT de
//    categorías y 5 select count, uno por categoría (N+1)
//    Ahora es una sola consulta con LEFT JOIN a producto, COUNT y GROUP BY, y con LEFT JOIN Accesorios
//    sigue saliendo aunque no tenga productos, con 0
    @Query("""
            SELECT new com.srdirac.bellianno.dto.CategoriaListadoDto(c.id, c.nombre, c.descripcion, COUNT(p))
            FROM Categoria c
            LEFT JOIN c.productos p
            GROUP BY c.id, c.nombre, c.descripcion
            ORDER BY c.nombre
            """)
    List<CategoriaListadoDto> listarConNumeroProductos();
}
