package com.franciscobravo.demo_ProyectoGestionDeEvento.Controllers;

import com.franciscobravo.demo_ProyectoGestionDeEvento.Models.Entity.ClassEvento;
import com.franciscobravo.demo_ProyectoGestionDeEvento.Service.ServiceEvento;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/evento")
public class EventoController {

    private final ServiceEvento serviceEvento;

    public EventoController(ServiceEvento serviceEvento) {
        this.serviceEvento = serviceEvento;
    }

    @GetMapping
    public ResponseEntity<List<ClassEvento>>findAll(){
        List<ClassEvento>eventos = serviceEvento.findAll();
        return ResponseEntity.ok(eventos);
    }
    @GetMapping("/{id}")
    public ResponseEntity<ClassEvento> findById(@PathVariable Long id) {
        if (id <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El ID debe ser un número positivo.");
        }

        return serviceEvento.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Registro no encontrado con ID: " + id));
    }

    @PostMapping
    public ResponseEntity<ClassEvento>create (@Valid @RequestBody ClassEvento saveClassEvento){
        ClassEvento nuevo = serviceEvento.save(saveClassEvento);
        return  ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<ClassEvento>delete(@PathVariable Long id){
        if (serviceEvento.findById(id).isEmpty()) {
            throw  new ResponseStatusException(HttpStatus.NOT_FOUND,"Registro no encontrado");
        }
        serviceEvento.delete(id);
        return ResponseEntity.noContent().build();
    }
    @PutMapping("/{id}")
    public ResponseEntity<ClassEvento>update(@PathVariable Long id, @Valid @RequestBody ClassEvento updateClassEvento){
        return  serviceEvento.update(id, updateClassEvento).map(ResponseEntity::ok).orElseThrow(()->new IllegalArgumentException("registro no encontrado" + id));
    }
}
