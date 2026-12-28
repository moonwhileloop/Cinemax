
package test;

import model.Prenotazione;
import model.Proiezioni;
import model.Ruolo;
import model.Utente;
import repository.RepoPrenotazioni;
import repository.RepoProiezioni;
import repository.RepoUtenti;
import service.GestionePrenotazioni;
import model.Posto;
import java.util.List;
import service.GestioneUtenti;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

public class TestGestionePrenotazioniUtente {

    private static final String FILE_UTENTI_TEST = "data/utenti.csv";
    private static final String FILE_PROIEZIONI_TEST = "data/proiezioni.csv";
    private static final String FILE_PRENOTAZIONI_TEST = "data/prenotazioni_test.csv";

    private RepoUtenti repoUtenti;
    private RepoProiezioni repoProiezioni;
    private RepoPrenotazioni repoPrenotazioni;

    private Utente cliente;
    private Utente altroCliente;
    private Proiezioni proiezione;
    private Prenotazione prenotazione;

    private void inizializzaTest() throws Exception {

        // Copia i dati originali in un CSV separato per i test.
        Files.copy(
                Path.of("data/prenotazioni.csv"),
                Path.of(FILE_PRENOTAZIONI_TEST),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING
        );

        repoUtenti = new RepoUtenti(FILE_UTENTI_TEST);
        repoProiezioni = new RepoProiezioni(FILE_PROIEZIONI_TEST);

        repoPrenotazioni = new RepoPrenotazioni(
                repoUtenti,
                repoProiezioni,
                FILE_PRENOTAZIONI_TEST
        );

        cliente = repoUtenti.getUtenti().stream()
                .filter(u -> u.getRuolo() == Ruolo.CLIENTE)
                .findFirst()
                .orElseThrow();

        altroCliente = repoUtenti.getUtenti().stream()
                .filter(u -> u.getRuolo() == Ruolo.CLIENTE)
                .filter(u -> !u.getEmail().equalsIgnoreCase(cliente.getEmail()))
                .findFirst()
                .orElseThrow();

        proiezione = repoProiezioni.getProiezioni().stream()
                .findFirst()
                .orElseThrow();

        // Crea una prenotazione dedicata al test.
        String codice = "TESTANN001";

        Prenotazione prenotazione = new Prenotazione(
                codice,
                cliente,
                proiezione,
                List.of(
                        new Posto("A", 1),
                        new Posto("A", 2)
                )
        );

        if (!repoPrenotazioni.aggiungiPrenotazione(prenotazione)) {
            throw new IllegalStateException(
                    "Impossibile creare la prenotazione di test."
            );
        }
    }

    private String eseguiMenuCliente(Utente utente, String input) {

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream outputOriginale = System.out;

        try (Scanner scanner = new Scanner(input);
             PrintStream outputTest = new PrintStream(
                     output, true, StandardCharsets.UTF_8)) {

            System.setOut(outputTest);

            GestioneUtenti gestioneUtenti = new GestioneUtenti(
                    repoUtenti,
                    scanner
            );

            GestionePrenotazioni gestione = new GestionePrenotazioni(
                    repoPrenotazioni,
                    repoProiezioni,
                    gestioneUtenti,
                    scanner
            );

            gestione.avviaMenuCliente(utente);

        } finally {
            System.setOut(outputOriginale);
        }

        return output.toString(StandardCharsets.UTF_8);
    }

    public void testAnnullamentoConfermato() throws Exception {

        inizializzaTest();

        String output = eseguiMenuCliente(
                cliente,
                "4\nTESTANN001\nS\n0\n"
        );

        System.out.println("TEST 1 - Annullamento confermato");
        System.out.println(output);

        System.out.println(
                "Prenotazione ancora presente: "
                        + (repoPrenotazioni.cercaPrenotazione("TESTANN001") != null)
        );
    }

    public void testAnnullamentoRifiutato() throws Exception {

        inizializzaTest();

        String output = eseguiMenuCliente(
                cliente,
                "4\nTESTANN001\nN\n0\n"
        );

        System.out.println("TEST 2 - Annullamento rifiutato");
        System.out.println(output);

        System.out.println(
                "Prenotazione ancora presente: "
                        + (repoPrenotazioni.cercaPrenotazione("TESTANN001") != null)
        );
    }

    public void testCodiceInesistente() throws Exception {

        inizializzaTest();

        String output = eseguiMenuCliente(
                cliente,
                "4\nINESISTENTE\n0\n"
        );

        System.out.println("TEST 3 - Codice inesistente");
        System.out.println(output);

        System.out.println(
                "Prenotazione originale ancora presente: "
                        + (repoPrenotazioni.cercaPrenotazione("TESTANN001") != null)
        );
    }

    public void testPrenotazioneAltroCliente() throws Exception {

        inizializzaTest();

        String output = eseguiMenuCliente(
                altroCliente,
                "4\nTESTANN001\n0\n"
        );

        System.out.println("TEST 4 - Prenotazione di un altro cliente");
        System.out.println(output);

        System.out.println(
                "Prenotazione ancora presente: "
                        + (repoPrenotazioni.cercaPrenotazione("TESTANN001") != null)
        );
    }

    public static void main(String[] args) throws Exception {

        TestGestionePrenotazioniUtente test =
                new TestGestionePrenotazioniUtente();

        test.testAnnullamentoConfermato();
        test.testAnnullamentoRifiutato();
        test.testCodiceInesistente();
        test.testPrenotazioneAltroCliente();
    }
}
