package com.univalle.hangmangame.model;

import java.util.Set;
import java.util.HashSet;

public class HangmanModel {

    private String nombreJugador;
    private String palabraSecreta;
    private char[] palabraDescubierta;
    private Set<Character> letrasProbadas;
    private int errores;
    private boolean partidaActiva;
    private static final int ERRORES_MAX = 6;

    public HangmanModel(String nombreJugador, String palabraSecreta) {
        iniciarPartida(nombreJugador, palabraSecreta);
    }

    public void iniciarPartida(String nombreJugador, String palabraSecreta) {
        validarNombreJugador(nombreJugador);

        if (palabraSecreta == null || palabraSecreta.trim().isEmpty()) {
            throw new IllegalArgumentException("La palabra secreta no puede estar vacía.");
        }

        char[] letrasPalabra = palabraSecreta.trim().toCharArray();
        for (int i = 0; i < letrasPalabra.length; i++) {
            if (!Character.isLetter(letrasPalabra[i])) {
                throw new IllegalArgumentException("La palabra secreta debe contener únicamente letras.");
            }
            letrasPalabra[i] = Character.toLowerCase(letrasPalabra[i]);
        }

        this.nombreJugador = nombreJugador.trim();
        this.palabraSecreta = new String(letrasPalabra);
        this.palabraDescubierta = new char[this.palabraSecreta.length()];

        for (int i = 0; i < palabraDescubierta.length; i++) {
            palabraDescubierta[i] = '_';
        }

        this.letrasProbadas = new HashSet<>();
        this.errores = 0;
        this.partidaActiva = true;
    }

    // Se reutiliza antes de leer palabras.txt, sin crear ni modificar una partida.
    public static void validarNombreJugador(String nombreJugador) {
        if (nombreJugador == null || nombreJugador.trim().isEmpty()
                || nombreJugador.contains(",")) {
            throw new IllegalArgumentException("El nombre debe tener contenido y no incluir comas.");
        }
    }

    // Retorna -1: inactiva, -2: inválida, -3: usada, 0: error, positivo: apariciones.
    public int manejoLetras(char letra) {
        if (!partidaActiva) {
            return -1;
        }

        letra = Character.toLowerCase(letra);

        if (!Character.isLetter(letra)) {
            return -2;
        }

        if (letrasProbadas.contains(letra)) {
            return -3;
        }

        letrasProbadas.add(letra);
        int repetidas = 0;

        for (int i = 0; i < palabraSecreta.length(); i++) {

            if (palabraSecreta.charAt(i) == letra) {

                palabraDescubierta[i] = letra;
                repetidas++;
            }
        }
        if (repetidas == 0) {
            errores++;
        }

        // La última jugada conserva su resultado, pero bloquea las siguientes.
        if (verificarVictoria() || verificarDerrota()) {
            partidaActiva = false;
        }

        return repetidas;
    }

    public boolean verificarVictoria() {
        for (int i = 0; i < palabraDescubierta.length; i++) {
            if (palabraDescubierta[i] == '_') {
                return false;
            }
        }
        return true;
    }

    public boolean verificarDerrota() {
        return errores >= ERRORES_MAX;
    }

    public String getNombreJugador() {
        return nombreJugador;
    }

    public String getPalabraSecreta() {
        return palabraSecreta;
    }

    public char[] getPalabraDescubierta() {
        // Entregamos una copia para que otra clase no pueda alterar las casillas.
        char[] copia = new char[palabraDescubierta.length];
        for (int i = 0; i < palabraDescubierta.length; i++) {
            copia[i] = palabraDescubierta[i];
        }
        return copia;
    }

    public int getErrores() {
        return errores;
    }

    public int getIntentosRestantes() {
        return ERRORES_MAX - errores;
    }

    public boolean isPartidaActiva() {
        return partidaActiva;
    }
}
