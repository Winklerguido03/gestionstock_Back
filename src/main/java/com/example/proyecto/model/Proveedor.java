package com.example.proyecto.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;

@Entity
@Table(name = "Proveedor")
public class Proveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id_proveedor")
    private Long idProveedor;

    @Column(name="nombre_proveedor",nullable = false)
    private String nombreProveedor;

    @Column(name="telefono",nullable = false)
    private String telefono;

    @Column(name = "email", unique = true, nullable = false)
    @Email
    private String email;

    @Column(name="direccion",nullable = false)
    private String direccion;

    public Long getIdProveedor() {
        return idProveedor;
    }

    public String getNombreProveedor() {
        return nombreProveedor;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getEmail(){
        return email;
    }

    public String getDireccion(){
        return direccion;
    }

    public void setIdProveedor(Long idProveedor) {
        this.idProveedor = idProveedor;
    }

    public void setNombreProveedor(String nombreProveedor) {
        this.nombreProveedor = nombreProveedor;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
}
