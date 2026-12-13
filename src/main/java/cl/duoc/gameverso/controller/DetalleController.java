package cl.duoc.gameverso.controller;

import cl.duoc.gameverso.model.JuegoDeColeccion;
import cl.duoc.gameverso.model.JuegoDigital;
import cl.duoc.gameverso.model.JuegoFisico;
import cl.duoc.gameverso.model.VideoJuego;
import cl.duoc.gameverso.util.EstiloPlataforma;
import cl.duoc.gameverso.util.Tema;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class DetalleController {

    @FXML private Label lblTitulo;
    @FXML private Label lblCodigo;
    @FXML private Label lblNombre;
    @FXML private Label lblTipo;
    @FXML private Label lblEstado;
    @FXML private Label lblPlataforma;
    @FXML private Label lblCliente;
    @FXML private Label lblPrecio;
    @FXML private Label lblPrecioFinal;
    @FXML private Label lblDetalle;
    @FXML private Button btnCerrar;

    public void mostrar(VideoJuego juego) {
        lblTitulo.setFont(Font.font("System", FontWeight.BOLD, 20));
        lblTitulo.setText(juego.getNombre());
        lblCodigo.setText(juego.getCodigo());
        lblNombre.setText(juego.getNombre());
        lblTipo.setText(juego.getTipo());
        lblEstado.setText(juego.getEstado());
        lblPlataforma.setText(juego.getPlataforma().getNombre());
        Tema.aplicarEtiquetaPlataforma(
                lblPlataforma, EstiloPlataforma.colorDe(juego.getPlataforma()));
        lblCliente.setText(juego.getCliente().toString());
        lblPrecio.setText("$" + juego.getPrecio());
        lblPrecioFinal.setText("$" + juego.calcularPrecioFinal());

        if (juego instanceof JuegoFisico) {
            JuegoFisico fisico = (JuegoFisico) juego;
            lblDetalle.setText("Condición: " + fisico.getCondicion()
                    + " · Idioma: " + fisico.getIdioma());
        } else if (juego instanceof JuegoDigital) {
            JuegoDigital digital = (JuegoDigital) juego;
            lblDetalle.setText("Tamaño de descarga: " + digital.getTamannoDescarga()
                    + " GB · Tienda: " + digital.getTiendaDigital());
        } else {
            JuegoDeColeccion coleccion = (JuegoDeColeccion) juego;
            lblDetalle.setText("Extras: " + coleccion.getExtra()
                    + (coleccion.isReservado() ? " (reservado)" : " (no reservado)"));
        }
    }

    @FXML
    public void cerrar() {
        Stage ventana = (Stage) btnCerrar.getScene().getWindow();
        ventana.close();
    }
}
