package cl.duoc.gameverso.controller;

import cl.duoc.gameverso.dao.PersitenciaException;
import cl.duoc.gameverso.model.Cliente;
import cl.duoc.gameverso.repository.VideoJuegoRepository;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class ClienteController {

    @FXML private Label lblTitulo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;
    @FXML private Label lblMensajeCliente;

    private VideoJuegoRepository repository;
    private Cliente clienteCreado;

    @FXML
    public void initialize() {
        lblTitulo.setFont(Font.font("System", FontWeight.BOLD, 16));
    }

    public void configurar(VideoJuegoRepository repository) {
        this.repository = repository;
    }

    @FXML
    public void guardar() {
        try {
            Cliente cliente = new Cliente(
                    txtRut.getText(),
                    txtNombre.getText(),
                    txtCorreo.getText());

            repository.agregarCliente(cliente);
            clienteCreado = cliente;
            cerrarVentana();

        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersitenciaException e) {
            mostrarError("No se pudo guardar el cliente: " + e.getMessage());
        }
    }

    @FXML
    public void cancelar() {
        cerrarVentana();
    }

    public Cliente getClienteCreado() {
        return clienteCreado;
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) txtRut.getScene().getWindow();
        ventana.close();
    }

    private void mostrarError(String mensaje) {
        lblMensajeCliente.setTextFill(Color.RED);
        lblMensajeCliente.setText(mensaje);
    }
}
