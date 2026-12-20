package test;

import repository.RepoProiezioni;
import service.GestioneProiezioni;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Scanner;

public class TestGestioneProiezioni {

    public static void main(String[] args) {

        Path fileOriginale = Path.of("data/proiezioni.csv");
        Path fileTest = Path.of("data/proiezioni_test.csv");

        try {
            // Copia il CSV originale per non modificarlo durante i test.
            Files.copy(
                    fileOriginale,
                    fileTest,
                    StandardCopyOption.REPLACE_EXISTING
            );

            System.out.println("Copia del CSV creata correttamente.");

            // Crea il repository utilizzando il CSV di test.
            RepoProiezioni repoProiezioni =
                    new RepoProiezioni(fileTest.toString());

            // Crea lo Scanner per leggere gli input da tastiera.
            Scanner scanner = new Scanner(System.in);

            // Inietta le dipendenze in GestioneProiezioni.
            GestioneProiezioni gestioneProiezioni =
                    new GestioneProiezioni(repoProiezioni, scanner);

            gestioneProiezioni.avviaMenuProiezionista();

        } catch (IOException e) {
            System.out.println(
                    "Errore durante la preparazione del file di test: "
                            + e.getMessage()
            );
        }
    }
}