package com.franciscobravo.demo_ProyectoGestionDeEvento.Repository;

import com.franciscobravo.demo_ProyectoGestionDeEvento.Models.Entity.ClassEvento;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface EventoRepository extends JpaRepository<ClassEvento, Long > {
    //bloquea el evento para escritutra mienstra se realiza la operacion
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Transactional
    Optional<ClassEvento>findById(Long id);
}
