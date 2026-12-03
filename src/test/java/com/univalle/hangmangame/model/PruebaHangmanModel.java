package com.univalle.hangmangame.model;
public class PruebaHangmanModel {

    private static int comprobaciones = 0;
    private static int pruebas = 0;

    public static void main(String[] args) {
        probarInicio();
        probarLetraCorrecta();
        probarMultiplesApariciones();
        probarLetraIncorrecta();
        probarIncorrectaRepetida();
        probarCorrectaRepetida();
        probarMayusculas();
        probarCaracteresInvalidos();
        probarVictoria();
        probarDerrota();
        probarPartidaFinalizada();
        probarReinicio();
        probarIntentosRestantes();
        probarDatosInvalidos();
        probarCopiaDelArreglo();
        probarLetrasConTildeYEnie();

        System.out.println("Resultado: " + pruebas + " pruebas y "
                + comprobaciones + " comprobaciones correctas.");
    }

    private static void probarInicio() {
        HangmanModel modelo = new HangmanModel("  Ana  ", "  palabra  ");
        comprobar(modelo.getNombreJugador().equals("Ana"), "Nombre sin espacios exteriores");
        comprobar(modelo.getPalabraSecreta().equals("palabra"), "Palabra recibida");
        comprobar(new String(modelo.getPalabraDescubierta()).equals("_______"), "Una casilla por letra");
        comprobar(modelo.getErrores() == 0, "Inicio sin errores");
        comprobar(modelo.getIntentosRestantes() == 6, "Seis intentos iniciales");
        comprobar(modelo.isPartidaActiva(), "Inicio activo");
        comprobar(!modelo.verificarVictoria() && !modelo.verificarDerrota(), "Inicio sin resultado final");
        pruebaSuperada("Inicializar una partida");
    }

    private static void probarLetraCorrecta() {
        HangmanModel modelo = new HangmanModel("Ana", "palabra");
        comprobar(modelo.manejoLetras('p') == 1, "Letra con una aparición");
        comprobar(new String(modelo.getPalabraDescubierta()).equals("p______"), "Posición correcta");
        comprobar(modelo.getErrores() == 0 && modelo.getIntentosRestantes() == 6, "Acierto sin penalización");
        pruebaSuperada("Introducir una letra correcta");
    }

    private static void probarMultiplesApariciones() {
        HangmanModel modelo = new HangmanModel("Ana", "palabra");
        comprobar(modelo.manejoLetras('a') == 3, "Tres apariciones de a");
        comprobar(new String(modelo.getPalabraDescubierta()).equals("_a_a__a"), "Todas las posiciones de a");
        comprobar(modelo.getErrores() == 0, "Múltiples aciertos sin errores");
        pruebaSuperada("Revelar múltiples apariciones");
    }

    private static void probarLetraIncorrecta() {
        HangmanModel modelo = new HangmanModel("Ana", "palabra");
        comprobar(modelo.manejoLetras('x') == 0, "Letra incorrecta retorna cero");
        comprobar(modelo.getErrores() == 1 && modelo.getIntentosRestantes() == 5, "Un solo error");
        comprobar(new String(modelo.getPalabraDescubierta()).equals("_______"), "Sin posiciones reveladas");
        comprobar(modelo.isPartidaActiva(), "Continúa tras un error");
        pruebaSuperada("Introducir una letra incorrecta");
    }

    private static void probarIncorrectaRepetida() {
        HangmanModel modelo = new HangmanModel("Ana", "palabra");
        modelo.manejoLetras('x');
        comprobar(modelo.manejoLetras('x') == -3, "Incorrecta repetida");
        comprobar(modelo.manejoLetras('X') == -3, "Incorrecta repetida en mayúscula");
        comprobar(modelo.getErrores() == 1 && modelo.getIntentosRestantes() == 5, "Repetir no resta intentos");
        pruebaSuperada("Repetir una letra incorrecta");
    }

    private static void probarCorrectaRepetida() {
        HangmanModel modelo = new HangmanModel("Ana", "palabra");
        modelo.manejoLetras('a');
        comprobar(modelo.manejoLetras('a') == -3, "Correcta repetida");
        comprobar(modelo.manejoLetras('A') == -3, "Correcta repetida en mayúscula");
        comprobar(new String(modelo.getPalabraDescubierta()).equals("_a_a__a"), "Casillas conservadas");
        comprobar(modelo.getErrores() == 0 && modelo.getIntentosRestantes() == 6, "Repetir acierto no penaliza");
        pruebaSuperada("Repetir una letra correcta");
    }

    private static void probarMayusculas() {
        HangmanModel modelo = new HangmanModel("Ana", "PaLaBrA");
        comprobar(modelo.getPalabraSecreta().equals("palabra"), "Palabra convertida a minúsculas");
        comprobar(modelo.manejoLetras('A') == 3, "Entrada mayúscula aceptada");
        comprobar(new String(modelo.getPalabraDescubierta()).equals("_a_a__a"), "Casillas en minúsculas");
        pruebaSuperada("Convertir mayúsculas");
    }

    private static void probarCaracteresInvalidos() {
        HangmanModel modelo = new HangmanModel("Ana", "casa");
        char[] invalidos = {'1', '#', ' ', '_', '\n', '\t'};
        for (int i = 0; i < invalidos.length; i++) {
            comprobar(modelo.manejoLetras(invalidos[i]) == -2, "Carácter inválido rechazado");
            comprobar(modelo.manejoLetras(invalidos[i]) == -2, "Carácter inválido no se registra como usado");
            comprobar(modelo.getErrores() == 0 && modelo.getIntentosRestantes() == 6, "Inválido sin penalización");
            comprobar(new String(modelo.getPalabraDescubierta()).equals("____"), "Inválido sin revelar casillas");
            comprobar(modelo.isPartidaActiva(), "Inválido no termina la partida");
        }
        pruebaSuperada("Rechazar números y símbolos");
    }

    private static void probarVictoria() {
        HangmanModel modelo = new HangmanModel("Ana", "casa");
        modelo.manejoLetras('x');
        modelo.manejoLetras('c');
        modelo.manejoLetras('s');
        comprobar(!modelo.verificarVictoria() && modelo.isPartidaActiva(), "No gana con casillas ocultas");
        comprobar(modelo.manejoLetras('a') == 2, "La última letra devuelve sus apariciones");
        comprobar(new String(modelo.getPalabraDescubierta()).equals("casa"), "Palabra completamente descubierta");
        comprobar(modelo.verificarVictoria() && !modelo.verificarDerrota(), "Victoria detectada");
        comprobar(!modelo.isPartidaActiva(), "Victoria desactiva la partida");
        comprobar(modelo.getErrores() == 1 && modelo.getIntentosRestantes() == 5, "Victoria conserva errores");

        HangmanModel corta = new HangmanModel("Ana", "a");
        comprobar(corta.manejoLetras('a') == 1 && corta.verificarVictoria(), "Victoria con palabra de una letra");
        comprobar(!corta.isPartidaActiva(), "Palabra de una letra también termina");
        pruebaSuperada("Conseguir una victoria");
    }

    private static void probarDerrota() {
        HangmanModel modelo = new HangmanModel("Ana", "casa");
        modelo.manejoLetras('a');
        char[] incorrectas = {'b', 'd', 'f', 'g', 'h', 'j'};
        for (int i = 0; i < incorrectas.length; i++) {
            comprobar(modelo.manejoLetras(incorrectas[i]) == 0, "Nuevo error devuelve cero");
            comprobar(modelo.getErrores() == i + 1, "Contador de errores consecutivos");
            comprobar(modelo.getIntentosRestantes() == 5 - i, "Intentos después de cada error");
            comprobar(modelo.verificarDerrota() == (i == 5), "Derrota solamente al sexto error");
            comprobar(modelo.isPartidaActiva() == (i < 5), "Actividad hasta el quinto error");
        }
        comprobar(!modelo.verificarVictoria(), "Derrota no es victoria");
        comprobar(modelo.getPalabraSecreta().equals("casa"), "Palabra disponible al perder");
        comprobar(new String(modelo.getPalabraDescubierta()).equals("_a_a"), "Conserva las letras acertadas");
        pruebaSuperada("Conseguir una derrota al sexto error");
    }

    private static void probarPartidaFinalizada() {
        HangmanModel ganada = new HangmanModel("Ana", "a");
        ganada.manejoLetras('a');
        HangmanModel perdida = new HangmanModel("Luis", "a");
        char[] incorrectas = {'b', 'c', 'd', 'e', 'f', 'g'};
        for (int i = 0; i < incorrectas.length; i++) {
            perdida.manejoLetras(incorrectas[i]);
        }
        HangmanModel[] terminadas = {ganada, perdida};
        char[] entradas = {'a', 'z', 'b', '1', '#'};
        for (int i = 0; i < terminadas.length; i++) {
            HangmanModel modelo = terminadas[i];
            int erroresAntes = modelo.getErrores();
            int intentosAntes = modelo.getIntentosRestantes();
            String casillasAntes = new String(modelo.getPalabraDescubierta());
            for (int j = 0; j < entradas.length; j++) {
                comprobar(modelo.manejoLetras(entradas[j]) == -1, "Cualquier jugada posterior retorna -1");
                comprobar(modelo.getErrores() == erroresAntes, "Errores congelados");
                comprobar(modelo.getIntentosRestantes() == intentosAntes, "Intentos congelados");
                comprobar(new String(modelo.getPalabraDescubierta()).equals(casillasAntes), "Casillas congeladas");
                comprobar(!modelo.isPartidaActiva(), "La partida continúa inactiva");
                comprobar(modelo.verificarVictoria() == (i == 0), "Victoria conservada");
                comprobar(modelo.verificarDerrota() == (i == 1), "Derrota conservada");
            }
        }
        pruebaSuperada("Impedir jugadas después del final");
    }

    private static void probarReinicio() {
        HangmanModel modelo = new HangmanModel("Ana", "palabra");
        modelo.manejoLetras('a');
        modelo.manejoLetras('x');
        modelo.iniciarPartida("Luis", "casa");
        comprobar(modelo.getNombreJugador().equals("Luis"), "Reinicio cambia el jugador");
        comprobar(modelo.getPalabraSecreta().equals("casa"), "Reinicio cambia la palabra");
        comprobar(new String(modelo.getPalabraDescubierta()).equals("____"), "Reinicio cambia y oculta las casillas");
        comprobar(modelo.getErrores() == 0 && modelo.getIntentosRestantes() == 6, "Reinicio limpia errores");
        comprobar(modelo.isPartidaActiva(), "Reinicio activo");
        comprobar(modelo.manejoLetras('a') == 2, "Puede volver a probar un acierto anterior");
        comprobar(modelo.manejoLetras('x') == 0, "Puede volver a probar un error anterior");
        modelo.manejoLetras('c');
        modelo.manejoLetras('s');
        comprobar(modelo.verificarVictoria(), "Victoria antes del segundo reinicio");
        modelo.iniciarPartida("Sara", "sol");
        comprobar(modelo.isPartidaActiva() && !modelo.verificarVictoria(), "Reinicio después de ganar");
        char[] incorrectas = {'b', 'c', 'd', 'f', 'g', 'h'};
        for (int i = 0; i < incorrectas.length; i++) {
            modelo.manejoLetras(incorrectas[i]);
        }
        comprobar(modelo.verificarDerrota(), "Derrota antes del tercer reinicio");
        modelo.iniciarPartida("Ana", "tren");
        comprobar(modelo.isPartidaActiva() && !modelo.verificarDerrota(), "Reinicio después de perder");
        comprobar(modelo.getErrores() == 0 && modelo.getIntentosRestantes() == 6, "Intentos recuperados tras derrota");
        comprobar(new String(modelo.getPalabraDescubierta()).equals("____"), "Casillas restablecidas tras derrota");
        comprobar(modelo.manejoLetras('b') == 0, "Letras probadas borradas tras derrota");
        pruebaSuperada("Reiniciar desde partida activa, victoria y derrota");
    }

    private static void probarIntentosRestantes() {
        HangmanModel modelo = new HangmanModel("Ana", "sol");
        comprobar(modelo.getIntentosRestantes() == 6, "Intentos iniciales");
        char[] incorrectas = {'a', 'b', 'c', 'd', 'e', 'f'};
        for (int i = 0; i < incorrectas.length; i++) {
            if (i < 5) {
                comprobar(modelo.manejoLetras('?') == -2, "Inválido entre errores");
            }
            modelo.manejoLetras(incorrectas[i]);
            comprobar(modelo.getIntentosRestantes() == 6 - modelo.getErrores(), "Intentos igual a seis menos errores");
            comprobar(modelo.getIntentosRestantes() >= 0, "Intentos nunca negativos");
            if (i < 5) {
                comprobar(modelo.manejoLetras(incorrectas[i]) == -3, "Repetida entre errores");
                comprobar(modelo.getIntentosRestantes() == 5 - i, "Repetida conserva intentos restantes");
            }
        }
        comprobar(modelo.manejoLetras('z') == -1 && modelo.getIntentosRestantes() == 0, "No baja de cero al terminar");
        pruebaSuperada("Comprobar intentos restantes");
    }

    private static void probarDatosInvalidos() {
        String[] nombresInvalidos = {null, "", "   ", "\t\n", "Ana,Luis", ","};
        for (int i = 0; i < nombresInvalidos.length; i++) {
            comprobarInicioInvalido(nombresInvalidos[i], "casa");
        }
        String[] palabrasInvalidas = {null, "", "   ", "\t\n", "dos palabras", "java2", "hola!", "a-b", "a_b"};
        for (int i = 0; i < palabrasInvalidas.length; i++) {
            comprobarInicioInvalido("Ana", palabrasInvalidas[i]);
        }
        pruebaSuperada("Rechazar datos iniciales inválidos sin alterar una partida existente");
    }

    private static void comprobarInicioInvalido(String nombre, String palabra) {
        boolean rechazado = false;
        try {
            new HangmanModel(nombre, palabra);
        } catch (IllegalArgumentException excepcion) {
            rechazado = true;
        }
        comprobar(rechazado, "Constructor rechaza datos inválidos");

        HangmanModel modelo = new HangmanModel("Sara", "casa");
        modelo.manejoLetras('c');
        modelo.manejoLetras('x');
        rechazado = false;
        try {
            modelo.iniciarPartida(nombre, palabra);
        } catch (IllegalArgumentException excepcion) {
            rechazado = true;
        }
        comprobar(rechazado, "Reinicio rechaza datos inválidos");
        comprobar(modelo.getNombreJugador().equals("Sara"), "Reinicio inválido conserva jugador");
        comprobar(modelo.getPalabraSecreta().equals("casa"), "Reinicio inválido conserva palabra");
        comprobar(new String(modelo.getPalabraDescubierta()).equals("c___"), "Reinicio inválido conserva casillas");
        comprobar(modelo.getErrores() == 1 && modelo.getIntentosRestantes() == 5, "Reinicio inválido conserva contadores");
        comprobar(modelo.isPartidaActiva(), "Reinicio inválido conserva actividad");
        comprobar(modelo.manejoLetras('c') == -3 && modelo.manejoLetras('x') == -3, "Reinicio inválido conserva letras usadas");
    }

    private static void probarCopiaDelArreglo() {
        HangmanModel modelo = new HangmanModel("Ana", "sol");
        char[] copia = modelo.getPalabraDescubierta();
        copia[0] = 's';
        copia[1] = 'o';
        copia[2] = 'l';
        comprobar(new String(modelo.getPalabraDescubierta()).equals("___"), "Cambiar la copia no revela el original");
        comprobar(!modelo.verificarVictoria() && modelo.isPartidaActiva(), "La copia no puede provocar una victoria");
        char[] otraCopia = modelo.getPalabraDescubierta();
        modelo.manejoLetras('s');
        comprobar(new String(otraCopia).equals("___"), "La copia anterior no cambia al jugar");
        comprobar(new String(modelo.getPalabraDescubierta()).equals("s__"), "La jugada sí actualiza el original");
        pruebaSuperada("Proteger el arreglo interno mediante una copia");
    }

    private static void probarLetrasConTildeYEnie() {
        HangmanModel modelo = new HangmanModel("Ángela", "NIÑÓ");
        comprobar(modelo.getPalabraSecreta().equals("niñó"), "Minúsculas con ñ y tilde");
        comprobar(modelo.manejoLetras('Ñ') == 1, "Ñ se reconoce como ñ");
        comprobar(modelo.manejoLetras('ñ') == -3, "Ñ y ñ son la misma letra probada");
        comprobar(modelo.manejoLetras('Ó') == 1, "Vocal acentuada mayúscula");
        comprobar(modelo.manejoLetras('o') == 0, "La tilde no se elimina: o y ó son distintas");
        modelo.manejoLetras('n');
        modelo.manejoLetras('i');
        comprobar(modelo.verificarVictoria() && !modelo.isPartidaActiva(), "Palabra con letras acentuadas se puede ganar");
        pruebaSuperada("Mantener el reconocimiento de letras con ñ y tildes");
    }

    // Si una condición falla, detenemos la ejecución y mostramos la causa.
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
