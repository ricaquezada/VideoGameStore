package cl.duoc.gameverso.controller;

import cl.duoc.gameverso.dao.PersitenciaException;
import cl.duoc.gameverso.dao.VideoJuegoDAOImpl;
import cl.duoc.gameverso.model.Cliente;
import cl.duoc.gameverso.model.JuegoDeColeccion;
import cl.duoc.gameverso.model.JuegoDigital;
import cl.duoc.gameverso.model.JuegoFisico;
import cl.duoc.gameverso.model.Plataforma;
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
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.MenuBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<VideoJuego> tblJuegos;
    @FXML private TableColumn<VideoJuego, String> colCodigo;
    @FXML private TableColumn<VideoJuego, String> colNombre;
    @FXML private TableColumn<VideoJuego, String> colTipo;
    @FXML private TableColumn<VideoJuego, String> colCliente;
    @FXML private TableColumn<VideoJuego, String> colPlataforma;
    @FXML private TableColumn<VideoJuego, String> colDetalle;
    @FXML private TableColumn<VideoJuego, Integer> colPrecio;
    @FXML private TableColumn<VideoJuego, Integer> colPrecioFinal;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtPrecio;
    @FXML private ComboBox<Plataforma> cmbPlataforma;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtDetalle;
    @FXML private Label lblDetalle;
    @FXML private CheckBox chkReservado;

    @FXML private MenuBar menuBar;
    @FXML private HBox barraBusqueda;
    @FXML private VBox panelFormulario;
    @FXML private Label lblBuscar;
    @FXML private Label lblTituloFormulario;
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

        cmbTipo.setItems(FXCollections.observableArrayList("Fisico", "Digital", "Coleccionista"));
        cmbTipo.valueProperty().addListener((obs, anterior, actual) ->
                actualizarEtiquetaDetalle(actual));

        cmbPlataforma.valueProperty().addListener((obs, anterior, actual) ->
                Tema.aplicarColorCombo(cmbPlataforma, EstiloPlataforma.colorDe(actual)));

        tblJuegos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) {
                mostrarEnFormulario(actual);
            }
        });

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

        actualizarEtiquetaDetalle(null);
        cargarPlataformas();
        cargarClientes();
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
        Tema.aplicarPanelFormulario(panelFormulario);
        Tema.aplicarTabla(tblJuegos);
        Tema.aplicarBotones(raiz);
        Tema.aplicarCamposTexto(raiz);
        Tema.aplicarCombos(raiz);
        Tema.aplicarEtiquetaMensaje(lblMensaje);
        Tema.aplicarColorCombo(cmbPlataforma, EstiloPlataforma.colorDe(cmbPlataforma.getValue()));

        lblTituloFormulario.setFont(Font.font("System", FontWeight.BOLD, 12));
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

    private void cargarPlataformas() {
        try {
            cmbPlataforma.setItems(FXCollections.observableArrayList(repository.obtenerPlataformas()));
        } catch (PersitenciaException e) {
            mostrarError("No se pudieron cargar las plataformas: " + e.getMessage());
        }
    }

    private void cargarClientes() {
        try {
            cmbCliente.setItems(FXCollections.observableArrayList(repository.obtenerClientes()));
        } catch (PersitenciaException e) {
            mostrarError("No se pudieron cargar los clientes: " + e.getMessage());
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
            return "Condición: " + ((JuegoFisico) juego).getCondicion();
        }
        if (juego instanceof JuegoDigital) {
            return ((JuegoDigital) juego).getTamannoDescarga() + " GB";
        }
        JuegoDeColeccion coleccion = (JuegoDeColeccion) juego;
        return coleccion.getExtra() + (coleccion.isReservado() ? " (reservado)" : "");
    }

    @FXML
    public void agregar() {
        try {
            VideoJuego juego = leerFormulario();
            repository.agregar(juego);
            cargarDatos();
            limpiar();
            mostrarMensaje("Videojuego agregado correctamente.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersitenciaException e) {
            mostrarError("No se pudo guardar el videojuego: " + e.getMessage());
        }
    }

    @FXML
    public void actualizar() {
        VideoJuego seleccionado = tblJuegos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un videojuego de la tabla para actualizarlo.");
            return;
        }
        try {
            VideoJuego juego = leerFormulario();
            juego.setId(seleccionado.getId());
            repository.actualizar(juego);
            cargarDatos();
            limpiar();
            mostrarMensaje("Videojuego actualizado correctamente.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersitenciaException e) {
            mostrarError("No se pudo actualizar el videojuego: " + e.getMessage());
        }
    }

    @FXML
    public void eliminar() {
        VideoJuego seleccionado = tblJuegos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un videojuego de la tabla para eliminarlo.");
            return;
        }
        try {
            repository.eliminar(seleccionado.getId());
            cargarDatos();
            limpiar();
            mostrarMensaje("Videojuego eliminado correctamente.");
        } catch (PersitenciaException e) {
            mostrarError("No se pudo eliminar el videojuego: " + e.getMessage());
        }
    }

    @FXML
    public void limpiar() {
        txtCodigo.clear();
        txtNombre.clear();
        txtPrecio.clear();
        txtDetalle.clear();
        cmbPlataforma.setValue(null);
        cmbCliente.setValue(null);
        cmbTipo.setValue(null);
        chkReservado.setSelected(false);
        tblJuegos.getSelectionModel().clearSelection();
        actualizarEtiquetaDetalle(null);
        txtCodigo.requestFocus();
    }

    @FXML
    public void nuevoCliente() {
        Cliente seleccionado = cmbCliente.getValue();

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/gameverso/view/ClienteView.fxml"));
            Parent root = loader.load();
            Tema.aplicarVentanaSecundaria(root);

            ClienteController controller = loader.getController();
            controller.configurar(repository);

            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setTitle("Nuevo cliente");
            ventana.setScene(new Scene(root));
            ventana.showAndWait();

            Cliente creado = controller.getClienteCreado();
            cargarClientes();

            if (creado != null) {
                seleccionarCliente(creado.getId());
                mostrarMensaje("Cliente registrado. Ya puedes asignarlo al videojuego.");
            } else if (seleccionado != null) {
                seleccionarCliente(seleccionado.getId());
            }

        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana de nuevo cliente.");
        }
    }

    private void seleccionarCliente(int id) {
        for (Cliente cliente : cmbCliente.getItems()) {
            if (cliente.getId() == id) {
                cmbCliente.setValue(cliente);
                return;
            }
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

    private VideoJuego leerFormulario() {
        String codigo = txtCodigo.getText();
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código es obligatorio.");
        }

        String nombre = txtNombre.getText();
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }

        int precio;
        try {
            precio = Integer.parseInt(txtPrecio.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El precio debe ser un número entero, por ejemplo 19990.");
        }

        Plataforma plataforma = cmbPlataforma.getValue();
        if (plataforma == null) {
            throw new IllegalArgumentException("Debes seleccionar una plataforma.");
        }

        Cliente cliente = cmbCliente.getValue();
        if (cliente == null) {
            throw new IllegalArgumentException("Debes seleccionar un cliente.");
        }

        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Debes seleccionar el tipo de juego.");
        }

        String detalle = txtDetalle.getText();
        if (detalle == null || detalle.isBlank()) {
            throw new IllegalArgumentException("Debes completar el campo " + lblDetalle.getText());
        }

        if (tipo.equals("Fisico")) {
            return new JuegoFisico(codigo, nombre, precio, plataforma, cliente, detalle);
        }
        if (tipo.equals("Digital")) {
            double tamano;
            try {
                tamano = Double.parseDouble(detalle.trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "El tamaño de descarga debe ser un número decimal, por ejemplo 45.5.");
            }
            return new JuegoDigital(codigo, nombre, precio, plataforma, cliente, tamano);
        }
        return new JuegoDeColeccion(codigo, nombre, precio, plataforma, cliente, detalle,
                chkReservado.isSelected());
    }

    private void mostrarEnFormulario(VideoJuego juego) {
        txtCodigo.setText(juego.getCodigo());
        txtNombre.setText(juego.getNombre());
        txtPrecio.setText(String.valueOf(juego.getPrecio()));
        cmbTipo.setValue(juego.getTipo());

        for (Plataforma plataforma : cmbPlataforma.getItems()) {
            if (plataforma.getId() == juego.getPlataforma().getId()) {
                cmbPlataforma.setValue(plataforma);
            }
        }

        for (Cliente cliente : cmbCliente.getItems()) {
            if (cliente.getId() == juego.getCliente().getId()) {
                cmbCliente.setValue(cliente);
            }
        }

        if (juego instanceof JuegoFisico) {
            txtDetalle.setText(((JuegoFisico) juego).getCondicion());
            chkReservado.setSelected(false);
        } else if (juego instanceof JuegoDigital) {
            txtDetalle.setText(String.valueOf(((JuegoDigital) juego).getTamannoDescarga()));
            chkReservado.setSelected(false);
        } else {
            JuegoDeColeccion coleccion = (JuegoDeColeccion) juego;
            txtDetalle.setText(coleccion.getExtra());
            chkReservado.setSelected(coleccion.isReservado());
        }
    }

    private void actualizarEtiquetaDetalle(String tipo) {
        boolean esColeccionista = "Coleccionista".equals(tipo);
        chkReservado.setDisable(!esColeccionista);
        if (!esColeccionista) {
            chkReservado.setSelected(false);
        }

        if ("Digital".equals(tipo)) {
            lblDetalle.setText("Tamaño (GB):");
            txtDetalle.setPromptText("Ej: 45.5");
        } else if (esColeccionista) {
            lblDetalle.setText("Extras:");
            txtDetalle.setPromptText("Ej: Figura, artbook y steelbook");
        } else {
            lblDetalle.setText("Condición:");
            txtDetalle.setPromptText("");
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
