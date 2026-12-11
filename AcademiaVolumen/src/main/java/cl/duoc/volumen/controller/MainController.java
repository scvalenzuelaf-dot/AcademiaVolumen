package cl.duoc.volumen.controller;

import cl.duoc.volumen.dao.AlumnoDAO;
import cl.duoc.volumen.dao.AlumnoDAOImpl;
import cl.duoc.volumen.dao.CursoDAO;
import cl.duoc.volumen.dao.CursoDAOImpl;
import cl.duoc.volumen.dao.PersistenciaException;
import cl.duoc.volumen.model.Alumno;
import cl.duoc.volumen.model.CursoAcustica;
import cl.duoc.volumen.model.CursoBajo;
import cl.duoc.volumen.model.CursoElectrica;
import cl.duoc.volumen.model.CursoMusica;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Controlador de la ventana principal: formulario unificado, tabla y área de mensajes.
 */
public class MainController {

    private final AlumnoDAO alumnoDao = new AlumnoDAOImpl();
    private final CursoDAO cursoDao = new CursoDAOImpl();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtRutAlumno;
    @FXML private TextField txtNombreAlumno;
    @FXML private TextField txtTelefonoAlumno;
    @FXML private ComboBox<String> cbNivel;
    @FXML private ComboBox<Integer> cbDuracion;
    @FXML private ComboBox<String> cbEstado;

    @FXML private ComboBox<String> cbEstiloAcustica;
    @FXML private ComboBox<Integer> cbCuerdasAcustica;

    @FXML private ComboBox<String> cbGeneroElectrica;
    @FXML private ComboBox<String> cbModalidadElectrica;

    @FXML private ComboBox<String> cbTecnicaBajo;
    @FXML private ComboBox<Integer> cbCuerdasBajo;

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<CursoMusica> tabla;
    @FXML private TableColumn<CursoMusica, Integer> colId;
    @FXML private TableColumn<CursoMusica, String> colTipo;
    @FXML private TableColumn<CursoMusica, String> colCodigo;
    @FXML private TableColumn<CursoMusica, String> colAlumno;
    @FXML private TableColumn<CursoMusica, String> colNivel;
    @FXML private TableColumn<CursoMusica, Integer> colDuracion;
    @FXML private TableColumn<CursoMusica, String> colEstado;
    @FXML private TableColumn<CursoMusica, String> colApto;
    @FXML private TableColumn<CursoMusica, String> colMensualidad;

    @FXML private Label lblMensaje;

    private CursoMusica enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(
                CursoAcustica.TIPO, CursoElectrica.TIPO, CursoBajo.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        cbNivel.setItems(FXCollections.observableArrayList(CursoMusica.NIVELES_VALIDOS));
        cbDuracion.setItems(FXCollections.observableArrayList(CursoMusica.DURACIONES_VALIDAS));
        cbEstado.setItems(FXCollections.observableArrayList(CursoMusica.ESTADOS_VALIDOS));

        cbEstiloAcustica.setItems(FXCollections.observableArrayList(CursoAcustica.ESTILOS_VALIDOS));
        cbCuerdasAcustica.setItems(FXCollections.observableArrayList(CursoAcustica.CUERDAS_VALIDAS));

        cbGeneroElectrica.setItems(FXCollections.observableArrayList(CursoElectrica.GENEROS_VALIDOS));
        cbModalidadElectrica.setItems(FXCollections.observableArrayList(CursoElectrica.MODALIDADES_VALIDAS));

        cbTecnicaBajo.setItems(FXCollections.observableArrayList(CursoBajo.TECNICAS_VALIDAS));
        cbCuerdasBajo.setItems(FXCollections.observableArrayList(CursoBajo.CUERDAS_VALIDAS));

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colAlumno.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAlumno().toString()));
        colNivel.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNivel()));
        colDuracion.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDuracionMinutos()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colApto.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().esAptoMuestra() ? "Apto" : "No apto"));
        colMensualidad.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularMensualidad())));

        tabla.setPlaceholder(new Label("No hay cursos para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    // acciones

    @FXML
    private void onRegistrar() {
        CursoMusica curso;
        try {
            curso = crearDesdeFormulario();
            validarReglasNegocio(curso);
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            guardarOActualizarAlumno(curso.getAlumno());

            if (enEdicion == null) {
                cursoDao.insertar(curso);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(curso) + " registrado correctamente.");
            } else {
                curso.setId(enEdicion.getId());
                cursoDao.actualizar(curso);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(curso) + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        CursoMusica seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un curso de la tabla para editar.");
            return;
        }
        enEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionado.getCodigo());
        txtCodigo.setDisable(true);

        txtRutAlumno.setText(seleccionado.getAlumno().getRut());
        txtRutAlumno.setDisable(true);
        txtNombreAlumno.setText(seleccionado.getAlumno().getNombreCompleto());
        txtTelefonoAlumno.setText(seleccionado.getAlumno().getTelefono());

        cbNivel.setValue(seleccionado.getNivel());
        cbDuracion.setValue(seleccionado.getDuracionMinutos());
        cbEstado.setValue(seleccionado.getEstado());

        if (seleccionado instanceof CursoAcustica acustica) {
            cbEstiloAcustica.setValue(acustica.getEstiloMusical());
            cbCuerdasAcustica.setValue(acustica.getTipoGuitarraCuerdas());
        } else if (seleccionado instanceof CursoElectrica electrica) {
            cbGeneroElectrica.setValue(electrica.getGeneroEnfoque());
            cbModalidadElectrica.setValue(electrica.getModalidadClase());
        } else if (seleccionado instanceof CursoBajo bajo) {
            cbTecnicaBajo.setValue(bajo.getTecnicaPrincipal());
            cbCuerdasBajo.setValue(bajo.getCantidadCuerdas());
        }

        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        mostrarInfo("Editando " + describir(seleccionado) + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        CursoMusica seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un curso de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el curso " + describir(seleccionado) + "?");
        confirmacion.setContentText("Esta acción eliminará el registro de la base de datos.");
        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isEmpty() || resultado.get() != ButtonType.OK) {
            return;
        }

        try {
            cursoDao.eliminar(seleccionado.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    //  apoyo

    private void guardarOActualizarAlumno(Alumno alumno) throws PersistenciaException {
        boolean existe = alumnoDao.obtenerTodos().stream()
                .anyMatch(a -> a.getRut().equals(alumno.getRut()));
        if (existe) {
            alumnoDao.actualizar(alumno);
        } else {
            alumnoDao.insertar(alumno);
        }
    }

    private void cargarTabla() {
        try {
            tabla.setItems(FXCollections.observableArrayList(cursoDao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private CursoMusica crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona la modalidad del curso.");
        }
        String codigo = txtCodigo.getText();
        Alumno alumno = new Alumno(
                txtRutAlumno.getText(),
                txtNombreAlumno.getText(),
                txtTelefonoAlumno.getText()
        );
        String nivel = cbNivel.getValue();
        Integer duracion = cbDuracion.getValue();
        if (duracion == null) {
            throw new IllegalArgumentException("Selecciona la duración de la clase semanal.");
        }
        String estado = cbEstado.getValue();

        if (CursoAcustica.TIPO.equals(tipo)) {
            Integer cuerdas = cbCuerdasAcustica.getValue();
            if (cuerdas == null) {
                throw new IllegalArgumentException("Selecciona las cuerdas de la guitarra acústica.");
            }
            return new CursoAcustica(codigo, alumno, nivel, duracion, estado,
                    cbEstiloAcustica.getValue(), cuerdas);
        }
        if (CursoElectrica.TIPO.equals(tipo)) {
            return new CursoElectrica(codigo, alumno, nivel, duracion, estado,
                    cbGeneroElectrica.getValue(), cbModalidadElectrica.getValue());
        }
        Integer cuerdasBajo = cbCuerdasBajo.getValue();
        if (cuerdasBajo == null) {
            throw new IllegalArgumentException("Selecciona las cuerdas del bajo eléctrico.");
        }
        return new CursoBajo(codigo, alumno, nivel, duracion, estado,
                cbTecnicaBajo.getValue(), cuerdasBajo);
    }

    private void validarReglasNegocio(CursoMusica curso) {
        List<CursoMusica> existentes = tabla.getItems();

        String prefijoEsperado = switch (curso.getTipo()) {
            case CursoAcustica.TIPO -> "AC";
            case CursoElectrica.TIPO -> "EL";
            default -> "BA";
        };
        if (!curso.getCodigo().startsWith(prefijoEsperado)) {
            throw new IllegalArgumentException("El código para " + curso.getTipo()
                    + " debe comenzar con '" + prefijoEsperado + "' (ej: " + prefijoEsperado + "1024).");
        }

        if (enEdicion != null) {
            int indiceAnterior = CursoMusica.ESTADOS_VALIDOS.indexOf(enEdicion.getEstado());
            int indiceNuevo = CursoMusica.ESTADOS_VALIDOS.indexOf(curso.getEstado());
            if (indiceNuevo < indiceAnterior) {
                throw new IllegalArgumentException("No se puede retroceder el estado de '"
                        + enEdicion.getEstado() + "' a '" + curso.getEstado() + "'.");
            }
        }

        // R2: Máximo 3 cursos por alumno
        long cursosAlumno = existentes.stream()
                .filter(c -> enEdicion == null || c.getId() != enEdicion.getId())
                .filter(c -> c.getAlumno().getRut().equals(curso.getAlumno().getRut()))
                .count();
        if (cursosAlumno >= 3) {
            throw new IllegalArgumentException("El alumno " + curso.getAlumno().getNombreCompleto()
                    + " ya alcanzó el máximo de 3 cursos inscritos.");
        }

        // R3: Cupos máximos no finalizados por modalidad (12 Acústica, 10 Eléctrica, 6 Bajo)
        if (!"Finalizado".equals(curso.getEstado())) {
            int cupoMaximo = switch (curso.getTipo()) {
                case CursoAcustica.TIPO -> 12;
                case CursoElectrica.TIPO -> 10;
                default -> 6;
            };
            long activosModalidad = existentes.stream()
                    .filter(c -> enEdicion == null || c.getId() != enEdicion.getId())
                    .filter(c -> c.getTipo().equals(curso.getTipo()))
                    .filter(c -> !"Finalizado".equals(c.getEstado()))
                    .count();
            if (activosModalidad >= cupoMaximo) {
                throw new IllegalArgumentException("Cupo completo: ya existen " + cupoMaximo
                        + " cursos no finalizados de " + curso.getTipo() + ".");
            }
        }
    }

    private void actualizarCamposPorTipo() {
        String seleccionado = cbTipo.getValue();
        boolean esAcustica = CursoAcustica.TIPO.equals(seleccionado);
        boolean esElectrica = CursoElectrica.TIPO.equals(seleccionado);
        boolean esBajo = CursoBajo.TIPO.equals(seleccionado);

        cbEstiloAcustica.setDisable(!esAcustica);
        cbCuerdasAcustica.setDisable(!esAcustica);

        cbGeneroElectrica.setDisable(!esElectrica);
        cbModalidadElectrica.setDisable(!esElectrica);

        cbTecnicaBajo.setDisable(!esBajo);
        cbCuerdasBajo.setDisable(!esBajo);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.setDisable(false);
        txtCodigo.clear();
        txtRutAlumno.setDisable(false);
        txtRutAlumno.clear();
        txtNombreAlumno.clear();
        txtTelefonoAlumno.clear();
        cbNivel.setValue(null);
        cbDuracion.setValue(null);
        cbEstado.setValue("Inscrito");

        cbEstiloAcustica.setValue(null);
        cbCuerdasAcustica.setValue(null);
        cbGeneroElectrica.setValue(null);
        cbModalidadElectrica.setValue(null);
        cbTecnicaBajo.setValue(null);
        cbCuerdasBajo.setValue(null);

        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(CursoMusica curso) {
        return curso.getCodigo() + " (" + curso.getTipo() + ")";
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}