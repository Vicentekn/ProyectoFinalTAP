package model;

/**
 * Clase que representa la configuración de tarifas por tipo de vehículo.
 *
 * Es una clase modelo sencilla con atributos normales y sus getters/setters.
 * Se usa en el Panel de Administración y en las estrategias de cobro.
 */
public class Tarifa {

    private Long id;
    private String tipoVehiculo;
    private double costoHora;
    private double costoFraccion;
    private int minutosGracia;
    private double costoBoletoPerdido;
    private boolean activo;

    /**
     * Constructor por defecto con valores estándar de inicialización.
     */
    public Tarifa() {
        this(0L, "", 0.0, 0.0, 15, 150.0, true);
    }

    /**
     * Constructor parametrizado para instanciar una tarifa completa.
     *
     * @param id                 Identificador único en base de datos.
     * @param tipoVehiculo       Categoría de vehículo (Automóvil, Motocicleta, Camioneta).
     * @param costoHora          Tarifa base por cada hora completa de estancia.
     * @param costoFraccion      Tarifa aplicada por cada fracción adicional (ej. 15 min).
     * @param minutosGracia      Tiempo de tolerancia sin costo al ingresar.
     * @param costoBoletoPerdido Multa fija aplicable en caso de extravío del comprobante.
     * @param activo             Indica si la tarifa está vigente en el sistema.
     */
    public Tarifa(Long id, String tipoVehiculo, double costoHora, double costoFraccion,
                  int minutosGracia, double costoBoletoPerdido, boolean activo) {
        this.id = id;
        this.tipoVehiculo = tipoVehiculo;
        this.costoHora = costoHora;
        this.costoFraccion = costoFraccion;
        this.minutosGracia = minutosGracia;
        this.costoBoletoPerdido = costoBoletoPerdido;
        this.activo = activo;
    }

    // --- Getters y Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTipoVehiculo() {
        return tipoVehiculo;
    }

    public void setTipoVehiculo(String tipoVehiculo) {
        this.tipoVehiculo = tipoVehiculo;
    }

    public double getCostoHora() {
        return costoHora;
    }

    public void setCostoHora(double costoHora) {
        this.costoHora = costoHora;
    }

    public double getCostoFraccion() {
        return costoFraccion;
    }

    public void setCostoFraccion(double costoFraccion) {
        this.costoFraccion = costoFraccion;
    }

    public int getMinutosGracia() {
        return minutosGracia;
    }

    public void setMinutosGracia(int minutosGracia) {
        this.minutosGracia = minutosGracia;
    }

    public double getCostoBoletoPerdido() {
        return costoBoletoPerdido;
    }

    public void setCostoBoletoPerdido(double costoBoletoPerdido) {
        this.costoBoletoPerdido = costoBoletoPerdido;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    /**
     * Permite que el objeto Tarifa se muestre de forma legible dentro de un ComboBox de JavaFX.
     */
    @Override
    public String toString() {
        return getTipoVehiculo() + " ($" + String.format("%.2f", getCostoHora()) + "/hr)";
    }
}