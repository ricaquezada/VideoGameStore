package cl.duoc.gameverso.controller;

import cl.duoc.gameverso.dao.PersitenciaException;
import cl.duoc.gameverso.model.Cliente;
import cl.duoc.gameverso.model.JuegoDeColeccion;
import cl.duoc.gameverso.model.JuegoDigital;
import cl.duoc.gameverso.model.JuegoFisico;
import cl.duoc.gameverso.model.Plataforma;
import cl.duoc.gameverso.model.VideoJuego;
import cl.duoc.gameverso.repository.VideoJuegoRepository;
import cl.duoc.gameverso.util.EstiloPlataforma;
import cl.duoc.gameverso.util.Tema;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Formulario de registro y edición de videojuegos. Se abre como vista
 * secundaria desde la vista principal.
 */
public class FormularioController {

    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtPrecio;
    @FXML private ComboBox<Plataforma> cmbPlataforma;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private ComboBox<String> cmbCondicion;
    @FXML private TextField txtDetalle;
    @FXML private Label lblDetalle;
    @FXML private Label lblDetalle2;
    @FXML private ComboBox<String> cmbDetalle2;
    @FXML private CheckBox chkReservado;
    @FXML private Label lblMensajeFormulario;

    private VideoJuegoRepository repository;
    private VideoJuego juegoEditado;
    private boolean guardado;

    @FXML
    public void initialize() {
        lblTituloFormulario.setFont(Font.font("System", FontWeight.BOLD, 14));

        cmbTipo.setItems(FXCollections.observableArrayList("Fisico", "Digital", "Coleccionista"));
        cmbTipo.valueProperty().addListener((obs, anterior, actual) ->
                actualizarEtiquetaDetalle(actual));

        cmbEstado.setItems(FXCollections.observableArrayList(
                VideoJuego.ESTADO_INICIAL, "Disponible", "Vendido"));
        cmbEstado.setValue(VideoJuego.ESTADO_INICIAL);
        cmbEstado.setDisable(true);

        cmbCondicion.setItems(FXCollections.observableArrayList("Nuevo", "Usado"));

        cmbPlataforma.valueProperty().addListener((obs, anterior, actual) ->
                Tema.aplicarColorCombo(cmbPlataforma, EstiloPlataforma.colorDe(actual)));

        actualizarEtiquetaDetalle(null);
    }

    public void configurar(VideoJuegoRepository repository) throws PersitenciaException {
        this.repository = repository;
        cmbPlataforma.setItems(FXCollections.observableArrayList(repository.obtenerPlataformas()));
        cmbCliente.setItems(FXCollections.observableArrayList(repository.obtenerClientes()));
    }

    public void configurarEdicion(VideoJuego juego) {
        this.juegoEditado = juego;
        lblTituloFormulario.setText("Editar videojuego (código no modificable)");

        txtCodigo.setText(juego.getCodigo());
        txtCodigo.setEditable(false);
        txtNombre.setText(juego.getNombre());
        txtPrecio.setText(String.valueOf(juego.getPrecio()));

        cmbTipo.setValue(juego.getTipo());
        cmbEstado.setValue(juego.getEstado());
        cmbEstado.setDisable(false);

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
            JuegoFisico fisico = (JuegoFisico) juego;
            cmbCondicion.setValue(fisico.getCondicion());
            cmbDetalle2.setValue(fisico.getIdioma());
            chkReservado.setSelected(false);
        } else if (juego instanceof JuegoDigital) {
            JuegoDigital digital = (JuegoDigital) juego;
            txtDetalle.setText(String.valueOf(digital.getTamannoDescarga()));
            cmbDetalle2.setValue(digital.getTiendaDigital());
            chkReservado.setSelected(false);
        } else {
            JuegoDeColeccion coleccion = (JuegoDeColeccion) juego;
            txtDetalle.setText(coleccion.getExtra());
            chkReservado.setSelected(coleccion.isReservado());
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    public void guardar() {
        try {
            VideoJuego juego = leerFormulario();
            if (juegoEditado == null) {
                juego.setEstado(VideoJuego.ESTADO_INICIAL);
                repository.agregar(juego);
            } else {
                juego.setId(juegoEditado.getId());
                juego.setEstado(cmbEstado.getValue());
                repository.actualizar(juego);
            }
            guardado = true;
            cerrarVentana();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersitenciaException e) {
            mostrarError("No se pudo guardar el videojuego: " + e.getMessage());
        }
    }

    @FXML
    public void cancelar() {
        cerrarVentana();
    }

    @FXML
    public void nuevoCliente() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/gameverso/view/ClienteView.fxml"));
            Parent root = loader.load();

            ClienteController controller = loader.getController();
            controller.configurar(repository);

            Scene escena = new Scene(root);
            Tema.aplicarHojaEstilos(escena);

            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setTitle("Nuevo cliente");
            ventana.setScene(escena);
            ventana.showAndWait();

            Cliente creado = controller.getClienteCreado();
            cmbCliente.setItems(FXCollections.observableArrayList(repository.obtenerClientes()));
            if (creado != null) {
                seleccionarCliente(creado.getId());
                lblMensajeFormulario.setTextFill(Color.BLACK);
                lblMensajeFormulario.setText("Cliente registrado. Ya puedes asignarlo al videojuego.");
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana de nuevo cliente.");
        } catch (PersitenciaException e) {
            mostrarError("No se pudieron recargar los clientes: " + e.getMessage());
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

    private VideoJuego leerFormulario() {
        String codigo = juegoEditado == null ? txtCodigo.getText() : juegoEditado.getCodigo();
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código es obligatorio.");
        }

        String nombre = txtNombre.getText();
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }

        String textoPrecio = txtPrecio.getText();
        if (textoPrecio == null || textoPrecio.isBlank()) {
            throw new IllegalArgumentException("El precio es obligatorio.");
        }

        int precio;
        try {
            precio = Integer.parseInt(textoPrecio.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "El precio debe ser un número entero, por ejemplo 19990.");
        }
        if (precio < VideoJuego.PRECIO_MINIMO || precio > VideoJuego.PRECIO_MAXIMO) {
            throw new IllegalArgumentException(
                    "El precio debe estar entre $1.000 y $10.000.000.");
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

        if ("Fisico".equals(tipo)) {
            String condicion = cmbCondicion.getValue();
            if (condicion == null || condicion.isBlank()) {
                throw new IllegalArgumentException(
                        "Debes seleccionar la condición del juego físico: Nuevo o Usado.");
            }

            String idioma = cmbDetalle2.getValue();
            if (idioma == null || idioma.isBlank()) {
                throw new IllegalArgumentException(
                        "Debes seleccionar el idioma del juego físico.");
            }
            return new JuegoFisico(codigo, nombre, precio, plataforma, cliente, condicion, idioma);
        }

        if ("Digital".equals(tipo)) {
            String textoDetalle = txtDetalle.getText();
            if (textoDetalle == null || textoDetalle.isBlank()) {
                throw new IllegalArgumentException("Debes ingresar el tamaño de descarga.");
            }

            double tamano;
            try {
                tamano = Double.parseDouble(textoDetalle.trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "El tamaño de descarga debe ser un número decimal, por ejemplo 45.5.");
            }
            if (tamano < JuegoDigital.TAMANO_MINIMO || tamano > JuegoDigital.TAMANO_MAXIMO) {
                throw new IllegalArgumentException(
                        "El tamaño de descarga debe estar entre 0.1 y 500 GB.");
            }

            String tienda = cmbDetalle2.getValue();
            if (tienda == null || tienda.isBlank()) {
                throw new IllegalArgumentException("Debes seleccionar la tienda digital.");
            }
            return new JuegoDigital(codigo, nombre, precio, plataforma, cliente, tamano, tienda);
        }

        String extras = txtDetalle.getText();
        if (extras == null || extras.isBlank()) {
            throw new IllegalArgumentException(
                    "Debes ingresar los extras del juego de colección.");
        }
        return new JuegoDeColeccion(codigo, nombre, precio, plataforma, cliente, extras,
                chkReservado.isSelected());
    }

    private void actualizarEtiquetaDetalle(String tipo) {
        boolean esFisico = "Fisico".equals(tipo);
        boolean esColeccionista = "Coleccionista".equals(tipo);
        chkReservado.setDisable(!esColeccionista);
        if (!esColeccionista) {
            chkReservado.setSelected(false);
        }

        cmbDetalle2.setValue(null);
        cmbCondicion.setValue(null);
        txtDetalle.clear();
        mostrarCondicion(esFisico);

        if (tipo == null) {
            lblDetalle.setText("Detalle:");
            txtDetalle.setPromptText("");
            mostrarSegundoDato(false);
            return;
        }

        if ("Digital".equals(tipo)) {
            lblDetalle.setText("Tamaño (GB):");
            txtDetalle.setPromptText("Entre 0.1 y 500");
            lblDetalle2.setText("Tienda digital:");
            cmbDetalle2.setItems(FXCollections.observableArrayList(
                    "Steam", "Epic Games", "PlayStation Store", "Xbox Store", "Nintendo eShop"));
            mostrarSegundoDato(true);
        } else if (esColeccionista) {
            lblDetalle.setText("Extras:");
            txtDetalle.setPromptText("Ej: Figura, artbook y steelbook");
            mostrarSegundoDato(false);
        } else {
            lblDetalle.setText("Condición:");
            txtDetalle.setPromptText("");
            lblDetalle2.setText("Idioma:");
            cmbDetalle2.setItems(FXCollections.observableArrayList(
                    "Español", "Inglés", "Multilenguaje"));
            mostrarSegundoDato(true);
        }
    }

    private void mostrarCondicion(boolean visible) {
        cmbCondicion.setVisible(visible);
        cmbCondicion.setManaged(visible);
        txtDetalle.setVisible(!visible);
        txtDetalle.setManaged(!visible);
    }

    private void mostrarSegundoDato(boolean visible) {
        lblDetalle2.setVisible(visible);
        lblDetalle2.setManaged(visible);
        cmbDetalle2.setVisible(visible);
        cmbDetalle2.setManaged(visible);
        if (!visible) {
            cmbDetalle2.setValue(null);
        }
    }

    private void mostrarError(String mensaje) {
        lblMensajeFormulario.setTextFill(Color.RED);
        lblMensajeFormulario.setText(mensaje);
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) txtCodigo.getScene().getWindow();
        ventana.close();
    }
}
