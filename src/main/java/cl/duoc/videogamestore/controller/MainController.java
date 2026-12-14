package cl.duoc.videogamestore.controller;

import cl.duoc.videogamestore.dao.PersistenciaException;
import cl.duoc.videogamestore.dao.VideoJuegoDAOImpl;
import cl.duoc.videogamestore.model.JuegoDeColeccion;
import cl.duoc.videogamestore.model.JuegoDigital;
import cl.duoc.videogamestore.model.JuegoFisico;
import cl.duoc.videogamestore.model.VideoJuego;
import cl.duoc.videogamestore.repository.VideoJuegoRepository;
import cl.duoc.videogamestore.util.EstiloPlataforma;
import cl.duoc.videogamestore.util.Formato;
import cl.duoc.videogamestore.util.Tema;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.MenuBar;
import javafx.scene.control.TableCell;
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
    @FXML private TableColumn<VideoJuego, String> colPrecio;
    @FXML private TableColumn<VideoJuego, String> colPrecioFinal;

    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;
    @FXML private Label lblMensaje;
    @FXML private MenuBar menuBar;
    @FXML private HBox barraBusqueda;
    @FXML private Label lblBuscar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnDetalle;

    private static final int UNIDADES_POR_JUEGO = 1;

    private final VideoJuegoRepository repository = new VideoJuegoRepository(new VideoJuegoDAOImpl());

    private final ObservableList<VideoJuego> datos = FXCollections.observableArrayList();
    private FilteredList<VideoJuego> filtrados;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombre()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colPlataforma.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPlataforma().getNombre()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(detalleDe(c.getValue())));
        colPrecio.setCellValueFactory(c ->
                new SimpleStringProperty(Formato.pesos(c.getValue().getPrecio())));
        colPrecioFinal.setCellValueFactory(c ->
                new SimpleStringProperty(Formato.pesos(c.getValue().calcularPrecioFinal())));

        colEstado.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(String estado, boolean vacia) {
                super.updateItem(estado, vacia);
                pintarEstado(estado, vacia);
            }

            @Override
            public void updateIndex(int indice) {
                super.updateIndex(indice);
                if (indice < 0) {
                    pintarEstado(null, true);
                }
            }

            private void pintarEstado(String estado, boolean vacia) {
                TableRow<VideoJuego> fila = getTableRow();
                if (vacia || estado == null || fila == null || fila.getItem() == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText(estado);
                setStyle("-fx-background-color: " + colorEstado(estado)
                        + "; -fx-background-radius: 8; -fx-padding: 2 8;"
                        + " -fx-font-weight: bold; -fx-text-fill: #1B1B1B;"
                        + " -fx-alignment: CENTER;");
            }
        });

        tblJuegos.setPlaceholder(new Label("No hay videojuegos para mostrar."));

        filtrados = new FilteredList<>(datos, juego -> true);
        tblJuegos.setItems(filtrados);

        btnEditar.disableProperty().bind(
                tblJuegos.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(
                tblJuegos.getSelectionModel().selectedItemProperty().isNull());
        btnDetalle.disableProperty().bind(
                tblJuegos.getSelectionModel().selectedItemProperty().isNull());

        cmbFiltroTipo.setItems(FXCollections.observableArrayList(
                "Todos", "Fisico", "Digital", "Coleccionista"));
        cmbFiltroTipo.setValue("Todos");
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltros());
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltros());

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
        Tema.aplicarCombos(raiz);
        Tema.aplicarEtiquetaMensaje(lblMensaje);
    }

    private void actualizarColorFila(TableRow<VideoJuego> fila) {
        VideoJuego juego = fila.getItem();
        Color color = juego == null ? null : EstiloPlataforma.colorDe(juego.getPlataforma());
        if (color == null) {
            fila.setBackground(null);
            fila.setBorder(null);
            return;
        }

        fila.setBackground(Tema.fondo(color));
        fila.setBorder(fila.isSelected() ? Tema.borde(Tema.AZUL, 0, 2) : null);
    }

    private void cargarDatos() {
        try {
            repository.cargar();
            datos.setAll(repository.obtenerTodos());
            actualizarIndicadores();
            mostrarMensaje("Se cargaron " + datos.size() + " videojuegos.");
        } catch (PersistenciaException e) {
            mostrarError("No se pudieron cargar los videojuegos: " + e.getMessage());
        }
    }

    private void actualizarIndicadores() {
        int suma = 0;
        for (VideoJuego juego : datos) {
            suma += juego.calcularPrecioFinal(UNIDADES_POR_JUEGO);
        }
        lblCantidad.setText("Videojuegos: " + datos.size());
        lblTotal.setText("Valor total: " + Formato.pesos(suma));
    }

    private void aplicarFiltros() {
        String busqueda = txtBuscar.getText() == null
                ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipo = cmbFiltroTipo.getValue();

        filtrados.setPredicate(juego -> {
            boolean coincideTipo = tipo == null
                    || "Todos".equals(tipo)
                    || juego.getTipo().equals(tipo);
            if (!coincideTipo) {
                return false;
            }

            if (busqueda.isEmpty()) {
                return true;
            }

            return juego.getNombre().toLowerCase().contains(busqueda)
                    || juego.getCodigo().toLowerCase().contains(busqueda)
                    || juego.getTipo().toLowerCase().contains(busqueda)
                    || juego.getPlataforma().getNombre().toLowerCase().contains(busqueda)
                    || juego.getCliente().getNombre().toLowerCase().contains(busqueda)
                    || juego.getCliente().getRut().toLowerCase().contains(busqueda);
        });
    }

    private String colorEstado(String estado) {
        if (VideoJuego.estado_inicial.equals(estado)) {
            return "#F6E3A7";
        }
        if ("Disponible".equals(estado)) {
            return "#9FDBA0";
        }
        return "#F6A7A2";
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
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/videogamestore/view/FormularioView.fxml"));
            Parent root = loader.load();

            FormularioController controller = loader.getController();
            controller.configurar(repository);
            if (juego != null) {
                controller.configurarEdicion(juego);
            }

            Tema.aplicarVentanaSecundaria(root);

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
        } catch (PersistenciaException e) {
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
        } catch (PersistenciaException e) {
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
                    getClass().getResource("/cl/duoc/videogamestore/view/DetalleView.fxml"));
            Parent root = loader.load();

            DetalleController controller = loader.getController();
            controller.mostrar(juego);

            Tema.aplicarVentanaSecundaria(root);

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
