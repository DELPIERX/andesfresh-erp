package com.andesfresh.portal.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
@Table(name = "empleados")
public class Empleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Ingrese los nombres")
    private String nombres;

    @NotBlank(message = "Ingrese los apellidos")
    private String apellidos;

    @NotBlank(message = "Ingrese el cargo")
    @Column(length = 80)
    private String cargo;

    @NotNull(message = "Ingrese la fecha de ingreso")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaIngreso;

    @NotNull(message = "Ingrese el sueldo")
    @Positive(message = "El sueldo debe ser mayor que cero")
    private Double sueldo;

    @NotBlank(message = "Ingrese la dirección")
    private String direccion;

    public Empleado() { }

    public Empleado(String nombres, String apellidos, String cargo, LocalDate fechaIngreso,
                    Double sueldo, String direccion) {
        this(nombres, apellidos, fechaIngreso, sueldo, direccion);
        this.cargo = cargo;
    }

    public Empleado(String nombres, String apellidos, LocalDate fechaIngreso,
                    Double sueldo, String direccion) {
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.fechaIngreso = fechaIngreso;
        this.sueldo = sueldo;
        this.direccion = direccion;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }
    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDate fechaIngreso) { this.fechaIngreso = fechaIngreso; }
    public Double getSueldo() { return sueldo; }
    public void setSueldo(Double sueldo) { this.sueldo = sueldo; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
}
