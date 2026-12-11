package com.srdirac.bellianno.servicio;

import com.srdirac.bellianno.dto.ProductoForm;
import com.srdirac.bellianno.dto.ProductoListadoDto;
import com.srdirac.bellianno.excepcion.RecursoNoEncontradoException;
import com.srdirac.bellianno.modelo.Categoria;
import com.srdirac.bellianno.modelo.EstadoProducto;
import com.srdirac.bellianno.modelo.Producto;
import com.srdirac.bellianno.repositorio.CategoriaRepository;
import com.srdirac.bellianno.repositorio.ProductoRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
public class ProductoService {
    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;

    }


//    [CHECKLIST DE DEPURACIÓN — Servicio: buscar]
//    Si el texto llega vacío o solo con espacios lo paso a null y la consulta devuelve todos los productos,
//    lo he probado con los dos casos
    @Transactional(readOnly = true)
    public Page<ProductoListadoDto> buscar(String texto, Long categoriaId, Pageable pageable) {
        String filtroTexto = (texto == null || texto.isBlank()) ? null : texto.trim();
        return productoRepository.buscarConFiltros(filtroTexto, categoriaId, pageable);

    }

//    [CHECKLIST DE DEPURACIÓN — Servicio: obtenerParaEditar]
//    La categoría es LAZY, por eso leo producto.getCategoria().getId() dentro de la transacción y lo
//    paso al DTO, así con open-in-view=false la vista no toca la entidad y no salta LazyInitializationException
//    Con un id que no existe (9999) lanza RecursoNoEncontradoException y sale la página 404
    @Transactional(readOnly = true)
    public ProductoForm obtenerParaEditar(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto con el id " + id));
        ProductoForm productoForm = new ProductoForm();

        productoForm.setCategoriaId(producto.getCategoria().getId());
        productoForm.setColor(producto.getColor());
        productoForm.setEstado(producto.getEstado());
        productoForm.setNombre(producto.getNombre());
        productoForm.setStock(producto.getStock());
        productoForm.setPrecio(producto.getPrecio());
        productoForm.setTalla(producto.getTalla());
        productoForm.setImagenUrl(producto.getImagenUrl());

        return productoForm;
    }

    @Transactional
    public void crear(ProductoForm productoForm) {
        Producto producto = new Producto();
        copiar(producto, productoForm);
        productoRepository.save(producto);

    }

//    [CHECKLIST DE DEPURACIÓN — Servicio: copiar]
//    Al principio la imagen se copiaba de la propia entidad (producto.getImagenUrl()) y al editar nunca
//    cambiaba, lo corregí para que la coja del formulario (productoForm.getImagenUrl())
    private void copiar(Producto producto, ProductoForm productoForm) {
        Categoria categoria = categoriaRepository.findById(productoForm.getCategoriaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la categoría con id " + productoForm.getCategoriaId()));
        producto.setCategoria(categoria);
        producto.setColor(productoForm.getColor());
        producto.setEstado(productoForm.getEstado());
        producto.setNombre(productoForm.getNombre());
        producto.setPrecio(productoForm.getPrecio());
        producto.setStock(productoForm.getStock());
        producto.setTalla(productoForm.getTalla());
        producto.setImagenUrl(productoForm.getImagenUrl());
    }

    @Transactional
    public void actualizar(Long id, ProductoForm productoForm) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto con el id " + id));
        copiar(producto, productoForm);
    }

//    [CHECKLIST DE DEPURACIÓN — Servicio: actualizar y cambiarEstado]
//    No hace falta llamar a save(), la entidad está gestionada dentro del @Transactional y al terminar el
//    método Hibernate hace el UPDATE solo (dirty checking), en la consola sale "update producto set ... estado=?"
//    En la base de datos el cambio de estado y la edición se guardan y siguen después de reiniciar
    @Transactional
    public void cambiarEstado(Long id , EstadoProducto nuevoEstado){
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto con el id " + id));

        producto.setEstado(nuevoEstado);
    }

    @Transactional
    public void borrar(Long id){
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto con el id " + id));
        productoRepository.delete(producto);
    }
}
