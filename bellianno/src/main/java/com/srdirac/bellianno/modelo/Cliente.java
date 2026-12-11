package com.srdirac.bellianno.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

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

    @OneToMany(mappedBy = "cliente")
    private List<Pedido> pedidos;
}
