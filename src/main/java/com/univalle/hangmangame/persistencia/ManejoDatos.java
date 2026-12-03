package com.univalle.hangmangame.persistencia;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Random;

public class ManejoDatos {

    private static final String ARCHIVO_PALABRAS = "palabras.txt";
    private static final String ARCHIVO_HISTORIAL = "historial.txt";

    private final File archivoPalabras;
    private final File archivoHistorial;

    public ManejoDatos() {
        // "." es el directorio desde el que se ejecuta la aplicación.
        this(new File("."));
    }

    // Permite comprobar la persistencia con una carpeta temporal independiente.
    public ManejoDatos(File directorio) {
        archivoPalabras = new File(directorio, ARCHIVO_PALABRAS);
        archivoHistorial = new File(directorio, ARCHIVO_HISTORIAL);
    }

    public String seleccionarPalabra() throws IOException {
        if (!archivoPalabras.exists()) {
            throw new IOException("No se encontró palabras.txt en el directorio de trabajo.");
        }
        if (!archivoPalabras.isFile() || !archivoPalabras.canRead()) {
            throw new IOException("No se puede leer palabras.txt. Revisa el archivo y sus permisos.");
        }

        // Se crea y se llena de nuevo en cada llamada: no guardamos una lista antigua.
        ArrayList<String> palabras = new ArrayList<>();
        try (BufferedReader lector = new BufferedReader(
                new FileReader(archivoPalabras, StandardCharsets.UTF_8))) {
            String linea;
            int numeroLinea = 0;
            while ((linea = lector.readLine()) != null) {
                numeroLinea++;
                // Algunos editores añaden esta marca al comienzo de un archivo UTF-8.
                if (numeroLinea == 1 && linea.startsWith("\uFEFF")) {
                    linea = linea.substring(1);
                }
                String palabra = linea.trim();
                if (!palabra.isEmpty()) {
                    if (!esPalabraValida(palabra)) {
                        throw new IOException("La línea " + numeroLinea
                                + " de palabras.txt debe contener una palabra en minúsculas y sin tildes.");
                    }
                    palabras.add(palabra);
                }
            }
        } catch (IOException excepcion) {
            throw new IOException("No se pudo leer palabras.txt: " + excepcion.getMessage(), excepcion);
        }

        if (palabras.isEmpty()) {
            throw new IOException("palabras.txt no contiene palabras válidas. Agrega al menos una palabra.");
        }
        Random aleatorio = new Random();
        int posicion = aleatorio.nextInt(palabras.size());
        return palabras.get(posicion);
    }

    private boolean esPalabraValida(String palabra) {
        if (palabra.isEmpty()) {
            return false;
        }
        for (int i = 0; i < palabra.length(); i++) {
            char letra = palabra.charAt(i);
            if ((letra < 'a' || letra > 'z') && letra != 'ñ') {
                return false;
            }
        }
        return true;
    }

    public void guardarPartida(String nombreJugador, String palabra, String resultado, int errores)
            throws IOException {
        // Protege el formato: un registro debe ocupar una sola línea y cuatro campos.
        if (nombreJugador == null || nombreJugador.trim().isEmpty() || nombreJugador.contains(",")
                || nombreJugador.contains("\n") || nombreJugador.contains("\r")
                || palabra == null || !esPalabraValida(palabra)
                || (!"Victoria".equals(resultado) && !"Derrota".equals(resultado))
                || errores < 0 || errores > 6
                || ("Victoria".equals(resultado) && errores == 6)
                || ("Derrota".equals(resultado) && errores != 6)) {
            throw new IOException("Los datos de la partida no tienen un formato válido para el historial.");
        }

        try {
            boolean agregarSalto = necesitaSaltoDeLinea();
            // true significa anexar: conserva el contenido anterior y crea el archivo si falta.
            try (BufferedWriter escritor = new BufferedWriter(
                    new FileWriter(archivoHistorial, StandardCharsets.UTF_8, true))) {
                if (agregarSalto) {
                    escritor.newLine();
                }
                escritor.write(nombreJugador + "," + palabra + "," + resultado + "," + errores);
                escritor.newLine();
            }
        } catch (IOException excepcion) {
            throw new IOException("No se pudo guardar historial.txt. Revisa los permisos y si otro programa lo está usando.",
                    excepcion);
        }
    }

    private boolean necesitaSaltoDeLinea() throws IOException {
        if (!archivoHistorial.exists() || archivoHistorial.length() == 0) {
            return false;
        }
        // También separa el nuevo registro si alguien editó el archivo y quitó el salto final.
        try (BufferedReader lector = new BufferedReader(
                new FileReader(archivoHistorial, StandardCharsets.UTF_8))) {
            int ultimo = -1;
            int caracter;
            while ((caracter = lector.read()) != -1) {
                ultimo = caracter;
            }
            return ultimo != '\n' && ultimo != '\r';
        }
    }

    public String leerHistorial() throws IOException {
        if (!archivoHistorial.exists()) {
            return "";
        }
        StringBuilder contenido = new StringBuilder();
        try (BufferedReader lector = new BufferedReader(
                new FileReader(archivoHistorial, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                contenido.append(linea).append(System.lineSeparator());
            }
        } catch (IOException excepcion) {
            throw new IOException("No se pudo leer historial.txt. Revisa el archivo y sus permisos.", excepcion);
        }
        return contenido.toString();
    }
}
