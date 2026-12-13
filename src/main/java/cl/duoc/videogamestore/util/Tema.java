package cl.duoc.videogamestore.util;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Utilidades de tema que no se pueden expresar solo con la hoja de estilos:
 * cargar styles.css en cada escena y colorear según la plataforma.
 */
public final class Tema {

    public static final Color AZUL = Color.web("#2F5F8F");
    public static final Color BLANCO = Color.WHITE;
    public static final Color ERROR = Color.web("#FFD6D6");
    public static final Color TEXTO_OSCURO = Color.web("#1B1B1B");

    private Tema() {
    }

    /**
     * Agrega la hoja de estilos propia de la aplicación a una escena.
     */
    public static void aplicarHojaEstilos(Scene escena) {
        String hoja = Tema.class
                .getResource("/cl/duoc/videogamestore/css/styles.css")
                .toExternalForm();
        escena.getStylesheets().add(hoja);
    }

    public static Background fondo(Color color) {
        return new Background(new BackgroundFill(color, CornerRadii.EMPTY, Insets.EMPTY));
    }

    public static Background fondo(Color color, double radio) {
        return new Background(new BackgroundFill(color, new CornerRadii(radio), Insets.EMPTY));
    }

    public static void aplicarColorCombo(ComboBox<?> combo, Color color) {
        Color colorFondo = color == null ? BLANCO : color;
        Color colorBorde = color == null ? Color.web("#B9CFE2") : color.deriveColor(0, 1, 0.65, 1);

        combo.setBackground(new Background(new BackgroundFill(
                colorFondo, new CornerRadii(5), Insets.EMPTY)));
        combo.setBorder(new Border(new BorderStroke(
                colorBorde, BorderStrokeStyle.SOLID, new CornerRadii(5), new BorderWidths(1))));

        Platform.runLater(() -> {
            Node nodoFlecha = combo.lookup(".arrow-button");
            if (nodoFlecha instanceof Region region) {
                region.setBackground(new Background(new BackgroundFill(
                        colorFondo, new CornerRadii(0, 5, 5, 0, false), Insets.EMPTY)));
                region.setBorder(null);
            }

            Node nodoFlechaDibujo = combo.lookup(".arrow");
            if (nodoFlechaDibujo instanceof Shape flecha) {
                flecha.setFill(color == null ? AZUL : TEXTO_OSCURO);
            }
        });
    }

    public static void aplicarEtiquetaPlataforma(Label etiqueta, Color color) {
        if (color == null) {
            etiqueta.setBackground(null);
            etiqueta.setBorder(null);
            etiqueta.setPadding(Insets.EMPTY);
            etiqueta.setTextFill(Color.BLACK);
            etiqueta.setFont(Font.font("System", FontWeight.NORMAL, 12));
            return;
        }

        etiqueta.setBackground(fondo(color, 8));
        etiqueta.setBorder(null);
        etiqueta.setPadding(new Insets(2, 8, 2, 8));
        etiqueta.setTextFill(TEXTO_OSCURO);
        etiqueta.setFont(Font.font("System", FontWeight.BOLD, 12));
    }
}
