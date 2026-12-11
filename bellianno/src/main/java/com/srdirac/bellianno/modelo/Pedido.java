package com.srdirac.bellianno.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

//    Pedido representa una compra de un cliente, guardo la fecha, el estado en el que está y el total.
//    Un pedido es de un solo cliente y puede llevar varios productos
@Entity
@Getter
@Setter
@Table(name="pedido")
@NoArgsConstructor
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="fecha", nullable = false)
    private LocalDateTime fecha;

    @Enumerated(EnumType.STRING)
    @Column(name="estado", length = 20, nullable = false)
    private EstadoPedido estado;

    @Column(name="total", precision=10, scale = 2,nullable = false)
    private BigDecimal total;

    // LAZY: el cliente solo se carga cuando se usa (getCliente()), evitando consultas innecesarias.
    // Sigue estando disponible cuando se pide. Mismo criterio que categoria en Producto.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="cliente_id",nullable = false)
    private Cliente cliente;

    // Relación N:M con Producto, Pedido es el lado propietario y la tabla intermedia pedido_producto
    // guarda los pares pedido_id y producto_id. Uso Set por lo mismo que en Producto
    @ManyToMany
    @JoinTable(
            name = "pedido_producto",
            joinColumns = @JoinColumn(name = "pedido_id"),
            inverseJoinColumns = @JoinColumn(name = "producto_id")
    )
    private Set<Producto> productos= new HashSet<>();
}
