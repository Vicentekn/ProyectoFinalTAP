package model;

import java.time.LocalDateTime;

/**
 * Clase que representa a un usuario del sistema (Administrador, Operador o Auditor).
 *
 * Es una clase modelo sencilla: solo tiene atributos privados,
 * un constructor y sus métodos get/set de toda la vida.
 */
public class Usuario {

    // Atributos privados con sus getters y setters
    private Long id;
    private String nombre;
    private String username;
    private String password;
    private String rol;
    private boolean activo;
    private LocalDateTime fechaCreacion;

    /**
     * Constructor por defecto. Inicializa las propiedades con valores base seguros
     * y asigna el rol operativo por omisión.
     */
    public Usuario() {
        this.id = 0L;
        this.nombre = "";
        this.username = "";
        this.password = "";
        this.rol = "OPERADOR";
        this.activo = true;
    }

    // --- Getters y Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}