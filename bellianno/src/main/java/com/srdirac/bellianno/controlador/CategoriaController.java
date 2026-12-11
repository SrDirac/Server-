package com.srdirac.bellianno.controlador;

import com.srdirac.bellianno.dto.CategoriaForm;
import com.srdirac.bellianno.servicio.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping("/categorias")
    public String listarCategorias(Model model) {
        model.addAttribute("categoriaForm", new CategoriaForm());
        model.addAttribute("categorias", categoriaService.listarConNumeroProductos());
        return "categorias/listar";
    }

//    [CHECKLIST DE DEPURACIÓN — Controlador: guardarCategoria]
//    He probado a crear una categoría con el nombre vacío, responde 200 y vuelve a la página con
//    "El nombre es obligatorio" sin perder la descripción escrita, y la tabla de categorías se vuelve a cargar
//    Si pongo "sudaderas" en minúsculas sale "Ya existe una categoría con ese nombre", la comprobación del
//    duplicado la hace el servicio con existsByNombreIgnoreCase y el controlador solo añade el error
//    Con un nombre correcto responde 302 y redirige a /categorias (POST/Redirect/GET)
    @PostMapping("/categorias")
    public String guardarCategoria(
            @Valid @ModelAttribute CategoriaForm categoriaForm,
            BindingResult errores,
            Model model
    ) {
        if (categoriaService.existeCategoria(categoriaForm.getNombre())) {
            errores.rejectValue("nombre", "duplicado", "Ya existe una categoría con ese nombre");
        }

        if (errores.hasErrors()) {
            model.addAttribute("categorias", categoriaService.listarConNumeroProductos());
            return "categorias/listar";
        }

        categoriaService.crear(categoriaForm);
        return "redirect:/categorias";
    }

//    [CHECKLIST DE DEPURACIÓN — Controlador: borrarCategoria]
//    He borrado una categoría vacía, responde 302 y desaparece de la base de datos
//    Al borrar Camisetas y polos, que tiene productos, salta DataIntegrityViolationException y sale la
//    página 409, la categoría sigue en la base de datos
    @PostMapping("/categorias/{id}/borrar")
    public String borrarCategoria(@PathVariable Long id){
        categoriaService.borrar(id);
        return "redirect:/categorias";
    }
}

