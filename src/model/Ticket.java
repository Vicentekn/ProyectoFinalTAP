package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Clase que representa un Ticket de acceso y cobro vehicular.
 *
 * Es una clase modelo sencilla con atributos normales y sus getters/setters.
 * También tiene algunos getters extra que devuelven texto ya formateado
 * para mostrarlo bonito en las tablas (TableView) de JavaFX.
 */
public class Ticket {

    private Long id;
    private String folio;
    private String placa;
    private String tipoVehiculo;
    private LocalDateTime fechaIngreso;
    private LocalDateTime fechaSalida;
    private int cajonAsignado;
    private double montoTotal;
    private String estado;
    private Long usuarioIngresoId;
    private Long usuarioSalidaId;

    // Formato para mostrar las fechas legibles en las tablas
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    /**
     * Constructor por defecto. Inicializa las propiedades con valores base
     * y establece el estado inicial en 'EN_ESTACIONAMIENTO'.
     */
    public Ticket() {
        this.id = 0L;
        this.folio = "";
        this.placa = "";
        this.tipoVehiculo = "Automóvil";
        this.fechaIngreso = LocalDateTime.now();
        this.cajonAsignado = 0;
        this.montoTotal = 0.0;
        this.estado = "EN_ESTACIONAMIENTO";
    }

    // --- Getters extra con texto formateado para las tablas ---

    /**
     * Devuelve la fecha de ingreso como texto listo para mostrar en una tabla.
     */
    public String getFechaIngresoFormateada() {
        return (fechaIngreso != null) ? fechaIngreso.format(FORMATTER) : "";
    }

    /**
     * Devuelve la fecha de salida como texto, o "En curso" si el ticket sigue activo.
     */
    public String getFechaSalidaFormateada() {
        return (fechaSalida != null) ? fechaSalida.format(FORMATTER) : "En curso";
    }

    /**
     * Devuelve el monto total como texto con signo de pesos.
     */
    public String getMontoFormateado() {
        return String.format("$%.2f", montoTotal);
    }

    // --- Getters y Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFolio() {
        return folio;
    }

    public void setFolio(String folio) {
        this.folio = folio;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getTipoVehiculo() {
        return tipoVehiculo;
    }

    public void setTipoVehiculo(String tipoVehiculo) {
        this.tipoVehiculo = tipoVehiculo;
    }

    public LocalDateTime getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDateTime fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public LocalDateTime getFechaSalida() {
        return fechaSalida;
    }

    public void setFechaSalida(LocalDateTime fechaSalida) {
        this.fechaSalida = fechaSalida;
    }

    public int getCajonAsignado() {
        return cajonAsignado;
    }

    public void setCajonAsignado(int cajonAsignado) {
        this.cajonAsignado = cajonAsignado;
    }

    public double getMontoTotal() {
        return montoTotal;
    }

    public void setMontoTotal(double montoTotal) {
        this.montoTotal = montoTotal;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Long getUsuarioIngresoId() { return usuarioIngresoId; }
    public void setUsuarioIngresoId(Long usuarioIngresoId) { this.usuarioIngresoId = usuarioIngresoId; }

    public Long getUsuarioSalidaId() { return usuarioSalidaId; }
    public void setUsuarioSalidaId(Long usuarioSalidaId) { this.usuarioSalidaId = usuarioSalidaId; }
}