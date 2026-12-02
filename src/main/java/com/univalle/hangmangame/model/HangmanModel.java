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

        this.nombreJugador = nombreJugador;
        this.palabraSecreta = palabraSecreta;
        this.palabraDescubierta = new char[palabraSecreta.length()];

        for (int i = 0; i < palabraDescubierta.length; i++) {
            palabraDescubierta[i] = '_';
        }

        this.letrasProbadas = new HashSet<>();
        this.errores = 0;
        this.partidaActiva = true;
    }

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

        return repetidas;
    }
}