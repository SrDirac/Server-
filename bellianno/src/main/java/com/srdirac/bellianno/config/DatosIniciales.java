package com.srdirac.bellianno.config;

import com.srdirac.bellianno.modelo.*;
import com.srdirac.bellianno.repositorio.CategoriaRepository;
import com.srdirac.bellianno.repositorio.ClienteRepository;
import com.srdirac.bellianno.repositorio.PedidoRepository;
import com.srdirac.bellianno.repositorio.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DatosIniciales implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;
    private final PedidoRepository pedidoRepository;

    public DatosIniciales(CategoriaRepository categoriaRepository, ProductoRepository productoRepository, ClienteRepository clienteRepository, PedidoRepository pedidoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
    }

//    [CHECKLIST DE DEPURACIÓN — Precarga inicial]
//    Arrancando contra una base de datos vacía se crean las 5 tablas y se cargan 5 categorías, 22 productos,
//    5 clientes, 6 pedidos y 11 filas en pedido_producto
//    Al reiniciar no sale ningún INSERT en consola porque count() ya no es 0, no se duplica nada
//    Una vez DevTools reinició la aplicación a mitad de la carga y solo se guardaron las categorías, por eso
//    run() lleva @Transactional, así se guarda todo o nada
    @Transactional
    @Override
    public void run(String... args) throws Exception {
        if(categoriaRepository.count()>0){
            return;
        }

        Categoria camisetas = crearCategoria("Camisetas y polos", "Camisetas básicas, oversize y polos");
        Categoria sudaderas = crearCategoria("Sudaderas", "Sudaderas con o sin capucha");
        Categoria chaquetas = crearCategoria("Chaquetas", "Chaquetas, cazadoras y cortavientos");
        Categoria pantalones = crearCategoria("Pantalones", "Vaqueros, cargos y joggers");
        // Accesorios se queda sin productos para poder probar un borrado correcto (frente al 409)
        crearCategoria("Accesorios", "Categoría vacía para probar el borrado");

        // 22 productos (con 8 por página salen 3 páginas). Estados, precios y tallas variados
        // para poder probar la ordenación, la acción rápida de estado y la talla opcional.
        // Solo se guardan en variable los que se usan después en los pedidos.
        Producto camisetaEstrella = crearProducto("Camiseta Estrella", "M", "Blanco", "24.90", 15, EstadoProducto.DISPONIBLE, "camiseta-estrella", camisetas);
        crearProducto("Camiseta Básica Negra", "L", "Negro", "19.90", 30, EstadoProducto.DISPONIBLE, "camiseta-basica-negra", camisetas);
        crearProducto("Camiseta Oversize Blanca", "XL", "Blanco", "22.90", 0, EstadoProducto.AGOTADO, "camiseta-oversize-blanca", camisetas);
        Producto camisetaLogo = crearProducto("Camiseta Logo Bellianno", "M", "Crudo", "27.90", 20, EstadoProducto.DISPONIBLE, "camiseta-logo-bellianno", camisetas);
        Producto poloRayas = crearProducto("Polo de Rayas", "L", "Marino y crudo", "39.90", 8, EstadoProducto.DISPONIBLE, "polo-rayas", camisetas);
        crearProducto("Polo Piqué Marino", "M", "Azul marino", "34.90", 0, EstadoProducto.AGOTADO, "polo-pique-marino", camisetas);
        crearProducto("Camiseta Manga Larga", "S", "Crudo", "26.90", 12, EstadoProducto.DESCATALOGADO, "camiseta-manga-larga", camisetas);

        Producto sudaderaB = crearProducto("Sudadera B", "L", "Negro", "49.90", 10, EstadoProducto.DISPONIBLE, "sudadera-b", sudaderas);
        Producto sudaderaGris = crearProducto("Sudadera Capucha Gris", "M", "Gris", "44.90", 14, EstadoProducto.DISPONIBLE, "sudadera-capucha-gris", sudaderas);
        crearProducto("Sudadera Cuello Redondo", "XL", "Azul marino", "39.90", 6, EstadoProducto.DISPONIBLE, "sudadera-cuello-redondo", sudaderas);
        crearProducto("Sudadera Cremallera", "L", "Gris oscuro", "54.90", 0, EstadoProducto.AGOTADO, "sudadera-cremallera", sudaderas);
        crearProducto("Sudadera Oversize Crudo", "M", "Crudo", "46.90", 9, EstadoProducto.DISPONIBLE, "sudadera-oversize-crudo", sudaderas);

        Producto chaquetaWorker = crearProducto("Chaqueta Worker", "L", "Verde oliva", "79.90", 5, EstadoProducto.DISPONIBLE, "chaqueta-worker", chaquetas);
        crearProducto("Cazadora Vaquera", "M", "Azul lavado", "69.90", 7, EstadoProducto.DISPONIBLE, "cazadora-vaquera", chaquetas);
        Producto bomber = crearProducto("Bomber Negra", "XL", "Negro", "89.90", 4, EstadoProducto.DISPONIBLE, "bomber-negra", chaquetas);
        crearProducto("Chaqueta Borreguito", "M", "Crudo", "74.90", 0, EstadoProducto.AGOTADO, "chaqueta-borreguito", chaquetas);
        crearProducto("Cortavientos", null, "Negro", "59.90", 11, EstadoProducto.DESCATALOGADO, "cortavientos", chaquetas);

        Producto vaqueroAncho = crearProducto("Vaquero Ancho", "42", "Azul lavado", "59.90", 18, EstadoProducto.DISPONIBLE, "vaquero-ancho", pantalones);
        crearProducto("Vaquero Recto", "40", "Azul oscuro", "54.90", 16, EstadoProducto.DISPONIBLE, "vaquero-recto", pantalones);
        Producto cargo = crearProducto("Cargo Beige", "44", "Beige", "49.90", 10, EstadoProducto.DISPONIBLE, "cargo-beige", pantalones);
        Producto jogger = crearProducto("Jogger Negro", null, "Negro", "36.90", 22, EstadoProducto.DISPONIBLE, "jogger-negro", pantalones);
        crearProducto("Chino Marino", "38", "Azul marino", "44.90", 13, EstadoProducto.DISPONIBLE, "chino-marino", pantalones);

        // Clientes: uno sin teléfono (es opcional) y uno sin pedidos (para que en /clientes salga uno con 0 pedidos)
        Cliente lucia = crearCliente("Lucía Martín", "lucia.martin@email.com", "612345678");
        Cliente pablo = crearCliente("Pablo Ruiz", "pablo.ruiz@email.com", "623456789");
        Cliente sara = crearCliente("Sara Gómez", "sara.gomez@email.com", null);
        Cliente diego = crearCliente("Diego Navarro", "diego.navarro@email.com", "634567890");
        crearCliente("Marta López", "marta.lopez@email.com", "645678901");

        // Pedidos (relación N:M con Producto): cada uno con 1-3 productos y estados distintos
        crearPedido(lucia, EstadoPedido.ENTREGADO, 20, camisetaEstrella, vaqueroAncho);
        crearPedido(lucia, EstadoPedido.ENVIADO, 4, sudaderaB);
        crearPedido(pablo, EstadoPedido.PAGADO, 2, bomber, jogger, camisetaLogo);
        crearPedido(sara, EstadoPedido.PENDIENTE, 0, poloRayas, cargo);
        crearPedido(diego, EstadoPedido.ENTREGADO, 35, chaquetaWorker, sudaderaGris);
        crearPedido(diego, EstadoPedido.PAGADO, 1, camisetaEstrella);
    }

    private Categoria crearCategoria(String nombre, String descripcion){
        Categoria categoria= new Categoria();
        categoria.setNombre(nombre);
        categoria.setDescripcion(descripcion);

        return categoriaRepository.save(categoria);
    }

    private Producto crearProducto(
            String nombre,String talla, String color, String precio,
            int stock, EstadoProducto estado, String imagen, Categoria categoria
    ){
        Producto producto= new Producto();
        producto.setNombre(nombre);
        producto.setTalla(talla);
        producto.setColor(color);
        producto.setPrecio(new BigDecimal(precio));
        producto.setStock(stock);
        producto.setEstado(estado);
        producto.setImagenUrl("/img/productos/" + imagen + ".webp");
        producto.setCategoria(categoria);

        return productoRepository.save(producto);
    }

    private Cliente crearCliente(String nombre, String email, String telefono){
        Cliente cliente= new Cliente();
        cliente.setNombre(nombre);
        cliente.setEmail(email);
        cliente.setTelefono(telefono);

        return clienteRepository.save(cliente);
    }

    private Pedido crearPedido(Cliente cliente, EstadoPedido estadoPedido, int diasAtras, Producto... productos){
        Pedido pedido= new Pedido();
        pedido.setCliente(cliente);
        pedido.setEstado(estadoPedido);
        pedido.setFecha(LocalDateTime.now().minusDays(diasAtras));

        BigDecimal total= BigDecimal.ZERO;

        for (Producto producto : productos) {
            pedido.getProductos().add(producto);
            total=total.add(producto.getPrecio());
        }
        pedido.setTotal(total);
        return pedidoRepository.save(pedido);
    }
}
