package com.franciscobravo.demo_ProyectoGestionDeEvento.Service;

import com.franciscobravo.demo_ProyectoGestionDeEvento.Models.Entity.ClassEvento;
import com.franciscobravo.demo_ProyectoGestionDeEvento.Models.Enum.EventoEnum;
import com.franciscobravo.demo_ProyectoGestionDeEvento.Repository.EventoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ServiceEventoImpl implements ServiceEvento {
    private final EventoRepository eventoRepository;

    public ServiceEventoImpl(EventoRepository eventoRepository) {
        this.eventoRepository = eventoRepository;
    }

    @Override
    public List<ClassEvento> findAll() {
        return eventoRepository.findAll();
    }

    @Override

    public Optional<ClassEvento> findById(Long id) {
        return eventoRepository.findById(id);
    }

    @Override
    @Transactional
    public Optional<ClassEvento> update(Long id, ClassEvento updateClassEvento) {
        return eventoRepository.findById(id).map(evento -> {
            // Validar capacidad
            if(updateClassEvento.getCapacidad() < evento.getTicketVenta()){
                throw new IllegalArgumentException("La capacidad no puede ser menor que los tickets ya vendidos");
            }

            // Actualizar campos
            evento.setTitle(updateClassEvento.getTitle());
            evento.setDescripcion(updateClassEvento.getDescripcion());
            evento.setLocalidad(updateClassEvento.getLocalidad());
            evento.setComienzo(updateClassEvento.getComienzo());
            evento.setLfinal(updateClassEvento.getLfinal());
            evento.setCapacidad(updateClassEvento.getCapacidad());
            evento.setPrecioDeVenta(updateClassEvento.getPrecioDeVenta());
            evento.setStatus(updateClassEvento.getStatus());

            return eventoRepository.save(evento);
        });
    }

    @Override
    @Transactional
    public ClassEvento save(ClassEvento saveClassEvento) {
        return eventoRepository.save(saveClassEvento);
    }

    @Override
    @Transactional
    public Optional<ClassEvento> delete(Long id) {
        return eventoRepository.findById(id).map(evento->{
            eventoRepository.delete(evento);
            return evento;
        });
    }
    // Método adicional: vender ticket con control de overbooking
    @Transactional
    public ClassEvento venderTicket(Long id) {
        ClassEvento evento = eventoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Evento no encontrado"));

        if (evento.getTicketVenta() >= evento.getCapacidad()) {
            throw new RuntimeException("No hay tickets disponibles");
        }

        evento.setTicketVenta(evento.getTicketVenta() + 1);
        actualizarStatus(evento);
        return eventoRepository.save(evento);
    }

    //metodo para actualizar status automaticamente
    private void actualizarStatus(ClassEvento evento){
        LocalDateTime ahora = LocalDateTime.now();

        if (evento.getComienzo() != null && evento.getLfinal() !=null){
            if (ahora.isBefore(evento.getComienzo())) {
                evento.setStatus(EventoEnum.Proximo);
            } else if (!ahora.isAfter(evento.getLfinal())) {
                evento.setStatus(EventoEnum.Publicado);

            }else {
                evento.setStatus(EventoEnum.Cancelado);
            }
        }
    }
}

