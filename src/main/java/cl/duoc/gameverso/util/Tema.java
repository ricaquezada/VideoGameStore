package cl.duoc.gameverso.util;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.MenuBar;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Aplica el tema visual directamente con las propiedades de JavaFX.
 * No utiliza hojas de estilo externas.
 */
public final class Tema {

    public static final Color AZUL = Color.web("#2F5F8F");
    public static final Color AZUL_OSCURO = Color.web("#244C73");
    public static final Color AZUL_PRESIONADO = Color.web("#1C3D5E");
    public static final Color FONDO = Color.web("#EAF3FB");
    public static final Color BLANCO = Color.WHITE;
    public static final Color BORDE = Color.web("#C7DAEC");
    public static final Color BORDE_CAMPO = Color.web("#B9CFE2");
    public static final Color TEXTO_AZUL = Color.web("#244C73");
    public static final Color TEXTO_OSCURO = Color.web("#1B1B1B");
    public static final Color ERROR = Color.web("#FFD6D6");

    private Tema() {
    }

    public static Background fondo(Color color) {
        return new Background(new BackgroundFill(color, CornerRadii.EMPTY, Insets.EMPTY));
    }

    public static Background fondo(Color color, double radio) {
        return new Background(new BackgroundFill(color, new CornerRadii(radio), Insets.EMPTY));
    }

    public static Border borde(Color color, double radio, double grosor) {
        return new Border(new BorderStroke(
                color, BorderStrokeStyle.SOLID, new CornerRadii(radio), new BorderWidths(grosor)));
    }

    public static void aplicarFondoVentana(Region root) {
        root.setBackground(fondo(FONDO));
    }

    public static void aplicarVentanaSecundaria(Parent root) {
        if (root instanceof Region region) {
            region.setBackground(fondo(BLANCO));
            region.setBorder(new Border(new BorderStroke(
                    FONDO, BorderStrokeStyle.SOLID, CornerRadii.EMPTY, new BorderWidths(10))));
        }
        aplicarBotones(root);
        aplicarCamposTexto(root);
        aplicarCombos(root);
    }

    public static void aplicarMenu(MenuBar menuBar) {
        menuBar.setBackground(fondo(AZUL));

        Platform.runLater(() -> {
            for (Node node : menuBar.lookupAll(".label")) {
                if (node instanceof Label label) {
                    label.setTextFill(Color.WHITE);
                }
            }
        });
    }

    public static void aplicarBarraBusqueda(HBox barra, Label etiqueta) {
        barra.setBackground(fondo(BLANCO));
        barra.setBorder(new Border(new BorderStroke(
                BORDE, BorderStrokeStyle.SOLID, CornerRadii.EMPTY, new BorderWidths(0, 0, 1, 0))));
        etiqueta.setTextFill(TEXTO_AZUL);
        etiqueta.setFont(Font.font("System", FontWeight.BOLD, 12));
    }

    public static void aplicarPanelFormulario(Region panel) {
        panel.setBackground(new Background(new BackgroundFill(
                BLANCO, new CornerRadii(12), new Insets(8))));
    }

    public static void aplicarTabla(TableView<?> tabla) {
        tabla.setBackground(fondo(BLANCO));
        tabla.setBorder(borde(BORDE, 0, 1));

        Platform.runLater(() -> colorearCabecera(tabla));
    }

    private static void colorearCabecera(TableView<?> tabla) {
        Node cabecera = tabla.lookup(".column-header-background");
        if (cabecera instanceof Region region) {
            region.setBackground(fondo(AZUL));
        }

        Node relleno = tabla.lookup(".filler");
        if (relleno instanceof Region region) {
            region.setBackground(fondo(AZUL));
        }

        for (Node nodo : tabla.lookupAll(".column-header")) {
            if (nodo instanceof Region region) {
                region.setBackground(fondo(AZUL));
            }

            Node etiqueta = nodo.lookup(".label");
            if (etiqueta instanceof Label label) {
                label.setTextFill(Color.WHITE);
                label.setFont(Font.font("System", FontWeight.BOLD, 12));
            }
        }
    }

    public static void aplicarBotones(Parent root) {
        for (Node nodo : root.lookupAll(".button")) {
            if (nodo instanceof Button boton) {
                aplicarBoton(boton);
            }
        }
    }

    private static void aplicarBoton(Button boton) {
        boton.setTextFill(Color.WHITE);
        boton.setBackground(fondo(AZUL, 6));
        boton.setBorder(null);

        boton.setOnMouseEntered(evento -> {
            if (!boton.isDisabled()) {
                boton.setBackground(fondo(AZUL_OSCURO, 6));
            }
        });
        boton.setOnMouseExited(evento -> boton.setBackground(fondo(AZUL, 6)));
        boton.setOnMousePressed(evento -> {
            if (!boton.isDisabled()) {
                boton.setBackground(fondo(AZUL_PRESIONADO, 6));
            }
        });
        boton.setOnMouseReleased(evento ->
                boton.setBackground(fondo(boton.isHover() ? AZUL_OSCURO : AZUL, 6)));
    }

    public static void aplicarCamposTexto(Parent root) {
        for (Node nodo : root.lookupAll(".text-field")) {
            if (nodo instanceof TextField campo) {
                aplicarCampo(campo);
            }
        }
    }

    private static void aplicarCampo(TextField campo) {
        campo.setBackground(fondo(BLANCO, 5));
        campo.setBorder(borde(BORDE_CAMPO, 5, 1));

        campo.focusedProperty().addListener((observable, anterior, enfocado) ->
                campo.setBorder(borde(enfocado ? AZUL : BORDE_CAMPO, 5, 1)));
    }

    public static void aplicarCombos(Parent root) {
        for (Node nodo : root.lookupAll(".combo-box")) {
            if (nodo instanceof ComboBox<?> combo) {
                aplicarCombo(combo);
            }
        }
    }

    public static void aplicarCombo(ComboBox<?> combo) {
        aplicarColorCombo(combo, null);
    }

    public static void aplicarColorCombo(ComboBox<?> combo, Color color) {
        Color colorFondo = color == null ? BLANCO : color;
        Color colorBorde = color == null ? BORDE_CAMPO : color.deriveColor(0, 1, 0.65, 1);

        combo.setBackground(fondo(colorFondo, 5));
        combo.setBorder(borde(colorBorde, 5, 1));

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

    public static void aplicarEtiquetaMensaje(Label etiqueta) {
        etiqueta.setBackground(fondo(AZUL));
        etiqueta.setPadding(new Insets(8));
        etiqueta.setTextFill(Color.WHITE);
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
