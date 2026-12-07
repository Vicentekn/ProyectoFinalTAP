package controller;

import config.ConexionDB;
import dao.TicketDAOImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.Ticket;
import model.Usuario;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import java.util.HashMap;
import java.util.Map;

/**
 * Controlador para el módulo de Auditoría y Reportes Financieros (CU-06).
 *
 * Pertenece a la capa Controlador (MVC). Permite al rol AUDITOR consultar
 * historiales operativos por rango de fechas y calcular ingresos totales.
 *
 * @author Vicente Soto García
 * @version 1.0
 */
public class AuditoriaController {

    @FXML private Label lblAuditorActivo;
    @FXML private Label lblEstado;

    @FXML private DatePicker dpFechaInicio;
    @FXML private DatePicker dpFechaFin;
    @FXML private ComboBox<String> cmbEstadoFiltro;

    @FXML private Label lblIngresosTotales;
    @FXML private Label lblTotalPagados;
    @FXML private Label lblTotalRegistros;

    @FXML private TableView<Ticket> tblAuditoria;
    @FXML private TableColumn<Ticket, String> colFolio;
    @FXML private TableColumn<Ticket, String> colPlaca;
    @FXML private TableColumn<Ticket, String> colTipo;
    @FXML private TableColumn<Ticket, Number> colCajon;
    @FXML private TableColumn<Ticket, String> colIngreso;
    @FXML private TableColumn<Ticket, String> colSalida;
    @FXML private TableColumn<Ticket, String> colMonto;
    @FXML private TableColumn<Ticket, String> colEstado;

    @FXML private BarChart<String, Number> chartIngresosVehiculo;
    @FXML private PieChart chartEstadosTickets;

    private TicketDAOImpl ticketDAO;
    private final ObservableList<Ticket> listaResultados = FXCollections.observableArrayList();

    /**
     * Inicializa la vista de auditoría: instancia el DAO, configura la tabla,
     * establece el rango de fechas por defecto (últimos 30 días) y ejecuta
     * la primera consulta de reporte.
     */
    @FXML
    public void initialize() {
        try {
            ticketDAO = new TicketDAOImpl(ConexionDB.getConnection());
            configurarTabla();

            // Por defecto consulta los últimos 30 días hasta hoy
            dpFechaInicio.setValue(LocalDate.now().minusDays(30));
            dpFechaFin.setValue(LocalDate.now());

            cmbEstadoFiltro.setItems(FXCollections.observableArrayList(
                    "TODOS", "PAGADO", "EN_ESTACIONAMIENTO", "CANCELADO"));
            cmbEstadoFiltro.getSelectionModel().select("TODOS");

            handleConsultarReporte();
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Conexión", e.getMessage());
        }
    }

    /**
     * Asigna el usuario auditor en sesión y muestra su nombre en la barra superior.
     *
     * @param usuario Objeto {@link Usuario} autenticado en el sistema.
     */
    public void setUsuarioActual(Usuario usuario) {
        if (usuario != null) {
            lblAuditorActivo.setText("Auditor en sesión: " + usuario.getNombre() + " (" + usuario.getRol() + ")");
        }
    }

    /**
     * Vincula las columnas del TableView con los getters del modelo {@link Ticket}
     * mediante {@link PropertyValueFactory}.
     */
    private void configurarTabla() {
        // PropertyValueFactory busca solo el método getXxx() del modelo, sin lambdas
        colFolio.setCellValueFactory(new PropertyValueFactory<>("folio"));
        colPlaca.setCellValueFactory(new PropertyValueFactory<>("placa"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoVehiculo"));
        colCajon.setCellValueFactory(new PropertyValueFactory<>("cajonAsignado"));
        colIngreso.setCellValueFactory(new PropertyValueFactory<>("fechaIngresoFormateada"));
        colSalida.setCellValueFactory(new PropertyValueFactory<>("fechaSalidaFormateada"));
        colMonto.setCellValueFactory(new PropertyValueFactory<>("montoFormateado"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        tblAuditoria.setItems(listaResultados);
    }

    /**
     * Ejecuta la consulta filtrada por fechas y recalcula los indicadores financieros (CU-06).
     */
    @FXML
    private void handleConsultarReporte() {
        LocalDate inicio = dpFechaInicio.getValue();
        LocalDate fin = dpFechaFin.getValue();

        if (inicio == null || fin == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Fechas Requeridas", "Seleccione ambas fechas para realizar el corte.");
            return;
        }
        if (inicio.isAfter(fin)) {
            mostrarAlerta(Alert.AlertType.WARNING, "Rango Inválido", "La fecha inicial no puede ser posterior a la fecha final.");
            return;
        }

        LocalDateTime fechaHoraInicio = inicio.atStartOfDay();
        LocalDateTime fechaHoraFin = fin.atTime(LocalTime.MAX);
        String estadoSeleccionado = cmbEstadoFiltro.getValue();

        List<Ticket> resultados = ticketDAO.buscarPorRangoFechas(fechaHoraInicio, fechaHoraFin, estadoSeleccionado);
        listaResultados.setAll(resultados);

        // Calcular KPIs financieros
        double ingresosTotales = 0.0;
        int ticketsPagados = 0;

        for (Ticket t : resultados) {
            if ("PAGADO".equalsIgnoreCase(t.getEstado())) {
                ingresosTotales += t.getMontoTotal();
                ticketsPagados++;
            }
        }

        lblIngresosTotales.setText(String.format("$%.2f MXN", ingresosTotales));
        lblTotalPagados.setText(String.valueOf(ticketsPagados));
        lblTotalRegistros.setText(String.valueOf(resultados.size()));
        lblEstado.setText("Consulta completada: " + resultados.size() + " registros encontrados.");

        actualizarGraficasAuditoria(resultados);
    }

    /**
     * Actualiza las gráficas de la vista con los resultados de la consulta:
     * ingresos por tipo de vehículo (barras) y conteo de tickets por estado (pastel).
     *
     * @param resultados Lista de tickets obtenidos del reporte filtrado.
     */
    private void actualizarGraficasAuditoria(List<Ticket> resultados) {
        Map<String, Double> ingresosPorTipo = new HashMap<>();
        Map<String, Integer> conteoEstados = new HashMap<>();

        for (Ticket t : resultados) {
            conteoEstados.put(t.getEstado(), conteoEstados.getOrDefault(t.getEstado(), 0) + 1);
            if ("PAGADO".equalsIgnoreCase(t.getEstado())) {
                ingresosPorTipo.put(t.getTipoVehiculo(),
                        ingresosPorTipo.getOrDefault(t.getTipoVehiculo(), 0.0) + t.getMontoTotal());
            }
        }

        // 1. Gráfica de Barras: Ingresos por Tipo de Vehículo
        chartIngresosVehiculo.getData().clear();
        XYChart.Series<String, Number> serieIngresos = new XYChart.Series<>();
        serieIngresos.setName("Ingresos");
        for (Map.Entry<String, Double> entry : ingresosPorTipo.entrySet()) {
            serieIngresos.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        chartIngresosVehiculo.getData().add(serieIngresos);

        // 2. Gráfica de Pastel: Tickets por Estado
        ObservableList<PieChart.Data> datosPastel = FXCollections.observableArrayList();
        for (Map.Entry<String, Integer> entry : conteoEstados.entrySet()) {
            datosPastel.add(new PieChart.Data(entry.getKey() + " (" + entry.getValue() + ")", entry.getValue()));
        }
        chartEstadosTickets.setData(datosPastel);
    }

    /**
     * Cierra la sesión del auditor y regresa a la pantalla de login.
     */
    @FXML
    private void handleCerrarSesion() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/login_view.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) tblAuditoria.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Sistema de Administración de Estacionamiento - Login");
            stage.setResizable(false);
            stage.centerOnScreen();
        } catch (Exception e) {
            System.err.println("Error al cerrar sesión: " + e.getMessage());
        }
    }

    /**
     * Muestra un cuadro de diálogo de alerta al usuario.
     *
     * @param tipo    Tipo de alerta (INFORMATION, WARNING, ERROR, etc.).
     * @param titulo  Título de la ventana del diálogo.
     * @param mensaje Texto descriptivo del mensaje a mostrar.
     */
    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}