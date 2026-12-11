package com.srdirac.bellianno.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

//    Categoria es la entidad padre de Producto, cada categoría agrupa los productos de un tipo de prenda
//    (camisetas, sudaderas, chaquetas...). Se guarda en la tabla categoria y el nombre no se puede repetir
@Entity
@Getter
@Setter
@Table(name="categoria")
@NoArgsConstructor
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="nombre", length = 50, nullable = false, unique = true)
    private String nombre;

    @Column(name = "descripcion", length = 255)
    private String descripcion;

    // Lado inverso de la relación 1:N, la clave foránea categoria_id está en producto. No le pongo
    // CascadeType.REMOVE para que la base de datos no deje borrar una categoría que tenga productos (409)
    @OneToMany(mappedBy = "categoria")
    private List <Producto> productos;

}
