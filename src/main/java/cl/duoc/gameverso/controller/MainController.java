package cl.duoc.gameverso.controller;

import cl.duoc.gameverso.dao.PersitenciaException;
import cl.duoc.gameverso.dao.VideoJuegoDAOImpl;
import cl.duoc.gameverso.model.JuegoDeColeccion;
import cl.duoc.gameverso.model.JuegoDigital;
import cl.duoc.gameverso.model.JuegoFisico;
import cl.duoc.gameverso.model.VideoJuego;
import cl.duoc.gameverso.repository.VideoJuegoRepository;
import cl.duoc.gameverso.util.EstiloPlataforma;
import cl.duoc.gameverso.util.Tema;

import javafx.application.Platform;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.MenuBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<VideoJuego> tblJuegos;
    @FXML private TableColumn<VideoJuego, String> colCodigo;
    @FXML private TableColumn<VideoJuego, String> colNombre;
    @FXML private TableColumn<VideoJuego, String> colTipo;
    @FXML private TableColumn<VideoJuego, String> colCliente;
    @FXML private TableColumn<VideoJuego, String> colEstado;
    @FXML private TableColumn<VideoJuego, String> colPlataforma;
    @FXML private TableColumn<VideoJuego, String> colDetalle;
    @FXML private TableColumn<VideoJuego, Integer> colPrecio;
    @FXML private TableColumn<VideoJuego, Integer> colPrecioFinal;

    @FXML private MenuBar menuBar;
    @FXML private HBox barraBusqueda;
    @FXML private Label lblBuscar;
    @FXML private Label lblMensaje;

    private final VideoJuegoRepository repository =
            new VideoJuegoRepository(new VideoJuegoDAOImpl());

    private final ObservableList<VideoJuego> datos = FXCollections.observableArrayList();
    private FilteredList<VideoJuego> filtrados;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCliente.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getCliente().getNombre()));
        colEstado.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getEstado()));
        colPlataforma.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getPlataforma().getNombre()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(detalleDe(c.getValue())));
        colPrecio.setCellValueFactory(c ->
                new SimpleIntegerProperty(c.getValue().getPrecio()).asObject());
        colPrecioFinal.setCellValueFactory(c ->
                new SimpleIntegerProperty(c.getValue().calcularPrecioFinal()).asObject());

        tblJuegos.setPlaceholder(new Label("No hay videojuegos para mostrar."));

        filtrados = new FilteredList<>(datos, juego -> true);
        tblJuegos.setItems(filtrados);

        txtBuscar.textProperty().addListener((obs, anterior, actual) -> filtrar(actual));

        tblJuegos.setRowFactory(tabla -> {
            TableRow<VideoJuego> fila = new TableRow<>() {
                @Override
                protected void updateItem(VideoJuego juego, boolean vacia) {
                    super.updateItem(juego, vacia);
                    actualizarColorFila(this);
                }
            };

            fila.selectedProperty().addListener((obs, anterior, actual) ->
                    actualizarColorFila(fila));
            fila.hoverProperty().addListener((obs, anterior, actual) ->
                    actualizarColorFila(fila));

            fila.setOnMouseClicked(evento -> {
                if (evento.getClickCount() == 2 && !fila.isEmpty()) {
                    abrirDetalleDe(fila.getItem());
                }
            });
            return fila;
        });

        cargarDatos();

        Platform.runLater(this::aplicarTema);
    }

    private void aplicarTema() {
        if (tblJuegos.getScene() == null) {
            return;
        }

        Parent raiz = tblJuegos.getScene().getRoot();
        if (raiz instanceof Region region) {
            Tema.aplicarFondoVentana(region);
        }

        Tema.aplicarMenu(menuBar);
        Tema.aplicarBarraBusqueda(barraBusqueda, lblBuscar);
        Tema.aplicarTabla(tblJuegos);
        Tema.aplicarBotones(raiz);
        Tema.aplicarCamposTexto(raiz);
        Tema.aplicarEtiquetaMensaje(lblMensaje);
    }

    private void actualizarColorFila(TableRow<VideoJuego> fila) {
        VideoJuego juego = fila.getItem();
        if (juego == null) {
            fila.setBackground(null);
            return;
        }

        Color color = EstiloPlataforma.colorDe(juego.getPlataforma());
        if (color == null) {
            fila.setBackground(null);
            return;
        }

        if (fila.isSelected()) {
            color = EstiloPlataforma.colorSeleccionado(color);
        } else if (fila.isHover()) {
            color = EstiloPlataforma.colorHover(color);
        }

        fila.setBackground(Tema.fondo(color));
    }

    private void cargarDatos() {
        try {
            repository.cargar();
            datos.setAll(repository.obtenerTodos());
            mostrarMensaje("Se cargaron " + datos.size() + " videojuegos.");
        } catch (PersitenciaException e) {
            mostrarError("No se pudieron cargar los videojuegos: " + e.getMessage());
        }
    }

    private void filtrar(String texto) {
        String busqueda = texto == null ? "" : texto.trim().toLowerCase();
        filtrados.setPredicate(juego -> busqueda.isEmpty()
                || juego.getNombre().toLowerCase().contains(busqueda)
                || juego.getCodigo().toLowerCase().contains(busqueda)
                || juego.getTipo().toLowerCase().contains(busqueda)
                || juego.getPlataforma().getNombre().toLowerCase().contains(busqueda)
                || juego.getCliente().getNombre().toLowerCase().contains(busqueda)
                || juego.getCliente().getRut().toLowerCase().contains(busqueda));
    }

    private String detalleDe(VideoJuego juego) {
        if (juego instanceof JuegoFisico) {
            JuegoFisico fisico = (JuegoFisico) juego;
            return "Condición: " + fisico.getCondicion() + " · Idioma: " + fisico.getIdioma();
        }
        if (juego instanceof JuegoDigital) {
            JuegoDigital digital = (JuegoDigital) juego;
            return digital.getTamannoDescarga() + " GB · " + digital.getTiendaDigital();
        }
        JuegoDeColeccion coleccion = (JuegoDeColeccion) juego;
        return coleccion.getExtra() + (coleccion.isReservado() ? " (reservado)" : "");
    }

    @FXML
    public void agregar() {
        abrirFormulario(null);
    }

    @FXML
    public void editar() {
        VideoJuego seleccionado = tblJuegos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un videojuego de la tabla para editarlo.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    private void abrirFormulario(VideoJuego juego) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/gameverso/view/FormularioView.fxml"));
            Parent root = loader.load();
            Tema.aplicarVentanaSecundaria(root);

            FormularioController controller = loader.getController();
            controller.configurar(repository);
            if (juego != null) {
                controller.configurarEdicion(juego);
            }

            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setTitle(juego == null ? "Nuevo videojuego" : "Editar videojuego");
            ventana.setScene(new Scene(root));
            ventana.showAndWait();

            if (controller.isGuardado()) {
                cargarDatos();
                mostrarMensaje(juego == null
                        ? "Videojuego agregado correctamente."
                        : "Videojuego actualizado correctamente.");
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana del formulario.");
        } catch (PersitenciaException e) {
            mostrarError("No se pudieron cargar los datos del formulario: " + e.getMessage());
        }
    }

    @FXML
    public void eliminar() {
        VideoJuego seleccionado = tblJuegos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un videojuego de la tabla para eliminarlo.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar videojuego");
        confirmacion.setHeaderText("¿Eliminar " + seleccionado.getNombre() + "?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            repository.eliminar(seleccionado.getId());
            cargarDatos();
            mostrarMensaje("Videojuego eliminado correctamente.");
        } catch (PersitenciaException e) {
            mostrarError("No se pudo eliminar el videojuego: " + e.getMessage());
        }
    }

    @FXML
    public void abrirDetalle() {
        VideoJuego seleccionado = tblJuegos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un videojuego para ver su detalle.");
            return;
        }
        abrirDetalleDe(seleccionado);
    }

    @FXML
    public void abrirAcercaDe() {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Acerca de VideoGameStore");
        alerta.setHeaderText("VideoGameStore - Tienda de videojuegos");
        alerta.setContentText("Proyecto de Desarrollo de Software (DSY1102)\n"
                + "Gestión de juegos físicos, digitales y de colección, con sus clientes.");
        alerta.showAndWait();
    }

    @FXML
    public void salir() {
        Stage ventana = (Stage) tblJuegos.getScene().getWindow();
        ventana.close();
    }

    private void abrirDetalleDe(VideoJuego juego) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/gameverso/view/DetalleView.fxml"));
            Parent root = loader.load();
            Tema.aplicarVentanaSecundaria(root);

            DetalleController controller = loader.getController();
            controller.mostrar(juego);

            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setTitle("Detalle del videojuego");
            ventana.setScene(new Scene(root));
            ventana.showAndWait();
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana de detalle.");
        }
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setTextFill(Tema.BLANCO);
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setTextFill(Tema.ERROR);
        lblMensaje.setText(mensaje);
    }
}
