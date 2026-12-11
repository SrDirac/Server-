package com.srdirac.bellianno.excepcion;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

//    Con @ControllerAdvice los errores se gestionan en un solo sitio para todos los controladores,
//    así no tengo que poner try/catch en cada método
@ControllerAdvice
public class ManejadorGlobalExcepciones {

//    [CHECKLIST DE DEPURACIÓN — Manejo global de errores: 404]
//    He probado /productos/9999/editar y /pedidos/9999, los servicios lanzan RecursoNoEncontradoException,
//    se captura aquí y devuelve HTTP 404 con mi vista error/404, no la Whitelabel Error Page
    @ExceptionHandler(RecursoNoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String manejarNoEncontrado(RecursoNoEncontradoException ex, Model model) {
        model.addAttribute("mensaje", ex.getMessage());
        return "error/404";
    }

//    [CHECKLIST DE DEPURACIÓN — Manejo global de errores: 409]
//    He borrado la categoría Camisetas y polos, que tiene productos, la base de datos lanza
//    DataIntegrityViolationException, se captura aquí y responde HTTP 409 con la vista error/409
//    Borrando una categoría vacía no entra aquí, se borra y redirige con 302
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String manejarIntegridadReferencial(DataIntegrityViolationException ex, Model model) {
        //Si pongo ex.getMessage() salen datos de las tablas al usuario, que es información que no quiero que vea.
        model.addAttribute("mensaje", "No se puede completar la operación: el registro está en uso por otros datos o ya existe uno igual.");
        return "error/409";
    }


}
