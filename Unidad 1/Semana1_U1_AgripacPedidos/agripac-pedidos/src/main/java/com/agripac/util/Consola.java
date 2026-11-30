package com.agripac.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Scanner;

/** Utilidades para leer datos por consola con validación básica. */
public final class Consola {

    private static final Scanner SC = new Scanner(System.in);

    private Consola() {}

    public static String texto(String mensaje) {
        System.out.print(mensaje);
        return SC.nextLine().trim();
    }

    public static int entero(String mensaje) {
        while (true) {
            try {
                return Integer.parseInt(texto(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("  Ingrese un número entero válido.");
            }
        }
    }

    public static long largo(String mensaje) {
        while (true) {
            try {
                return Long.parseLong(texto(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("  Ingrese un número válido.");
            }
        }
    }

    public static BigDecimal decimal(String mensaje) {
        while (true) {
            try {
                return new BigDecimal(texto(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("  Ingrese un valor decimal válido (ej. 500).");
            }
        }
    }

    /** Fecha en formato AAAA-MM-DD. */
    public static java.time.LocalDate fecha(String mensaje) {
        while (true) {
            try {
                return LocalDate.parse(texto(mensaje));
            } catch (Exception e) {
                System.out.println("  Use el formato AAAA-MM-DD (ej. 2026-11-15).");
            }
        }
    }
}
