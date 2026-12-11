package com.srdirac.bellianno.servicio;

import com.srdirac.bellianno.dto.PedidoDetalleDto;
import com.srdirac.bellianno.dto.PedidoListadoDto;
import com.srdirac.bellianno.dto.ProductoListadoDto;
import com.srdirac.bellianno.excepcion.RecursoNoEncontradoException;
import com.srdirac.bellianno.modelo.EstadoPedido;
import com.srdirac.bellianno.modelo.Pedido;
import com.srdirac.bellianno.modelo.Producto;
import com.srdirac.bellianno.repositorio.PedidoRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.List;

@Service
public class PedidoService {
    private final PedidoRepository pedidoRepository;

    public PedidoService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional(readOnly = true)
    public Page<PedidoListadoDto> buscar(EstadoPedido estadoPedido, String email, Pageable pageable){
        String filtroEmail = (email == null || email.isBlank()) ? null : email.trim();
        return pedidoRepository.buscarConFiltros(estadoPedido, filtroEmail, pageable);
    }

//    [CHECKLIST DE DEPURACIÓN — Servicio: obtenerDetalle]
//    El pedido se carga con buscarDetalle, que usa JOIN FETCH, y en consola sale una sola consulta que trae
//    el pedido, el cliente, los productos y sus categorías
//    Los productos los paso a ProductoListadoDto dentro de la transacción, así con open-in-view=false la vista
//    no toca relaciones LAZY y no salta LazyInitializationException
    @Transactional(readOnly = true)
    public PedidoDetalleDto obtenerDetalle(Long id) {
        Pedido pedido= pedidoRepository.buscarDetalle(id).
                orElseThrow(() -> new RecursoNoEncontradoException("No existe el pedido con el id " + id));

        List<ProductoListadoDto> productos = createProductos(pedido);

        return new PedidoDetalleDto(
                pedido.getId(),
                pedido.getFecha(),
                pedido.getEstado(),
                pedido.getTotal(),
                pedido.getCliente().getNombre(),
                pedido.getCliente().getEmail(),
                productos
        );
    }

    private static @NonNull List<ProductoListadoDto> createProductos(Pedido pedido) {
        List<ProductoListadoDto> productos = new ArrayList<>();
        for (Producto producto : pedido.getProductos()) {
            productos.add(new ProductoListadoDto(
                    producto.getId(),
                    producto.getNombre(),
                    producto.getTalla(),
                    producto.getColor(),
                    producto.getPrecio(),
                    producto.getStock(),
                    producto.getEstado(),
                    producto.getCategoria().getNombre(),
                    producto.getImagenUrl()
            ));
        }
        return productos;
    }

//    [CHECKLIST DE DEPURACIÓN — Servicio: cambiarEstado]
//    No llamo a save(), al terminar el método Hibernate hace el UPDATE solo porque el pedido está gestionado
//    dentro del @Transactional, en consola sale "update pedido set ... estado=?"
    @Transactional
    public void cambiarEstado(Long id, EstadoPedido nuevoEstado){
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el pedido con el id " + id));

        pedido.setEstado(nuevoEstado);
    }
}
