package com.srdirac.bellianno.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

//    Producto es la entidad principal de la aplicación, representa una prenda de la tienda con su talla,
//    color, precio, stock y el estado en el que está. Cada producto pertenece a una categoría y puede
//    aparecer en varios pedidos
@Entity
@Getter
@Setter
@Table(name="producto")
@NoArgsConstructor
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="nombre", length = 100, nullable = false)
    private String nombre;

    // La talla es opcional, hay prendas como el cortavientos o el jogger que no la llevan
    @Column(name = "talla", length = 10)
    private String talla;

    @Column(name = "color", length = 30, nullable = false)
    private String color;

    @Column(name="precio",precision=10, scale = 2, nullable = false)
    private BigDecimal precio;

    @Column(name="stock", nullable = false)
    private Integer stock;

    // Lo guardo como texto (DISPONIBLE, AGOTADO...) y no como número, así si cambio el orden del enum
    // los datos que ya están guardados no cambian de significado
    @Enumerated(EnumType.STRING)
    @Column(name ="estado", length = 20, nullable = false)
    private EstadoProducto estado;

    @Column(name ="imagenUrl",length = 500)
    private String imagenUrl;

    // LAZY: la categoría solo se carga cuando se accede a ella con getCategoria().
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="categoria_id",nullable = false)
    private Categoria categoria;

    // Uso Set en vez de List: con List, Hibernate no identificaba cada fila y al modificar la colección
    // borraba todas y las volvía a insertar (lento), además de lanzar MultipleBagFetchException.
    @ManyToMany(mappedBy = "productos")
    private Set<Pedido> pedidos= new HashSet<>();
}
