package com.univalle.hangmangame.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;

import com.univalle.hangmangame.model.HangmanModel;
import com.univalle.hangmangame.persistencia.ManejoDatos;
import java.io.IOException;

public class HangmanController {

    @FXML
    private TextField txtNombre;

    @FXML
    private Button btnNuevaPartida;

    @FXML
    private HBox hboxCasillas;

    @FXML
    private Label lblIntentos;

    @FXML
    private Label lblMensaje;

    @FXML
    private Label lblResultado;

    @FXML
    private Button btnHistorial;

    private HangmanModel modelo;
    private Label[] casillas;

    private final ManejoDatos manejoDatos = new ManejoDatos();

    @FXML
    private void initialize() {
        casillas = new Label[0];
        hboxCasillas.getChildren().clear();
        // Reservamos espacio desde el inicio para no desplazar el botón Historial.
        hboxCasillas.setMinHeight(40);
        lblResultado.setMinHeight(20);
        // Los mensajes de archivos pueden ocupar dos líneas.
        lblMensaje.setMinHeight(40);
        hboxCasillas.setFocusTraversable(true);
        txtNombre.setEditable(true);
        btnNuevaPartida.setDisable(false);
        btnHistorial.setDisable(false);
        lblIntentos.setText("Intentos restantes: —");
        lblMensaje.setText("Escribe tu nombre y pulsa Nueva Partida.");
        lblResultado.setText("");
        // modelo sigue siendo null: todavía no hay una partida.
    }

    @FXML
    private void iniciarNuevaPartida() {
        try {
            String nombreJugador = txtNombre.getText();
            HangmanModel.validarNombreJugador(nombreJugador);
            // Primero leemos: si falla, la partida y sus casillas anteriores se conservan.
            String palabra = manejoDatos.seleccionarPalabra();
            if (modelo == null) {
                modelo = new HangmanModel(nombreJugador, palabra);
            } else {
                modelo.iniciarPartida(nombreJugador, palabra);
            }
        } catch (IllegalArgumentException excepcion) {
            lblMensaje.setText(excepcion.getMessage());
            txtNombre.requestFocus();
            return;
        } catch (IOException excepcion) {
            lblMensaje.setText(excepcion.getMessage());
            excepcion.printStackTrace();
            return;
        }

        crearCasillas();
        actualizarVista();
        lblMensaje.setText("Partida iniciada. Pulsa una letra del teclado.");
        lblResultado.setText("");
        // Las siguientes letras irán al juego y no al campo del nombre.
        hboxCasillas.requestFocus();
    }

    private void crearCasillas() {
        hboxCasillas.getChildren().clear();
        char[] palabraDescubierta = modelo.getPalabraDescubierta();
        casillas = new Label[palabraDescubierta.length];

        for (int i = 0; i < casillas.length; i++) {
            Label casilla = new Label("_");
            casilla.setAlignment(Pos.CENTER);
            casilla.setMinSize(36, 40);
            casilla.setPrefSize(36, 40);
            casilla.setStyle("-fx-border-color: #02a0d9; -fx-border-radius: 4; "
                    + "-fx-font-size: 18; -fx-font-weight: bold;");
            casillas[i] = casilla;
            hboxCasillas.getChildren().add(casilla);
        }
    }

    @FXML
    private void manejarTecla(KeyEvent evento) {
        // Escribir el nombre o teclear fuera de una partida no es una jugada.
        if (modelo == null || !modelo.isPartidaActiva() || txtNombre.isFocused()) {
            return;
        }

        String entrada = evento.getCharacter();
        // KEY_TYPED representa caracteres; ignoramos atajos y teclas de control.
        if (entrada.isEmpty() || Character.isISOControl(entrada.charAt(0))
                || evento.isControlDown() || evento.isAltDown() || evento.isMetaDown()) {
            return;
        }

        evento.consume();
        if (entrada.length() != 1) {
            lblMensaje.setText("Carácter inválido. Introduce una sola letra.");
            return;
        }

        int resultado = modelo.manejoLetras(entrada.charAt(0));
        if (resultado == -1) {
            return;
        } else if (resultado == -2) {
            lblMensaje.setText("Carácter inválido. Introduce una letra.");
        } else if (resultado == -3) {
            lblMensaje.setText("Ya utilizaste esta letra. Conservas tus intentos.");
        } else if (resultado == 0) {
            lblMensaje.setText("Letra incorrecta. Pierdes un intento.");
        } else {
            lblMensaje.setText("Letra correcta. Casillas reveladas: " + resultado + ".");
        }

        actualizarVista();
        if (!modelo.isPartidaActiva()) {
            mostrarResultadoFinal();
        }
    }

    private void actualizarVista() {
        char[] palabraDescubierta = modelo.getPalabraDescubierta();
        for (int i = 0; i < casillas.length; i++) {
            casillas[i].setText(String.valueOf(palabraDescubierta[i]));
        }
        lblIntentos.setText("Intentos restantes: " + modelo.getIntentosRestantes() + " de 6");
    }

    private void mostrarResultadoFinal() {
        String resultado;
        if (modelo.verificarVictoria()) {
            resultado = "Victoria";
            lblResultado.setText("Victoria. Palabra: " + modelo.getPalabraSecreta());
            lblMensaje.setText("¡Has descubierto la palabra!");
        } else if (modelo.verificarDerrota()) {
            resultado = "Derrota";
            lblResultado.setText("Derrota. Palabra: " + modelo.getPalabraSecreta());
            lblMensaje.setText("Se agotaron tus intentos.");
        } else {
            return;
        }

        // Revelamos todas las casillas sin modificar las letras acertadas del Modelo.
        String palabraSecreta = modelo.getPalabraSecreta();
        for (int i = 0; i < casillas.length; i++) {
            casillas[i].setText(String.valueOf(palabraSecreta.charAt(i)));
        }
        // Solo llegamos aquí en la jugada que termina la partida.
        // Las teclas posteriores se ignoran; Historial y Nueva Partida no llaman a este método.
        try {
            manejoDatos.guardarPartida(modelo.getNombreJugador(), palabraSecreta, resultado, modelo.getErrores());
        } catch (IOException excepcion) {
            // El resultado y las casillas permanecen visibles aunque falle el guardado.
            lblMensaje.setText(excepcion.getMessage());
            excepcion.printStackTrace();
        }
    }

    @FXML
    private void verHistorial() {
        Alert aviso = new Alert(Alert.AlertType.INFORMATION);
        aviso.initOwner(btnHistorial.getScene().getWindow());
        aviso.setTitle("Historial de partidas");
        aviso.setHeaderText(null);
        try {
            String historial = manejoDatos.leerHistorial();
            if (historial.trim().isEmpty()) {
                aviso.setContentText("No hay partidas guardadas.");
            } else {
                TextArea textoHistorial = new TextArea(historial);
                textoHistorial.setEditable(false);
                textoHistorial.setPrefRowCount(10);
                textoHistorial.setPrefColumnCount(45);
                aviso.getDialogPane().setContent(textoHistorial);
                aviso.setResizable(true);
            }
        } catch (IOException excepcion) {
            aviso.setAlertType(Alert.AlertType.ERROR);
            aviso.setContentText(excepcion.getMessage());
            excepcion.printStackTrace();
        }
        aviso.showAndWait();
        if (modelo != null && modelo.isPartidaActiva()) {
            hboxCasillas.requestFocus();
        }
    }

}
