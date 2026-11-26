package com.fer.aula10_webservice.util;

public final class Validador {
    private Validador() { }

    // Evita IDs vazios, negativos e valores não numéricos.
    public static int id(String texto) {
        try {
            int id = Integer.parseInt(texto.trim());
            return id > 0 ? id : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
