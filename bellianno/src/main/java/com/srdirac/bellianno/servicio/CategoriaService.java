package com.srdirac.bellianno.servicio;

import com.srdirac.bellianno.dto.CategoriaForm;
import com.srdirac.bellianno.dto.CategoriaListadoDto;
import com.srdirac.bellianno.excepcion.RecursoNoEncontradoException;
import com.srdirac.bellianno.modelo.Categoria;
import com.srdirac.bellianno.repositorio.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listarParaSelect() {
        return categoriaRepository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<CategoriaListadoDto> listarConNumeroProductos() {
        return categoriaRepository.listarConNumeroProductos();
    }

    @Transactional(readOnly = true)
    public boolean existeCategoria(String nombre) {
        return categoriaRepository.existsByNombreIgnoreCase(nombre);
    }

    @Transactional
    public void crear(CategoriaForm categoriaForm) {
        Categoria categoria = new Categoria();
        categoria.setNombre(categoriaForm.getNombre());
        categoria.setDescripcion(categoriaForm.getDescripcion());
        categoriaRepository.save(categoria);
    }


//    [CHECKLIST DE DEPURACIÓN — Servicio: borrar]
//    En la relación 1:N de Categoria no puse CascadeType.REMOVE, así que si la categoría tiene productos
//    la clave foránea de la base de datos no deja borrarla y salta DataIntegrityViolationException (409)
//    Al principio, al pasar ddl-auto a create para añadir la columna imagen_url, se perdieron las claves
//    foráneas y una categoría con productos se borraba sin dar error, tuve que volver a crear
//    fk_producto_categoria a mano y desde entonces da el 409
    @Transactional
    public void borrar(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la categoria con el id " + id));
        categoriaRepository.delete(categoria);
    }
}

