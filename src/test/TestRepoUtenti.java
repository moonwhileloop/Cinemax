package test;

import model.Utente;
import repository.RepoUtenti;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Classe di test per verificare il corretto funzionamento
 * delle operazioni di ricerca e verifica delle password
 * nella repository degli utenti.
 *
 * @author Martina
 * @version 1.0
 */
public class TestRepoUtenti {

    public static void main(String[] args) {

        Path fileOriginale = Path.of("data/utenti.csv");
        Path fileTest = Path.of("data/utenti_test.csv");

        try {
            // Crea una copia del CSV originale
            Files.copy(fileOriginale, fileTest, StandardCopyOption.REPLACE_EXISTING);

            System.out.println("Copia del CSV creata correttamente.");

            // Inizializza la repository utilizzando il file di test
            RepoUtenti repo = new RepoUtenti(fileTest.toString());

            // Cerca Giulia nella repository
            Utente utente = repo.cercaPerUsername("gneri");

            if (utente != null) {

                // Test con password corretta
                boolean passwordCorretta = utente.verificaPassword("giulia123");

                // Test con password sbagliata
                boolean passwordErrata = utente.verificaPassword("password123");

                System.out.println("Password corretta: " + passwordCorretta);
                System.out.println("Password errata: " + passwordErrata);

            } else {
                System.out.println("Utente non trovato.");
            }

        } catch (IOException e) {
            System.out.println("Errore durante la preparazione del file di test.");
            e.printStackTrace();
        }
    }
}