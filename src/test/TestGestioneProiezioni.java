
package test;

import repository.RepoProiezioni;
import repository.RepoPrenotazioni;
import repository.RepoUtenti;
import service.GestioneProiezioni;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Scanner;

public class TestGestioneProiezioni {

    public static void main(String[] args) {

        Path fileOriginaleProiezioni = Path.of("data/proiezioni.csv");
        Path fileTestProiezioni = Path.of("data/proiezioni_test.csv");

        Path fileOriginalePrenotazioni = Path.of("data/prenotazioni.csv");
        Path fileTestPrenotazioni = Path.of("data/prenotazioni_test.csv");

        try {

            // Copia i CSV originali per non modificarli durante i test.
            Files.copy(
                    fileOriginaleProiezioni,
                    fileTestProiezioni,
                    StandardCopyOption.REPLACE_EXISTING
            );

            Files.copy(
                    fileOriginalePrenotazioni,
                    fileTestPrenotazioni,
                    StandardCopyOption.REPLACE_EXISTING
            );

            System.out.println("Copie dei CSV create correttamente.");

            // Crea i repository.
            RepoUtenti repoUtenti = new RepoUtenti();

            RepoProiezioni repoProiezioni =
                    new RepoProiezioni(fileTestProiezioni.toString());

            RepoPrenotazioni repoPrenotazioni =
                    new RepoPrenotazioni(
                            repoUtenti,
                            repoProiezioni,
                            fileTestPrenotazioni.toString()
                    );

            // Crea lo Scanner per leggere gli input da tastiera.
            Scanner scanner = new Scanner(System.in);

            // Inietta le dipendenze in GestioneProiezioni.
            GestioneProiezioni gestioneProiezioni =
                    new GestioneProiezioni(
                            repoProiezioni,
                            repoPrenotazioni,
                            scanner
                    );

            // Avvia il menu del proiezionista.
            gestioneProiezioni.avviaMenuProiezionista();

        } catch (IOException e) {

            System.out.println(
                    "Errore durante la preparazione dei file di test: "
                            + e.getMessage()
            );
        }
    }
}
