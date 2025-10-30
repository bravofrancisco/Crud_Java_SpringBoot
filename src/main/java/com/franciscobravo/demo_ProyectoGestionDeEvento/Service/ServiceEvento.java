package com.franciscobravo.demo_ProyectoGestionDeEvento.Service;

import com.franciscobravo.demo_ProyectoGestionDeEvento.Models.Entity.ClassEvento;

import java.util.List;
import java.util.Optional;

public interface ServiceEvento {

    List<ClassEvento>findAll();
    Optional<ClassEvento>findById(Long id);
    Optional<ClassEvento>update(Long id, ClassEvento updateClassEvento);
    ClassEvento save (ClassEvento saveClassEvento);
    Optional<ClassEvento>delete(Long id);
}
