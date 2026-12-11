package com.srdirac.bellianno.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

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

    @Column(name = "talla", length = 10)
    private String talla;

    @Column(name = "color", length = 30, nullable = false)
    private String color;

    @Column(name="precio",precision=10, scale = 2, nullable = false)
    private BigDecimal precio;

    @Column(name="stock", nullable = false)
    private Integer stock;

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
