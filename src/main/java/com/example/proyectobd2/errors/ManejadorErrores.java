package com.example.proyectobd2.errors;

import com.example.proyectobd2.dto.Mensaje;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Mensaje> manejar(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(new Mensaje(e.getReason()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Mensaje> jsonInvalido() {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new Mensaje("El cuerpo de la petición no es un JSON válido"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Mensaje> datosInvalidos(MethodArgumentNotValidException e) {
        String mensaje = e.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        return ResponseEntity.badRequest().body(new Mensaje(mensaje));
    }

    // Una llave foránea que no existe (por ejemplo una categoría inválida) o un registro
    // que no se puede borrar porque otros datos dependen de él
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Mensaje> integridad() {
        return ResponseEntity.badRequest()
                .body(new Mensaje("Los datos no son válidos o el registro está relacionado con otros datos"));
    }
}