package Util;

import java.util.Scanner;

public class InputUtil {

    public static String leggiTesto(Scanner scanner, String messaggio) {
        String testo;

        do {
            System.out.println(messaggio);
            testo = scanner.nextLine().trim();

            if (testo.isEmpty()) {
                System.out.println("Il campo non può essere vuoto.");
            }
        } while (testo.isEmpty());

        return testo;
    }

    public static int leggiIntero(Scanner scanner, String messaggio) {
        while (true) {
            System.out.println(messaggio);

            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Inserisci un numero intero valido.");
            }
        }
    }

    public static int leggiInteroPositivo(Scanner scanner, String messaggio) {
        int valore;

        do {
            valore = leggiIntero(scanner, messaggio);

            if (valore <= 0) {
                System.out.println("Il valore deve essere maggiore di zero.");
            }
        } while (valore <= 0);

        return valore;
    }

    public static double leggiPrezzo(Scanner scanner) {
        while (true) {
            System.out.print("Prezzo del biglietto (€): ");

            try {
                double prezzo = Double.parseDouble(
                        scanner.nextLine().trim().replace(',', '.')
                );

                if (Double.isFinite(prezzo) && prezzo > 0) {
                    return prezzo;
                }

                System.out.println("Il prezzo deve essere maggiore di zero.");

            } catch (NumberFormatException e) {
                System.out.println("Inserisci un prezzo valido.");
            }
        }
    }
}