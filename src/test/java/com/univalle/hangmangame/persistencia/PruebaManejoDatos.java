package com.univalle.hangmangame.persistencia;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

/** Ejecutar main. Todos los archivos que modifica pertenecen a una carpeta temporal. */
public class PruebaManejoDatos {
    private static int comprobaciones;
    private static int pruebas;

    public static void main(String[] args) throws Exception {
        File directorio = Files.createTempDirectory("hangman-datos-").toFile();
        File palabras = new File(directorio, "palabras.txt");
        File historial = new File(directorio, "historial.txt");
        ManejoDatos datos = new ManejoDatos(directorio);
        System.out.println("Archivos de prueba: " + directorio);

        comprobar(datos.leerHistorial().isEmpty(), "Historial inexistente devuelve texto vacío");
        comprobar(!historial.exists(), "Consultar no crea historial");
        pruebaSuperada("Consultar historial inexistente");

        esperarErrorPalabras(datos);
        pruebaSuperada("Rechazar palabras.txt ausente");

        escribir(palabras, "");
        esperarErrorPalabras(datos);
        escribir(palabras, "\n  \r\n\t\n");
        esperarErrorPalabras(datos);
        pruebaSuperada("Rechazar archivo vacío y líneas vacías");

        String[] invalidas = {"JAVA", "programación", "dos palabras", "java2", "_", "java\nPython"};
        for (int i = 0; i < invalidas.length; i++) {
            escribir(palabras, invalidas[i]);
            esperarErrorPalabras(datos);
        }
        pruebaSuperada("Informar líneas que incumplen el formato");

        escribir(palabras, "\n palabra \n\n");
        comprobar(datos.seleccionarPalabra().equals("palabra"), "Archivo con una sola palabra");
        pruebaSuperada("Leer una palabra e ignorar líneas vacías");

        escribir(palabras, "ciberseguridad\n");
        comprobar(datos.seleccionarPalabra().equals("ciberseguridad"), "Vuelve a leer un archivo modificado");
        pruebaSuperada("Detectar cambios entre partidas");

        escribir(palabras, "java\npython\nñandu\n");
        for (int i = 0; i < 100; i++) {
            String seleccionada = datos.seleccionarPalabra();
            comprobar(seleccionada.equals("java") || seleccionada.equals("python")
                    || seleccionada.equals("ñandu"), "La selección pertenece al archivo");
        }
        pruebaSuperada("Seleccionar posiciones válidas con Random");

        escribir(palabras, "\uFEFFjava\n");
        comprobar(datos.seleccionarPalabra().equals("java"), "Admite marca UTF-8 al comienzo");
        pruebaSuperada("Leer UTF-8 con marca de editor");

        // En Windows, el bloqueo exclusivo impide la lectura desde otro manejador.
        try (RandomAccessFile archivo = new RandomAccessFile(palabras, "rw");
             FileLock bloqueo = archivo.getChannel().lock()) {
            comprobar(bloqueo.isValid(), "Bloqueo exclusivo adquirido");
            esperarErrorPalabras(datos);
        }
        comprobar(datos.seleccionarPalabra().equals("java"), "Se puede reintentar al liberar el archivo");
        pruebaSuperada("Detectar archivo bloqueado y recuperarse");

        datos.guardarPartida("Ángela Muñoz", "java", "Victoria", 2);
        comprobar(historial.isFile(), "Crea automáticamente historial.txt");
        List<String> registros = Files.readAllLines(historial.toPath(), StandardCharsets.UTF_8);
        comprobar(registros.size() == 1, "Una línea para la primera partida");
        comprobar(registros.get(0).equals("Ángela Muñoz,java,Victoria,2"), "Victoria y nombre en UTF-8");
        pruebaSuperada("Crear historial y guardar una victoria");

        datos.guardarPartida("Luis", "python", "Derrota", 6);
        registros = Files.readAllLines(historial.toPath(), StandardCharsets.UTF_8);
        comprobar(registros.size() == 2, "Dos partidas producen dos líneas");
        comprobar(registros.get(0).equals("Ángela Muñoz,java,Victoria,2"), "Conserva la primera línea");
        comprobar(registros.get(1).equals("Luis,python,Derrota,6"), "Formato correcto de derrota");
        pruebaSuperada("Anexar derrota sin sobrescribir registros");

        String antes = Files.readString(historial.toPath(), StandardCharsets.UTF_8);
        for (int i = 0; i < 5; i++) {
            String leido = datos.leerHistorial();
            comprobar(leido.contains("Ángela Muñoz,java,Victoria,2")
                    && leido.contains("Luis,python,Derrota,6"), "Lee todos los registros");
        }
        comprobar(Files.readString(historial.toPath(), StandardCharsets.UTF_8).equals(antes), "Leer nunca escribe");
        pruebaSuperada("Consultar varias veces sin duplicar registros");

        escribir(historial, "Sara,java,Victoria,0");
        datos.guardarPartida("Luis", "python", "Derrota", 6);
        registros = Files.readAllLines(historial.toPath(), StandardCharsets.UTF_8);
        comprobar(registros.size() == 2 && registros.get(0).equals("Sara,java,Victoria,0"),
                "No une dos registros cuando faltaba el salto final");
        pruebaSuperada("Respetar un historial editado sin salto final");

        antes = Files.readString(historial.toPath(), StandardCharsets.UTF_8);
        try (RandomAccessFile archivo = new RandomAccessFile(historial, "rw");
             FileLock bloqueo = archivo.getChannel().lock()) {
            comprobar(bloqueo.isValid(), "Historial bloqueado");
            boolean lecturaRechazada = false;
            try {
                datos.leerHistorial();
            } catch (IOException excepcion) {
                lecturaRechazada = true;
                comprobar(excepcion.getCause() != null, "Se conserva la causa de lectura");
            }
            comprobar(lecturaRechazada, "No confunde historial inaccesible con inexistente");
            boolean escrituraRechazada = false;
            try {
                datos.guardarPartida("Ana", "java", "Victoria", 0);
            } catch (IOException excepcion) {
                escrituraRechazada = true;
                comprobar(excepcion.getCause() != null, "Se conserva la causa de escritura");
            }
            comprobar(escrituraRechazada, "Informa fallo de escritura");
        }
        comprobar(Files.readString(historial.toPath(), StandardCharsets.UTF_8).equals(antes),
                "El fallo no modifica el historial anterior");
        pruebaSuperada("Distinguir fallos de lectura y escritura del historial");

        String[] nombresInvalidos = {"Ana,Luis", "Ana\nLuis", "Ana\rLuis", "", null};
        for (int i = 0; i < nombresInvalidos.length; i++) {
            boolean rechazado = false;
            try {
                datos.guardarPartida(nombresInvalidos[i], "java", "Victoria", 0);
            } catch (IOException excepcion) {
                rechazado = true;
            }
            comprobar(rechazado, "Rechaza campos que rompen el formato");
        }
        comprobar(Files.readString(historial.toPath(), StandardCharsets.UTF_8).equals(antes),
                "Datos inválidos no escriben registros");
        pruebaSuperada("Proteger un registro por línea");

        escribir(historial, "");
        comprobar(datos.leerHistorial().isEmpty(), "Historial vacío devuelve texto vacío");
        pruebaSuperada("Consultar historial vacío");

        System.out.println("Resultado: " + pruebas + " pruebas de persistencia y "
                + comprobaciones + " comprobaciones correctas.");
    }

    private static void escribir(File archivo, String contenido) throws IOException {
        Files.writeString(archivo.toPath(), contenido, StandardCharsets.UTF_8);
    }

    private static void esperarErrorPalabras(ManejoDatos datos) {
        boolean rechazado = false;
        try {
            datos.seleccionarPalabra();
        } catch (IOException excepcion) {
            rechazado = true;
            comprobar(!excepcion.getMessage().isEmpty(), "Error de palabras con explicación");
        }
        comprobar(rechazado, "No selecciona palabra ni usa respaldo ante un error");
    }

    private static void comprobar(boolean condicion, String descripcion) {
        if (!condicion) {
            throw new AssertionError("FALLÓ: " + descripcion);
        }
        comprobaciones++;
    }

    private static void pruebaSuperada(String descripcion) {
        pruebas++;
        System.out.println("OK " + pruebas + ": " + descripcion);
    }
}
