package com.srdirac.bellianno.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

//    Cliente representa a una persona que compra en la tienda, guardo su nombre, su email, que no se puede
//    repetir, y su teléfono, que es opcional. Un cliente puede tener varios pedidos
@Entity
@Getter
@Setter
@Table(name="cliente")
@NoArgsConstructor
public class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="nombre", length = 100, nullable = false)
    private String nombre;

    @Column(name="email", length = 100, nullable = false , unique = true)
    private String email;

    @Column(name="telefono", length = 20)
    private String telefono;

    // Lado inverso de la relación 1:N con Pedido, la clave foránea cliente_id está en la tabla pedido
    @OneToMany(mappedBy = "cliente")
    private List<Pedido> pedidos;
}
