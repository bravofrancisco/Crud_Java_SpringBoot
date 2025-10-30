package com.franciscobravo.demo_ProyectoGestionDeEvento.Models.Entity;

import com.franciscobravo.demo_ProyectoGestionDeEvento.Models.Enum.EventoEnum;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "eventos")
public class ClassEvento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El título no puede estar vacío")
    @Size(max = 100, message = "El título no puede superar los 100 caracteres")
    private String title;

    @NotBlank(message = "La descripción no puede estar vacía")
    @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
    private String descripcion;

    @NotBlank(message = "La localidad no puede estar vacía")
    @Size(max = 100, message = "La localidad no puede superar los 100 caracteres")
    private String localidad;

    @NotNull(message = "La fecha de comienzo es obligatoria")
    private LocalDateTime comienzo;

    @NotNull(message = "La fecha de finalización es obligatoria")
    private LocalDateTime lfinal;

    @Positive(message = "La capacidad debe ser mayor a 0")
    private int capacidad;

    @Min(value = 0, message = "El número de tickets vendidos no puede ser negativo")
    private int ticketVenta;

//    @Column(precision = 10, scale = 2)
    @PositiveOrZero(message = "El precio de venta no puede ser negativo")
    private float precioDeVenta;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "El estado del evento es obligatorio")
    private EventoEnum status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ClassEvento() {
    }

    public ClassEvento(Long id, String title, String descripcion, String localidad, LocalDateTime comienzo, LocalDateTime lfinal, int capacidad, int ticketVenta, float precioDeVenta, EventoEnum status, LocalDateTime createdAt, LocalDateTime updatedAt, int ticketVentaAnterior) {
        this.id = id;
        this.title = title;
        this.descripcion = descripcion;
        this.localidad = localidad;
        this.comienzo = comienzo;
        this.lfinal = lfinal;
        this.capacidad = capacidad;
        this.ticketVenta = ticketVenta;
        this.precioDeVenta = precioDeVenta;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.ticketVentaAnterior = ticketVentaAnterior;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getLocalidad() {
        return localidad;
    }

    public void setLocalidad(String localidad) {
        this.localidad = localidad;
    }

    public LocalDateTime getComienzo() {
        return comienzo;
    }

    public void setComienzo(LocalDateTime comienzo) {
        this.comienzo = comienzo;
    }

    public LocalDateTime getLfinal() {
        return lfinal;
    }

    public void setLfinal(LocalDateTime lfinal) {
        this.lfinal = lfinal;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(int capacidad) {
        this.capacidad = capacidad;
    }

    public int getTicketVenta() {
        return ticketVenta;
    }

    public void setTicketVenta(int ticketVenta) {
        this.ticketVenta = ticketVenta;
    }

    public float getPrecioDeVenta() {
        return precioDeVenta;
    }

    public void setPrecioDeVenta(float precioDeVenta) {
        this.precioDeVenta = precioDeVenta;
    }

    public EventoEnum getStatus() {
        return status;
    }

    public void setStatus(EventoEnum status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "ClassEvento{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", localidad='" + localidad + '\'' +
                ", comienzo=" + comienzo +
                ", lfinal=" + lfinal +
                ", capacidad=" + capacidad +
                ", ticketVenta=" + ticketVenta +
                ", precioDeVenta=" + precioDeVenta +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", ticketVentaAnterior=" + ticketVentaAnterior +
                '}';
    }

    @Transient
    private int ticketVentaAnterior; // Para controlar cambios en ticketVenta

    @PrePersist
    private void antesDeInsertar() {
        this.createdAt = LocalDateTime.now();
        validarFechasYCapacidad();
        validarPrecioActivo();
        ticketVentaAnterior = ticketVenta;
    }

    @PostLoad
    private void cargarTicketVentaAnterior() {
        // Se ejecuta después de cargar la entidad desde BD
        ticketVentaAnterior = ticketVenta;
    }

    @PreUpdate
    private void antesDeActualizar() {
        this.updatedAt = LocalDateTime.now();
        validarFechasYCapacidad();
        validarPrecioActivo();
        validarModificaciones();
        ticketVentaAnterior = ticketVenta;
    }

    private void validarFechasYCapacidad() {
        if (comienzo != null && lfinal != null && lfinal.isBefore(comienzo)) {
            throw new IllegalArgumentException("La fecha de finalización no puede ser anterior a la fecha de comienzo");
        }
        if (ticketVenta > capacidad) {
            throw new IllegalArgumentException("El número de tickets vendidos no puede exceder la capacidad del evento");
        }
    }

    private void validarPrecioActivo() {
        if (status != null && status.name().equals("ACTIVO") && precioDeVenta <= 0) {
            throw new IllegalArgumentException("El precio de venta debe ser mayor a 0 si el evento está activo");
        }
    }

    private void validarModificaciones() {
        LocalDateTime ahora = LocalDateTime.now();

        // No se puede modificar fechas si el evento ya comenzó
        if (comienzo != null && comienzo.isBefore(ahora)) {
            throw new IllegalArgumentException("No se puede modificar la fecha de comienzo de un evento que ya inició");
        }
        if (lfinal != null && comienzo != null && comienzo.isBefore(ahora)) {
            throw new IllegalArgumentException("No se puede modificar la fecha de finalización de un evento que ya inició");
        }

        // ticketVenta no puede disminuir
        if (ticketVenta < ticketVentaAnterior) {
            throw new IllegalArgumentException("El número de tickets vendidos no puede disminuir");
        }
        if (capacidad < ticketVenta) {
            throw new IllegalArgumentException("La capacidad no puede ser menor que los tickets vendidos");
        }
    }


}
