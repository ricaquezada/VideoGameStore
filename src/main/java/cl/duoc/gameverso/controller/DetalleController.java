package cl.duoc.gameverso.controller;

import cl.duoc.gameverso.model.JuegoDeColeccion;
import cl.duoc.gameverso.model.JuegoDigital;
import cl.duoc.gameverso.model.JuegoFisico;
import cl.duoc.gameverso.model.VideoJuego;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class DetalleController {

    @FXML private Label lblTitulo;
    @FXML private Label lblCodigo;
    @FXML private Label lblNombre;
    @FXML private Label lblTipo;
    @FXML private Label lblPlataforma;
    @FXML private Label lblCliente;
    @FXML private Label lblPrecio;
    @FXML private Label lblPrecioFinal;
    @FXML private Label lblDetalle;
    @FXML private Button btnCerrar;

    public void mostrar(VideoJuego juego) {
        lblTitulo.setText(juego.getNombre());
        lblCodigo.setText(juego.getCodigo());
        lblNombre.setText(juego.getNombre());
        lblTipo.setText(juego.getTipo());
        lblPlataforma.setText(juego.getPlataforma().getNombre());
        lblCliente.setText(juego.getCliente().toString());
        lblPrecio.setText("$" + juego.getPrecio());
        lblPrecioFinal.setText("$" + juego.calcularPrecioFinal());

        if (juego instanceof JuegoFisico) {
            lblDetalle.setText("Condición: " + ((JuegoFisico) juego).getCondicion());
        } else if (juego instanceof JuegoDigital) {
            lblDetalle.setText("Tamaño de descarga: "
                    + ((JuegoDigital) juego).getTamannoDescarga() + " GB");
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
