package controller;

import config.ConexionDB;
import dao.TarifaDAOImpl;
import dao.UsuarioDAOImpl;
import model.Tarifa;
import model.Usuario;
import security.HashUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.util.Optional;

import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import java.util.HashMap;
import java.util.Map;

/**
 * Controlador para el Panel de Administración del sistema.
 *
 * Pertenece a la capa Controlador (MVC). Permite al rol ADMINISTRADOR
 * configurar y actualizar tarifas (CU-05) y gestionar las cuentas y roles
 * del personal aplicando cifrado SHA-1 (RNF-02).
 *
 * @author Vicente Soto García
 * @version 1.0
 */
public class AdminController {

    @FXML private Label lblAdminActivo;
    @FXML private Label lblEstado;

    // Controles Pestaña Tarifas
    @FXML private TextField txtTipoVehiculo;
    @FXML private TextField txtCostoHora;
    @FXML private TextField txtCostoFraccion;
    @FXML private TextField txtMinutosGracia;
    @FXML private TextField txtBoletoPerdido;
    @FXML private CheckBox chkTarifaActiva;

    @FXML private TableView<Tarifa> tblTarifas;
    @FXML private TableColumn<Tarifa, Number> colTarifaId;
    @FXML private TableColumn<Tarifa, String> colTarifaTipo;
    @FXML private TableColumn<Tarifa, Number> colTarifaHora;
    @FXML private TableColumn<Tarifa, Number> colTarifaFraccion;
    @FXML private TableColumn<Tarifa, Number> colTarifaGracia;
    @FXML private TableColumn<Tarifa, Number> colTarifaPerdido;
    @FXML private TableColumn<Tarifa, Boolean> colTarifaActivo;

    // Controles Pestaña Usuarios
    @FXML private TextField txtNombreUsuario;
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPasswordUsuario;
    @FXML private ComboBox<String> cmbRolUsuario;
    @FXML private CheckBox chkUsuarioActivo;

    @FXML private TableView<Usuario> tblUsuarios;
    @FXML private TableColumn<Usuario, Number> colUsrId;
    @FXML private TableColumn<Usuario, String> colUsrNombre;
    @FXML private TableColumn<Usuario, String> colUsrUsername;
    @FXML private TableColumn<Usuario, String> colUsrRol;
    @FXML private TableColumn<Usuario, Boolean> colUsrActivo;

    @FXML private BarChart<String, Number> chartTarifas;
    @FXML private PieChart chartUsuariosRol;

    private Usuario adminActual;
    private TarifaDAOImpl tarifaDAO;
    private UsuarioDAOImpl usuarioDAO;

    private Tarifa tarifaSeleccionada;
    private Usuario usuarioSeleccionado;

    private final ObservableList<Tarifa> listaTarifas = FXCollections.observableArrayList();
    private final ObservableList<Usuario> listaUsuarios = FXCollections.observableArrayList();

    /**
     * Inicializa el panel de administración: instancia los DAOs, configura las
     * tablas de tarifas y usuarios, carga los datos desde MySQL y registra
     * los listeners de selección de filas.
     */
    @FXML
    public void initialize() {
        try {
            tarifaDAO = new TarifaDAOImpl(ConexionDB.getConnection());
            usuarioDAO = new UsuarioDAOImpl(ConexionDB.getConnection());

            configurarTablas();
            cmbRolUsuario.setItems(FXCollections.observableArrayList("ADMINISTRADOR", "OPERADOR", "AUDITOR"));
            cmbRolUsuario.getSelectionModel().select("OPERADOR");

            cargarDatos();

            // Listener para cargar tarifa seleccionada en el formulario
            tblTarifas.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) {
                    tarifaSeleccionada = newVal;
                    txtTipoVehiculo.setText(newVal.getTipoVehiculo());
                    txtCostoHora.setText(String.valueOf(newVal.getCostoHora()));
                    txtCostoFraccion.setText(String.valueOf(newVal.getCostoFraccion()));
                    txtMinutosGracia.setText(String.valueOf(newVal.getMinutosGracia()));
                    txtBoletoPerdido.setText(String.valueOf(newVal.getCostoBoletoPerdido()));
                    chkTarifaActiva.setSelected(newVal.isActivo());
                }
            });

            // Listener para cargar usuario seleccionado en el formulario
            tblUsuarios.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) {
                    usuarioSeleccionado = newVal;
                    txtNombreUsuario.setText(newVal.getNombre());
                    txtUsername.setText(newVal.getUsername());
                    txtPasswordUsuario.clear();
                    cmbRolUsuario.setValue(newVal.getRol());
                    chkUsuarioActivo.setSelected(newVal.isActivo());
                }
            });

        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Conexión", e.getMessage());
        }
    }

    /**
     * Asigna el administrador en sesión y muestra su nombre en la barra superior.
     *
     * @param usuario Objeto {@link Usuario} autenticado con rol ADMINISTRADOR.
     */
    public void setUsuarioActual(Usuario usuario) {
        this.adminActual = usuario;
        if (usuario != null) {
            lblAdminActivo.setText("Administrador: " + usuario.getNombre());
        }
    }

    /**
     * Vincula las columnas de ambas tablas (tarifas y usuarios) con los getters
     * de sus respectivos modelos mediante {@link PropertyValueFactory}.
     */
    private void configurarTablas() {
        // PropertyValueFactory busca solo el método getXxx() del modelo, sin lambdas
        colTarifaId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTarifaTipo.setCellValueFactory(new PropertyValueFactory<>("tipoVehiculo"));
        colTarifaHora.setCellValueFactory(new PropertyValueFactory<>("costoHora"));
        colTarifaFraccion.setCellValueFactory(new PropertyValueFactory<>("costoFraccion"));
        colTarifaGracia.setCellValueFactory(new PropertyValueFactory<>("minutosGracia"));
        colTarifaPerdido.setCellValueFactory(new PropertyValueFactory<>("costoBoletoPerdido"));
        colTarifaActivo.setCellValueFactory(new PropertyValueFactory<>("activo"));
        tblTarifas.setItems(listaTarifas);

        colUsrId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUsrNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colUsrUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colUsrRol.setCellValueFactory(new PropertyValueFactory<>("rol"));
        colUsrActivo.setCellValueFactory(new PropertyValueFactory<>("activo"));
        tblUsuarios.setItems(listaUsuarios);
    }

    /**
     * Recarga desde la base de datos el catálogo de tarifas y la lista de usuarios,
     * y refresca las gráficas del panel.
     */
    private void cargarDatos() {
        listaTarifas.setAll(tarifaDAO.findAll());
        listaUsuarios.setAll(usuarioDAO.findAll());
        actualizarGraficas();
    }

    /**
     * Actualiza las gráficas del panel: costo por hora de cada tarifa activa
     * (gráfica de barras) y número de usuarios por rol (gráfica de pastel).
     */
    private void actualizarGraficas() {
        // 1. Gráfica de Barras: Costo por hora de tarifas activas
        chartTarifas.getData().clear();
        XYChart.Series<String, Number> serieTarifas = new XYChart.Series<>();
        serieTarifas.setName("Tarifa por Hora");

        for (Tarifa t : listaTarifas) {
            if (t.isActivo()) {
                serieTarifas.getData().add(new XYChart.Data<>(t.getTipoVehiculo(), t.getCostoHora()));
            }
        }
        chartTarifas.getData().add(serieTarifas);

        // 2. Gráfica de Pastel: Conteo de usuarios por Rol
        Map<String, Integer> conteoRoles = new HashMap<>();
        for (Usuario u : listaUsuarios) {
            conteoRoles.put(u.getRol(), conteoRoles.getOrDefault(u.getRol(), 0) + 1);
        }

        ObservableList<PieChart.Data> datosPastel = FXCollections.observableArrayList();
        for (Map.Entry<String, Integer> entry : conteoRoles.entrySet()) {
            datosPastel.add(new PieChart.Data(entry.getKey() + " (" + entry.getValue() + ")", entry.getValue()));
        }
        chartUsuariosRol.setData(datosPastel);
    }

    // --- GESTIÓN DE TARIFAS (CU-05) ---

    /**
     * Valida los campos del formulario de tarifas y guarda una nueva tarifa
     * o actualiza la seleccionada en la tabla (CU-05).
     */
    @FXML
    private void handleGuardarTarifa() {
        try {
            String tipo = txtTipoVehiculo.getText().trim();
            double costoHora = Double.parseDouble(txtCostoHora.getText().trim());
            double costoFraccion = Double.parseDouble(txtCostoFraccion.getText().trim());
            int gracia = Integer.parseInt(txtMinutosGracia.getText().trim());
            double boletoPerdido = Double.parseDouble(txtBoletoPerdido.getText().trim());
            boolean activa = chkTarifaActiva.isSelected();

            if (tipo.isEmpty() || costoHora < 0 || costoFraccion < 0 || gracia < 0 || boletoPerdido < 0) {
                mostrarAlerta(Alert.AlertType.WARNING, "Datos Inválidos", "Verifique que los campos no estén vacíos ni tengan valores negativos.");
                return;
            }

            if (tarifaSeleccionada == null) {
                Tarifa nueva = new Tarifa(0L, tipo, costoHora, costoFraccion, gracia, boletoPerdido, activa);
                if (tarifaDAO.save(nueva)) {
                    lblEstado.setText("Nueva tarifa registrada: " + tipo);
                    mostrarAlerta(Alert.AlertType.INFORMATION, "Tarifa Creada", "La tarifa para " + tipo + " se guardó correctamente.");
                }
            } else {
                tarifaSeleccionada.setTipoVehiculo(tipo);
                tarifaSeleccionada.setCostoHora(costoHora);
                tarifaSeleccionada.setCostoFraccion(costoFraccion);
                tarifaSeleccionada.setMinutosGracia(gracia);
                tarifaSeleccionada.setCostoBoletoPerdido(boletoPerdido);
                tarifaSeleccionada.setActivo(activa);

                if (tarifaDAO.update(tarifaSeleccionada)) {
                    lblEstado.setText("Tarifa actualizada: " + tipo);
                    mostrarAlerta(Alert.AlertType.INFORMATION, "Tarifa Actualizada", "Los cambios en la tarifa de " + tipo + " ya están vigentes en caseta.");
                }
            }

            limpiarFormularioTarifa();
            cargarDatos();

        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Formato Numérico Incorrecto",
                    "Los campos de costos y minutos deben contener números válidos.");
        }
    }

    /**
     * Elimina la tarifa seleccionada de la base de datos previa confirmación del administrador.
     * Si existen restricciones de integridad referencial, sugiere desactivar la tarifa.
     */
    @FXML
    private void handleEliminarTarifa() {
        if (tarifaSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección Requerida",
                    "Seleccione una tarifa de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación de Tarifa");
        confirmacion.setHeaderText("¿Eliminar permanentemente la tarifa '" + tarifaSeleccionada.getTipoVehiculo() + "'?");
        confirmacion.setContentText("Costo por hora: $" + String.format("%.2f", tarifaSeleccionada.getCostoHora()) +
                "\nEsta acción no se puede deshacer.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            if (tarifaDAO.delete(tarifaSeleccionada.getId())) {
                lblEstado.setText("Tarifa eliminada: " + tarifaSeleccionada.getTipoVehiculo());
                mostrarAlerta(Alert.AlertType.INFORMATION, "Tarifa Eliminada",
                        "La tarifa fue eliminada correctamente del catálogo.");
                limpiarFormularioTarifa();
                cargarDatos();
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "No se puede eliminar",
                        "No fue posible eliminar esta tarifa porque está vinculada a registros históricos.\n\n" +
                                "Desmarca la casilla 'Tarifa Vigente / Activa' y presiona Guardar para ocultarla en caseta.");
            }
        }
    }

    /**
     * Limpia el formulario de tarifas y deselecciona la fila activa de la tabla.
     */
    @FXML
    private void limpiarFormularioTarifa() {
        tarifaSeleccionada = null;
        txtTipoVehiculo.clear();
        txtCostoHora.clear();
        txtCostoFraccion.clear();
        txtMinutosGracia.clear();
        txtBoletoPerdido.clear();
        chkTarifaActiva.setSelected(true);
        tblTarifas.getSelectionModel().clearSelection();
    }

    // --- GESTIÓN DE USUARIOS (RNF-02) ---

    /**
     * Valida los campos del formulario de usuarios y registra una cuenta nueva
     * o actualiza la seleccionada. La contraseña se cifra con SHA-1 antes de
     * persistirse (RNF-02).
     */
    @FXML
    private void handleGuardarUsuario() {
        String nombre = txtNombreUsuario.getText().trim();
        String username = txtUsername.getText().trim();
        String passwordPlano = txtPasswordUsuario.getText().trim();
        String rol = cmbRolUsuario.getValue();
        boolean activo = chkUsuarioActivo.isSelected();

        if (nombre.isEmpty() || username.isEmpty() || rol == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos Obligatorios", "Complete nombre, usuario y rol.");
            return;
        }

        if (usuarioSeleccionado == null) {
            if (passwordPlano.isEmpty()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Contraseña Requerida", "Debe asignar una contraseña para el nuevo usuario.");
                return;
            }
            Usuario nuevo = new Usuario();
            nuevo.setNombre(nombre);
            nuevo.setUsername(username);
            nuevo.setPassword(passwordPlano); // UsuarioDAOImpl.save() aplicará HashUtil.sha1()
            nuevo.setRol(rol);
            nuevo.setActivo(activo);

            if (usuarioDAO.save(nuevo)) {
                lblEstado.setText("Usuario creado con cifrado SHA-1: " + username);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Usuario Registrado", "Cuenta creada exitosamente.");
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo registrar el usuario (verifique que el username no esté duplicado).");
            }
        } else {
            usuarioSeleccionado.setNombre(nombre);
            usuarioSeleccionado.setUsername(username);
            usuarioSeleccionado.setRol(rol);
            usuarioSeleccionado.setActivo(activo);

            // Solo recalcula el hash SHA-1 si el administrador escribió una nueva contraseña
            if (!passwordPlano.isEmpty()) {
                usuarioSeleccionado.setPassword(HashUtil.sha1(passwordPlano));
            }

            if (usuarioDAO.update(usuarioSeleccionado)) {
                lblEstado.setText("Usuario actualizado: " + username);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Usuario Actualizado", "Los datos de la cuenta se actualizaron.");
            }
        }

        limpiarFormularioUsuario();
        cargarDatos();
    }

    /**
     * Elimina la cuenta del usuario seleccionado en la tabla, protegiendo la sesión
     * activa del administrador y la integridad referencial con el historial de tickets.
     */
    @FXML
    private void handleEliminarUsuario() {
        if (usuarioSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección Requerida",
                    "Seleccione un usuario de la tabla para eliminar.");
            return;
        }

        // 1. Evitar que el administrador en sesión borre su propia cuenta
        if (adminActual != null && usuarioSeleccionado.getId().equals(adminActual.getId())) {
            mostrarAlerta(Alert.AlertType.ERROR, "Operación No Permitida",
                    "No puedes eliminar tu propia cuenta mientras tienes la sesión iniciada.");
            return;
        }

        // 2. Solicitar confirmación explícita
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación de Usuario");
        confirmacion.setHeaderText("¿Eliminar permanentemente al usuario '" + usuarioSeleccionado.getUsername() + "'?");
        confirmacion.setContentText("Nombre: " + usuarioSeleccionado.getNombre() +
                "\nRol: " + usuarioSeleccionado.getRol() +
                "\n\nEsta acción no se puede deshacer.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            if (usuarioDAO.delete(usuarioSeleccionado.getId())) {
                lblEstado.setText("Usuario eliminado: " + usuarioSeleccionado.getUsername());
                mostrarAlerta(Alert.AlertType.INFORMATION, "Usuario Eliminado",
                        "La cuenta fue eliminada correctamente.");
                limpiarFormularioUsuario();
                cargarDatos();
            } else {
                // Si MySQL bloquea el DELETE por llave foránea en la tabla 'tickets'
                mostrarAlerta(Alert.AlertType.ERROR, "No se puede eliminar",
                        "Este usuario tiene tickets asociados en el historial del estacionamiento.\n\n" +
                                "Para revocar su acceso sin perder auditoría, desmarca la casilla 'Usuario Habilitado' y presiona Guardar.");
            }
        }
    }

    /**
     * Limpia el formulario de usuarios y deselecciona la fila activa de la tabla.
     */
    @FXML
    private void limpiarFormularioUsuario() {
        usuarioSeleccionado = null;
        txtNombreUsuario.clear();
        txtUsername.clear();
        txtPasswordUsuario.clear();
        cmbRolUsuario.getSelectionModel().select("OPERADOR");
        chkUsuarioActivo.setSelected(true);
        tblUsuarios.getSelectionModel().clearSelection();
    }

    // --- NAVEGACIÓN ---

    /**
     * Abre el módulo de caseta en modo administrador, conservando la sesión
     * del usuario actual.
     */
    @FXML
    private void handleAbrirCaseta() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/caseta_view.fxml"));
            Parent root = loader.load();
            CasetaController controller = loader.getController();
            controller.setUsuarioActual(adminActual);

            Stage stage = (Stage) lblAdminActivo.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Sistema de Estacionamiento - Módulo de Caseta (Modo Admin)");
            stage.centerOnScreen();
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo abrir la vista de caseta: " + e.getMessage());
        }
    }

    /**
     * Cierra la sesión del administrador y regresa a la pantalla de login.
     */
    @FXML
    private void handleCerrarSesion() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/login_view.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) lblAdminActivo.getScene().getWindow();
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