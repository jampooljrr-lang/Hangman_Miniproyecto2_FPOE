package com.univalle.hangmangame.controller;

import com.univalle.hangmangame.HelloApplication;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

/** Ejecutar main: abre el FXML real y comprueba la interfaz sin frameworks. */
public class PruebaHangmanIntegracion extends Application {

    private static boolean fallo;
    private int comprobaciones;
    private int pruebas;
    private Parent raiz;
    private Scene escena;
    private TextField txtNombre;
    private Button btnNuevaPartida;
    private Button btnHistorial;
    private HBox hboxCasillas;
    private Label lblIntentos;
    private Label lblMensaje;
    private Label lblResultado;

    public static void main(String[] args) {
        launch(args);
        if (fallo) {
            throw new AssertionError("Fallaron las pruebas de integración.");
        }
    }

    @Override
    public void start(Stage ventana) throws Exception {
        FXMLLoader cargador = new FXMLLoader(HelloApplication.class.getResource("view/hangman-view.fxml"));
        raiz = cargador.load();
        escena = new Scene(raiz);
        ventana.setTitle("Pruebas de integración de Hangman");
        ventana.setScene(escena);
        ventana.show();

        // Se ejecuta en el hilo de JavaFX, después de mostrar la ventana.
        Platform.runLater(() -> ejecutarPruebas(ventana, cargador));
    }

    private void ejecutarPruebas(Stage ventana, FXMLLoader cargador) {
        try {
            comprobar(ventana.isShowing(), "La ventana JavaFX se abrió");
            pruebaSuperada("Abrir la ventana con el FXML real");

            comprobar(cargador.getController() instanceof HangmanController, "FXML usa HangmanController");
            pruebaSuperada("Reconocer el nuevo controlador");

            // lookup busca los componentes existentes por su fx:id; no usa reflexión propia.
            txtNombre = (TextField) raiz.lookup("#txtNombre");
            btnNuevaPartida = (Button) raiz.lookup("#btnNuevaPartida");
            btnHistorial = (Button) raiz.lookup("#btnHistorial");
            hboxCasillas = (HBox) raiz.lookup("#hboxCasillas");
            lblIntentos = (Label) raiz.lookup("#lblIntentos");
            lblMensaje = (Label) raiz.lookup("#lblMensaje");
            lblResultado = (Label) raiz.lookup("#lblResultado");
            comprobar(txtNombre != null && btnNuevaPartida != null && btnHistorial != null
                    && hboxCasillas != null && lblIntentos != null && lblMensaje != null
                    && lblResultado != null, "Existen los siete componentes");
            comprobar(txtNombre.isEditable() && !btnNuevaPartida.isDisabled(), "Inicio disponible");
            comprobar(hboxCasillas.getChildren().isEmpty() && lblResultado.getText().isEmpty(), "Inicio sin partida previa");
            comprobarContenidoVisible();
            String mensajeInicial = lblMensaje.getText();
            hboxCasillas.requestFocus();
            teclear("a1");
            comprobar(lblMensaje.getText().equals(mensajeInicial) && hboxCasillas.getChildren().isEmpty(), "No juega antes de iniciar");
            pruebaSuperada("Inicializar componentes mediante @FXML");

            nuevaPartida();
            comprobar(lblMensaje.getText().startsWith("Partida iniciada"), "Botón conectado");
            pruebaSuperada("Usar el botón Nueva Partida");

            txtNombre.setText("   ");
            btnNuevaPartida.fire();
            comprobar(lblMensaje.getText().contains("nombre"), "Rechaza nombre vacío");
            comprobar(escena.getFocusOwner() == txtNombre, "Devuelve foco al nombre inválido");
            comprobar(lblIntentos.getText().equals("Intentos restantes: 6 de 6"), "Rechazo conserva partida anterior");
            pruebaSuperada("Rechazar nombre vacío");

            txtNombre.setText("Ana,Luis");
            btnNuevaPartida.fire();
            comprobar(lblMensaje.getText().contains("comas"), "Rechaza coma");
            pruebaSuperada("Rechazar nombre con coma");

            nuevaPartida();
            comprobar(hboxCasillas.getChildren().size() == 7, "Una casilla para cada letra de palabra");
            comprobar(textoCasillas().equals("_______"), "Casillas ocultas");
            comprobarContenidoVisible();
            pruebaSuperada("Generar siete Labels individuales");

            comprobar(lblIntentos.getText().equals("Intentos restantes: 6 de 6"), "Seis intentos iniciales");
            pruebaSuperada("Mostrar seis intentos");

            comprobar(escena.getFocusOwner() == hboxCasillas, "Foco en el juego después de iniciar");
            teclear("p");
            comprobar(textoCasillas().equals("p______"), "Tecla directa procesada");
            comprobar(txtNombre.getText().equals("Ana"), "Jugada no se escribe en el nombre");
            pruebaSuperada("Capturar teclado directamente");

            nuevaPartida();
            teclear("a");
            comprobar(textoCasillas().equals("_a_a__a"), "Revela las tres a");
            comprobar(lblMensaje.getText().contains("3"), "Mensaje con tres apariciones");
            pruebaSuperada("Revelar todas las apariciones de una letra");

            teclear("z");
            comprobar(lblIntentos.getText().equals("Intentos restantes: 5 de 6"), "Pierde un intento");
            comprobar(lblMensaje.getText().startsWith("Letra incorrecta"), "Mensaje de error");
            pruebaSuperada("Descontar un intento por una letra incorrecta");

            teclear("Za");
            comprobar(lblIntentos.getText().equals("Intentos restantes: 5 de 6"), "Repetidas no descuentan");
            comprobar(lblMensaje.getText().startsWith("Ya utilizaste"), "Mensaje de repetida");
            pruebaSuperada("Detectar letras repetidas correctas e incorrectas");

            teclear("1# ");
            comprobar(lblIntentos.getText().equals("Intentos restantes: 5 de 6"), "Inválidos no descuentan");
            comprobar(lblMensaje.getText().startsWith("Carácter inválido"), "Número, símbolo y espacio inválidos");
            comprobar(textoCasillas().equals("_a_a__a"), "Inválidos no cambian casillas");
            pruebaSuperada("Rechazar caracteres inválidos");

            nuevaPartida();
            teclear("A");
            comprobar(textoCasillas().equals("_a_a__a"), "Mayúscula revela todas las a");
            comprobar(lblIntentos.getText().equals("Intentos restantes: 6 de 6"), "Mayúscula correcta no penaliza");
            pruebaSuperada("Procesar mayúsculas");

            teclear("zplbr");
            comprobar(lblResultado.getText().equals("Victoria. Palabra: palabra"), "Victoria explícita");
            comprobar(textoCasillas().equals("palabra"), "Palabra visible al ganar");
            comprobar(lblIntentos.getText().equals("Intentos restantes: 5 de 6"), "Victoria conserva intentos");
            comprobarContenidoVisible();
            comprobarFinalCongelado();
            pruebaSuperada("Conseguir una victoria");

            nuevaPartida();
            teclear("zxqvn");
            comprobar(lblResultado.getText().isEmpty(), "Cinco errores no terminan");
            comprobar(lblIntentos.getText().equals("Intentos restantes: 1 de 6"), "Queda un intento");
            teclear("m");
            comprobar(lblResultado.getText().equals("Derrota. Palabra: palabra"), "Derrota explícita al sexto error");
            comprobar(lblIntentos.getText().equals("Intentos restantes: 0 de 6"), "Derrota muestra cero intentos");
            comprobar(textoCasillas().equals("palabra"), "Palabra visible al perder");
            comprobarContenidoVisible();
            pruebaSuperada("Conseguir una derrota al sexto error");

            comprobarFinalCongelado();
            pruebaSuperada("Conservar resultado, casillas y mensajes después del final");

            nuevaPartida();
            teclear("a");
            comprobar(textoCasillas().equals("_a_a__a"), "Puede jugar otra vez después de perder");
            pruebaSuperada("Iniciar otra partida");

            teclear("z");
            Node casillaAnterior = hboxCasillas.getChildren().get(0);
            nuevaPartida();
            comprobar(textoCasillas().equals("_______") && hboxCasillas.getChildren().size() == 7, "Reinicio sin casillas acumuladas");
            comprobar(hboxCasillas.getChildren().get(0) != casillaAnterior, "Se generan casillas nuevas");
            comprobar(lblResultado.getText().isEmpty(), "Reinicio limpia resultado");
            comprobar(lblIntentos.getText().equals("Intentos restantes: 6 de 6"), "Reinicio recupera intentos");
            teclear("a");
            comprobar(lblMensaje.getText().startsWith("Letra correcta"), "Reinicio borra letras usadas");
            pruebaSuperada("Restablecer toda la interfaz");

            Object manejadorInicial = raiz.getOnKeyTyped();
            comprobar(manejadorInicial != null, "Manejador declarado en FXML");
            for (int i = 0; i < 10; i++) {
                nuevaPartida();
                teclear("z");
                comprobar(raiz.getOnKeyTyped() == manejadorInicial, "Se conserva el mismo manejador");
                comprobar(lblIntentos.getText().equals("Intentos restantes: 5 de 6"), "Una tecla descuenta una sola vez");
                comprobar(lblMensaje.getText().startsWith("Letra incorrecta"), "Una tecla no se procesa como repetida");
            }
            pruebaSuperada("Reiniciar sin duplicar manejadores");

            probarFocoYControles();
            pruebaSuperada("Separar nombre, navegación y atajos de las jugadas");

            btnHistorial.fire();
            comprobar(lblMensaje.getText().contains("siguiente etapa"), "Historial informa que está pendiente");
            comprobar(escena.getFocusOwner() == hboxCasillas, "Se puede seguir jugando después de Historial");
            teclear("palbr");
            String resultadoFinal = lblResultado.getText();
            btnHistorial.fire();
            comprobar(lblResultado.getText().equals(resultadoFinal), "Historial no borra el resultado final");
            comprobarFinalCongelado();
            pruebaSuperada("Mostrar el aviso temporal de historial sin inventar registros");

            System.out.println("Resultado: " + pruebas + " pruebas de integración y "
                    + comprobaciones + " comprobaciones correctas.");
        } catch (AssertionError | RuntimeException excepcion) {
            fallo = true;
            excepcion.printStackTrace();
        } finally {
            ventana.close();
            Platform.exit();
        }
    }

    private void probarFocoYControles() {
        nuevaPartida();
        txtNombre.requestFocus();
        txtNombre.clear();
        teclear("Sara");
        comprobar(txtNombre.getText().equals("Sara"), "Escribir nombre funciona durante una partida");
        comprobar(textoCasillas().equals("_______"), "Escribir nombre no juega letras");
        comprobar(lblIntentos.getText().equals("Intentos restantes: 6 de 6"), "Escribir nombre no consume intentos");
        btnNuevaPartida.fire();
        String mensajeAntes = lblMensaje.getText();
        Event.fireEvent(hboxCasillas, new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.RIGHT,
                false, false, false, false));
        Event.fireEvent(hboxCasillas, new KeyEvent(KeyEvent.KEY_TYPED, "a", "", KeyCode.UNDEFINED,
                false, true, false, false));
        teclear("\t\n\b");
        comprobar(lblMensaje.getText().equals(mensajeAntes), "Navegación, control y atajos no cambian el mensaje");
        comprobar(textoCasillas().equals("_______"), "Navegación y atajos no revelan letras");
        comprobar(lblIntentos.getText().equals("Intentos restantes: 6 de 6"), "Navegación y atajos no consumen intentos");
    }

    private void nuevaPartida() {
        txtNombre.setText("Ana");
        btnNuevaPartida.fire();
    }

    private void comprobarContenidoVisible() {
        raiz.applyCss();
        raiz.layout();
        comprobar(btnHistorial.localToScene(btnHistorial.getBoundsInLocal()).getMaxY() <= escena.getHeight(),
                "El botón Historial cabe completo en la ventana");
        comprobar(lblResultado.localToScene(lblResultado.getBoundsInLocal()).getMaxY() <= escena.getHeight(),
                "El resultado cabe completo en la ventana");
    }

    private void teclear(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            // Simula KEY_TYPED en el componente con foco, sin llamar al Controlador directamente.
            Event.fireEvent(escena.getFocusOwner(), new KeyEvent(KeyEvent.KEY_TYPED,
                    String.valueOf(texto.charAt(i)), "", KeyCode.UNDEFINED, false, false, false, false));
        }
    }

    private String textoCasillas() {
        String texto = "";
        for (int i = 0; i < hboxCasillas.getChildren().size(); i++) {
            Node nodo = hboxCasillas.getChildren().get(i);
            comprobar(nodo instanceof Label, "Cada casilla es un Label individual");
            texto += ((Label) nodo).getText();
        }
        return texto;
    }

    private void comprobarFinalCongelado() {
        String resultadoAntes = lblResultado.getText();
        String mensajeAntes = lblMensaje.getText();
        String intentosAntes = lblIntentos.getText();
        String casillasAntes = textoCasillas();
        teclear("aZ1# ");
        comprobar(lblResultado.getText().equals(resultadoAntes), "Resultado final conservado");
        comprobar(lblMensaje.getText().equals(mensajeAntes), "Mensaje final conservado");
        comprobar(lblIntentos.getText().equals(intentosAntes), "Intentos finales conservados");
        comprobar(textoCasillas().equals(casillasAntes), "Palabra final conservada");
    }

    private void comprobar(boolean condicion, String descripcion) {
        if (!condicion) {
            throw new AssertionError("FALLÓ: " + descripcion);
        }
        comprobaciones++;
    }

    private void pruebaSuperada(String descripcion) {
        pruebas++;
        System.out.println("OK " + pruebas + ": " + descripcion);
    }
}
