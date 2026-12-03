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
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.stage.Window;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

/** Ejecutar con src/test/ejecutar-pruebas.ps1, que prepara un directorio aislado. */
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
    private final File archivoPalabras = new File("palabras.txt");
    private final File archivoHistorial = new File("historial.txt");
    private AssertionError errorDialogo;

    public static void main(String[] args) {
        launch(args);
        if (fallo) {
            throw new AssertionError("Fallaron las pruebas de integración.");
        }
    }

    @Override
    public void start(Stage ventana) throws Exception {
        // Nunca sobrescribimos archivos del proyecto, ni siquiera al ejecutar main por error.
        File directorio = new File(".").getCanonicalFile();
        if (!directorio.getName().startsWith("hangman-integracion-")
                || !new File(".solo-pruebas-hangman").isFile() || new File("pom.xml").exists()
                || archivoHistorial.exists()) {
            throw new IOException("Ejecuta src/test/ejecutar-pruebas.ps1 para aislar las pruebas de tus archivos reales.");
        }
        escribirPalabras("palabra\n");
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

            consultarHistorial("No hay partidas guardadas.");
            comprobar(!archivoHistorial.exists(), "Consultar antes de jugar no crea el historial");
            pruebaSuperada("Consultar historial inexistente desde la interfaz");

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
            comprobar(Files.readAllLines(archivoHistorial.toPath(), StandardCharsets.UTF_8).size() == 1,
                    "Solo la primera partida terminada crea un registro");
            comprobar(contenidoHistorial().trim().equals("Ana,palabra,Victoria,1"), "Victoria guardada con cuatro campos");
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
            List<String> registros = Files.readAllLines(archivoHistorial.toPath(), StandardCharsets.UTF_8);
            comprobar(registros.size() == 2, "Segunda partida agrega exactamente una línea");
            comprobar(registros.get(0).equals("Ana,palabra,Victoria,1"), "La derrota conserva la victoria anterior");
            comprobar(registros.get(1).equals("Ana,palabra,Derrota,6"), "Derrota guardada con seis errores");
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

            String historialAntes = contenidoHistorial();
            consultarHistorial("Ana,palabra,Victoria,1");
            consultarHistorial("Ana,palabra,Derrota,6");
            comprobar(escena.getFocusOwner() == hboxCasillas, "Se puede seguir jugando después de Historial");
            comprobar(contenidoHistorial().equals(historialAntes), "Las consultas no escriben registros");
            teclear("palbr");
            String resultadoFinal = lblResultado.getText();
            consultarHistorial("Sara,palabra,Victoria,0");
            comprobar(lblResultado.getText().equals(resultadoFinal), "Historial no borra el resultado final");
            comprobarFinalCongelado();
            pruebaSuperada("Consultar varias partidas sin duplicar registros ni cambiar el juego");

            probarErroresDePalabras();
            probarPalabrasOriginales();
            probarPartidaAbandonada();
            probarNombreUtf8();
            probarFalloDeGuardado();
            probarErroresDeHistorial();

            System.out.println("Resultado: " + pruebas + " pruebas de integración y "
                    + comprobaciones + " comprobaciones correctas.");
        } catch (AssertionError | RuntimeException | IOException excepcion) {
            fallo = true;
            excepcion.printStackTrace();
        } finally {
            ventana.close();
            Platform.exit();
        }
    }

    private void escribirPalabras(String contenido) throws IOException {
        Files.writeString(archivoPalabras.toPath(), contenido, StandardCharsets.UTF_8);
    }

    private String contenidoHistorial() throws IOException {
        if (!archivoHistorial.exists()) {
            return "";
        }
        return Files.readString(archivoHistorial.toPath(), StandardCharsets.UTF_8);
    }

    private void consultarHistorial(String textoEsperado) {
        String mensajeAntes = lblMensaje.getText();
        String intentosAntes = lblIntentos.getText();
        String resultadoAntes = lblResultado.getText();
        String casillasAntes = textoCasillas();
        errorDialogo = null;
        // showAndWait permite procesar esta tarea en el mismo hilo de JavaFX.
        Platform.runLater(() -> {
            Window dialogo = null;
            for (int i = 0; i < Window.getWindows().size(); i++) {
                Window candidata = Window.getWindows().get(i);
                if (candidata instanceof Stage
                        && ((Stage) candidata).getTitle().equals("Historial de partidas")) {
                    dialogo = candidata;
                }
            }
            try {
                comprobar(dialogo != null, "Se abrió el diálogo del historial");
                DialogPane panel = (DialogPane) dialogo.getScene().getRoot().lookup(".dialog-pane");
                comprobar(panel != null, "Diálogo JavaFX disponible");
                String texto;
                if (panel.getContent() instanceof TextArea) {
                    TextArea area = (TextArea) panel.getContent();
                    comprobar(!area.isEditable(), "El historial mostrado no es editable");
                    texto = area.getText();
                } else {
                    texto = panel.getContentText();
                }
                comprobar(texto != null && texto.contains(textoEsperado), "El diálogo muestra el contenido esperado");
            } catch (AssertionError | RuntimeException excepcion) {
                errorDialogo = new AssertionError("Falló la comprobación del diálogo", excepcion);
            } finally {
                if (dialogo != null) {
                    dialogo.hide();
                }
            }
        });
        btnHistorial.fire();
        if (errorDialogo != null) {
            throw errorDialogo;
        }
        comprobar(lblMensaje.getText().equals(mensajeAntes), "Consultar conserva el mensaje del juego");
        comprobar(lblResultado.getText().equals(resultadoAntes), "Consultar conserva el resultado");
        comprobar(lblIntentos.getText().equals(intentosAntes), "Consultar conserva los intentos");
        comprobar(textoCasillas().equals(casillasAntes), "Consultar conserva las casillas");
    }

    private void comprobarInicioFallido() {
        String casillasAntes = textoCasillas();
        String intentosAntes = lblIntentos.getText();
        String resultadoAntes = lblResultado.getText();
        nuevaPartida();
        comprobar(lblMensaje.getText().contains("palabras.txt"), "El error identifica el archivo de palabras");
        comprobar(textoCasillas().equals(casillasAntes), "Inicio fallido conserva las casillas anteriores");
        comprobar(lblIntentos.getText().equals(intentosAntes), "Inicio fallido conserva intentos");
        comprobar(lblResultado.getText().equals(resultadoAntes), "Inicio fallido conserva resultado");
        comprobar(!btnNuevaPartida.isDisabled(), "Nueva Partida sigue disponible");
        comprobarContenidoVisible();
    }

    private void probarErroresDePalabras() throws IOException {
        nuevaPartida();
        teclear("az");
        Files.delete(archivoPalabras.toPath());
        txtNombre.setText("");
        btnNuevaPartida.fire();
        comprobar(lblMensaje.getText().contains("nombre"), "Valida el nombre antes de leer archivos");
        comprobarInicioFallido();
        pruebaSuperada("Archivo ausente y conservación de la partida anterior");

        escribirPalabras("");
        comprobarInicioFallido();
        escribirPalabras("\n  \n\t\n");
        comprobarInicioFallido();
        pruebaSuperada("Archivo vacío o con líneas vacías");

        escribirPalabras("PROGRAMACIÓN\n123\n");
        comprobarInicioFallido();
        pruebaSuperada("Archivo sin palabras válidas");

        escribirPalabras("java\n");
        try (RandomAccessFile archivo = new RandomAccessFile(archivoPalabras, "rw");
             FileLock bloqueo = archivo.getChannel().lock()) {
            comprobar(bloqueo.isValid(), "Bloqueo de palabras adquirido");
            comprobarInicioFallido();
        }
        pruebaSuperada("Archivo de palabras inaccesible por bloqueo real");

        nuevaPartida();
        comprobar(textoCasillas().equals("____"), "Reintento lee la nueva palabra java");
        comprobar(lblIntentos.getText().equals("Intentos restantes: 6 de 6"), "Reintento restablece intentos");
        teclear("JAVA");
        comprobar(lblResultado.getText().equals("Victoria. Palabra: java"), "Reintento permite jugar y terminar");
        pruebaSuperada("Corregir el archivo y reintentar sin reiniciar la aplicación");
    }

    private void probarPalabrasOriginales() throws IOException {
        String rutaOriginal = System.getProperty("hangman.palabrasOriginales");
        comprobar(rutaOriginal != null, "El ejecutor proporciona la ruta original solo para lectura");
        List<String> palabras = Files.readAllLines(new File(rutaOriginal).toPath(), StandardCharsets.UTF_8);
        int palabrasProbadas = 0;
        for (int i = 0; i < palabras.size(); i++) {
            String palabra = palabras.get(i).trim();
            if (!palabra.isEmpty()) {
                escribirPalabras(palabra + "\n");
                nuevaPartida();
                comprobar(hboxCasillas.getChildren().size() == palabra.length(), "Casillas según longitud leída");
                comprobarContenidoVisible();
                for (int j = 0; j < hboxCasillas.getChildren().size(); j++) {
                    Node casilla = hboxCasillas.getChildren().get(j);
                    comprobar(casilla.localToScene(casilla.getBoundsInLocal()).getMinX() >= 0
                                    && casilla.localToScene(casilla.getBoundsInLocal()).getMaxX() <= escena.getWidth(),
                            "Cada casilla cabe dentro de la ventana");
                }
                teclear(palabra);
                comprobar(lblResultado.getText().equals("Victoria. Palabra: " + palabra), "La palabra del archivo es jugable");
                comprobar(textoCasillas().equals(palabra), "Palabra completa revelada");
                comprobarContenidoVisible();
                palabrasProbadas++;
            }
        }
        comprobar(palabrasProbadas > 0, "Se comprobaron las palabras originales");
        System.out.println("Palabras originales probadas en archivos aislados: " + palabrasProbadas);
        pruebaSuperada("Jugar todas las palabras originales y comprobar las largas");
    }

    private void probarPartidaAbandonada() throws IOException {
        escribirPalabras("palabra\n");
        String historialAntes = contenidoHistorial();
        nuevaPartida();
        teclear("az");
        nuevaPartida();
        comprobar(contenidoHistorial().equals(historialAntes), "Partida incompleta no se guarda al reiniciar");
        comprobar(textoCasillas().equals("_______"), "Reinicio vuelve a ocultar todas las casillas");
        pruebaSuperada("Reiniciar sin guardar partidas incompletas");
    }

    private void probarNombreUtf8() throws IOException {
        txtNombre.setText("Ángela Muñoz");
        btnNuevaPartida.fire();
        teclear("palbr");
        comprobar(contenidoHistorial().contains("Ángela Muñoz,palabra,Victoria,0"), "Nombre guardado correctamente en UTF-8");
        consultarHistorial("Ángela Muñoz,palabra,Victoria,0");
        pruebaSuperada("Guardar y mostrar nombres con tildes y ñ");
    }

    private void probarFalloDeGuardado() throws IOException {
        for (int i = 0; i < 2; i++) {
            nuevaPartida();
            String historialAntes = contenidoHistorial();
            try (RandomAccessFile archivo = new RandomAccessFile(archivoHistorial, "rw");
                 FileLock bloqueo = archivo.getChannel().lock()) {
                comprobar(bloqueo.isValid(), "Bloqueo de historial adquirido");
                if (i == 0) {
                    teclear("palbr");
                    comprobar(lblResultado.getText().startsWith("Victoria"), "Victoria visible al fallar el guardado");
                } else {
                    teclear("zxqvnm");
                    comprobar(lblResultado.getText().startsWith("Derrota"), "Derrota visible al fallar el guardado");
                }
                comprobar(lblMensaje.getText().contains("No se pudo guardar"), "El fallo se informa al usuario");
                comprobar(textoCasillas().equals("palabra"), "Se revela la palabra a pesar del fallo");
                comprobarContenidoVisible();
            }
            comprobar(contenidoHistorial().equals(historialAntes), "El fallo no altera los registros anteriores");
            comprobarFinalCongelado();
            consultarHistorial("Ángela Muñoz");
            comprobar(contenidoHistorial().equals(historialAntes), "No hay reintentos automáticos después del fallo");
        }
        pruebaSuperada("Mantener Victoria y Derrota al fallar el guardado, sin reintentos");
    }

    private void probarErroresDeHistorial() throws IOException {
        String historialAntes = contenidoHistorial();
        try (RandomAccessFile archivo = new RandomAccessFile(archivoHistorial, "rw");
             FileLock bloqueo = archivo.getChannel().lock()) {
            comprobar(bloqueo.isValid(), "Bloqueo para consulta adquirido");
            consultarHistorial("No se pudo leer historial.txt");
        }
        comprobar(contenidoHistorial().equals(historialAntes), "El error de consulta no altera los registros");
        try {
            Files.writeString(archivoHistorial.toPath(), "", StandardCharsets.UTF_8);
            consultarHistorial("No hay partidas guardadas.");
        } finally {
            Files.writeString(archivoHistorial.toPath(), historialAntes, StandardCharsets.UTF_8);
        }
        pruebaSuperada("Distinguir historial vacío e historial inaccesible en la interfaz");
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

    private void comprobarFinalCongelado() throws IOException {
        String historialAntes = contenidoHistorial();
        String resultadoAntes = lblResultado.getText();
        String mensajeAntes = lblMensaje.getText();
        String intentosAntes = lblIntentos.getText();
        String casillasAntes = textoCasillas();
        teclear("aZ1# ");
        comprobar(lblResultado.getText().equals(resultadoAntes), "Resultado final conservado");
        comprobar(lblMensaje.getText().equals(mensajeAntes), "Mensaje final conservado");
        comprobar(lblIntentos.getText().equals(intentosAntes), "Intentos finales conservados");
        comprobar(textoCasillas().equals(casillasAntes), "Palabra final conservada");
        comprobar(contenidoHistorial().equals(historialAntes), "Teclas posteriores no agregan registros");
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
