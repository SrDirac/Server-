package com.srdirac.bellianno.controlador;

import com.srdirac.bellianno.dto.ProductoForm;
import com.srdirac.bellianno.dto.ProductoListadoDto;
import com.srdirac.bellianno.modelo.EstadoProducto;
import com.srdirac.bellianno.servicio.CategoriaService;
import com.srdirac.bellianno.servicio.ProductoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;


@Controller
public class ProductoController {

    private final CategoriaService categoriaService;
    private final ProductoService productoService;

//    Inyección de dependencias por constructor, declaro los servicios como final y Spring me los pasa
//    al crear el controlador
    public ProductoController(CategoriaService categoriaService, ProductoService productoService) {
        this.categoriaService = categoriaService;
        this.productoService = productoService;
    }

//    Para que al abrir localhost:8080/ no salga error, redirijo a /productos
    @GetMapping("/")
    public String inicio() {
        return "redirect:/productos";
    }

//    Texto y categoriaId son opcionales (required = false) porque al entrar en /productos no vienen en la URL,
//    sin eso Spring daría error 400. Si llegan nulos, la consulta los ignora con (:param IS NULL OR ...)
//    Ejemplo de ejecución:
//    Texto y categoría nulos: muestra todos los productos
//    Solo texto: busca por el texto en cualquier categoría, y solo categoría: todos los de esa categoría
//    Los dos rellenos: solo los productos que cumplen el texto y la categoría
//    [CHECKLIST DE DEPURACIÓN — Controlador: listarProductos]
//    He probado /productos y /productos?texto=&categoriaId= y en los dos salen todos los productos,
//    8 por página (Página 1 de 3)
//    Buscando texto=A y ordenando por precio,desc, los enlaces de la paginación mantienen texto, categoriaId
//    y sort, y en la página 2 los productos siguen ordenados de mayor a menor precio
//    Después de buscar, el select de categoría y el de ordenar se quedan con la opción que había elegido
    @GetMapping("/productos")
    public String listarProductos(
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) Long categoriaId,
            @PageableDefault(size = 8, sort = "nombre")
            Pageable pageable, Model model
    ) {

//        Le pido al servicio la página de productos y la añado al model junto con los filtros para devolverlo
//        a la vista
        Page<ProductoListadoDto> page = productoService.buscar(texto, categoriaId, pageable);
        model.addAttribute("productos", page);
        model.addAttribute("texto", texto);
        model.addAttribute("categorias", categoriaService.listarParaSelect());
        model.addAttribute("categoriaId", categoriaId);

        return "productos/listar";
    }

//    Creo un formulario vacío y lo envío a la vista productos/formulario para crear un producto nuevo,
//    uso el método cargarSelectores del propio controlador, que solo añade al modelo los estados y las
//    categorías que necesitan los select del formulario
    @GetMapping("/productos/nuevo")
    public String nuevoProducto(Model model) {
        model.addAttribute("productoForm", new ProductoForm());
        cargarSelectores(model);
        return "productos/formulario";
    }

//    Añade al modelo los valores de EstadoProducto y las categorías
    private void cargarSelectores(Model model) {
        model.addAttribute("estados", EstadoProducto.values());
        model.addAttribute("categorias", categoriaService.listarParaSelect());
    }

//    [CHECKLIST DE DEPURACIÓN — Controlador: guardarProductos]
//    He probado a crear un producto con el nombre vacío y precio -5, hasErrors() da true y vuelve al
//    formulario mostrando los errores, sin perder los datos que había escrito, y cargarSelectores()
//    vuelve a rellenar los select de categoría y estado
//    Con datos correctos responde 302 y redirige a /productos (POST/Redirect/GET)
//    El controlador no usa repositorios, solo llama a productoService.crear() y recibe el DTO ProductoForm
//    en vez de la entidad
    @PostMapping("/productos")
    public String guardarProductos(
            @Valid @ModelAttribute("productoForm") ProductoForm productoForm,
            BindingResult errores,
            Model model
    ){
        if (errores.hasErrors()) {
            cargarSelectores(model);
            return "productos/formulario";
        }
        productoService.crear(productoForm);
        return "redirect:/productos";
    }

//    [CHECKLIST DE DEPURACIÓN — Controlador: mostrarFormularioRelleno]
//    Al editar un producto que existe responde 200 y el formulario sale relleno con sus datos, con su
//    categoría y su estado ya marcados en los select
//    Si pido /productos/9999/editar salta RecursoNoEncontradoException y devuelve un 404 con mi
//    vista error/404, no la Whitelabel Error Page
    @GetMapping("/productos/{id}/editar")
    public String mostrarFormularioRelleno(
            @PathVariable Long id,
            Model model
    ){
        model.addAttribute("productoForm", productoService.obtenerParaEditar(id));
        model.addAttribute("productoId",id);
        cargarSelectores(model);
        return "productos/formulario";
    }

//    [CHECKLIST DE DEPURACIÓN — Controlador: guardarCambios]
//    He editado el nombre, la talla, el color, el precio y el stock de un producto, responde 302 y
//    redirige a /productos, y en la base de datos los cambios siguen ahí después de reiniciar la aplicación
    @PostMapping("/productos/{id}")
    public String guardarCambios(
            @PathVariable Long id,
            @Valid @ModelAttribute("productoForm") ProductoForm productoForm,
            BindingResult errores,
            Model model
    ){
        if(errores.hasErrors()){
            cargarSelectores(model);
            model.addAttribute("productoId",id);
            return "productos/formulario";
        }

        productoService.actualizar(id,productoForm);
        return "redirect:/productos";

    }

//    [CHECKLIST DE DEPURACIÓN — Controlador: modificarEstado]
//    Pulsando el botón Agotado el POST responde 302, el estado cambia a AGOTADO en la base de datos y la
//    tarjeta del listado ya sale con el estado nuevo
    @PostMapping("/productos/{id}/estado")
    public String modificarEstado(@PathVariable Long id, @RequestParam (name = "estado") EstadoProducto estadoProducto){

        productoService.cambiarEstado(id,estadoProducto);
        return "redirect:/productos";
    }

//    [CHECKLIST DE DEPURACIÓN — Controlador: borrarProducto]
//    El borrado se hace con un formulario POST y no con un enlace GET, he borrado un producto de prueba,
//    responde 302 y desaparece de la base de datos
    @PostMapping("/productos/{id}/borrar")
    public String borrarProducto(@PathVariable Long id){

        productoService.borrar(id);
        return "redirect:/productos";
    }
}
