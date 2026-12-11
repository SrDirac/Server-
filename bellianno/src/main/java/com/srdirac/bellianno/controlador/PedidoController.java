package com.srdirac.bellianno.controlador;

import com.srdirac.bellianno.dto.PedidoListadoDto;
import com.srdirac.bellianno.modelo.EstadoPedido;
import com.srdirac.bellianno.servicio.PedidoService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

//    [CHECKLIST DE DEPURACIÓN — Controlador: listarPedidos]
//    Los pedidos salen ordenados por fecha, del más nuevo al más antiguo (@PageableDefault)
//    He probado a filtrar por estado PAGADO y email "PABLO" en mayúsculas y sale solo su pedido, el email
//    se busca sin importar mayúsculas y con parte del texto
//    Los enlaces de la paginación mantienen estado y email
    @GetMapping("/pedidos")
    public String listarPedidos(
            @RequestParam(required = false) EstadoPedido estado,
            @RequestParam(required = false) String email,
            @PageableDefault(size = 10, sort = "fecha", direction = Sort.Direction.DESC)
            Pageable pageable, Model model
    ) {
        Page<PedidoListadoDto> page = pedidoService.buscar(estado, email, pageable);
        model.addAttribute("pedidos", page);
        model.addAttribute("estados", EstadoPedido.values());
        model.addAttribute("estado", estado);
        model.addAttribute("email", email);

        return "pedidos/listar";
    }

//    [CHECKLIST DE DEPURACIÓN — Controlador: verPedido]
//    En /pedidos/3 salen los datos del cliente y sus 3 productos (relación N:M), y /pedidos/9999 da 404
    @GetMapping("/pedidos/{id}")
    public String verPedido(@PathVariable Long id, Model model) {
        model.addAttribute("pedido", pedidoService.obtenerDetalle(id));
        model.addAttribute("estados", EstadoPedido.values());
        return "pedidos/detalle";
    }

//    [CHECKLIST DE DEPURACIÓN — Controlador: modificarEstado]
//    He cambiado el pedido 4 de PENDIENTE a ENVIADO, responde 302 y vuelve al detalle del pedido,
//    y en la base de datos queda ENVIADO (después lo dejé otra vez en PENDIENTE)
    @PostMapping("/pedidos/{id}/estado")
    public String modificarEstado(@PathVariable Long id, @RequestParam(name = "estado") EstadoPedido estadoPedido) {

        pedidoService.cambiarEstado(id, estadoPedido);
        return "redirect:/pedidos/" + id;
    }
}
