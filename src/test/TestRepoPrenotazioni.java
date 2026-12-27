package test;

import model.Posto;
import model.Prenotazione;
import model.Ruolo;
import model.Utente;
import model.Proiezioni;

import repository.RepoUtenti;
import repository.RepoProiezioni;
import repository.RepoPrenotazioni;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class TestRepoPrenotazioni {

    public static void main(String[] args) {

        Path utentiOriginale = Path.of("data/utenti.csv");
        Path proiezioniOriginale = Path.of("data/proiezioni.csv");

        Path utentiTest = Path.of("data/utenti_test.csv");
        Path proiezioniTest = Path.of("data/proiezioni_test.csv");
        Path prenotazioniTest = Path.of("data/prenotazioni_test.csv");

        try {
            // Creazione delle copie dei CSV originali
            Files.copy(utentiOriginale, utentiTest,
                    StandardCopyOption.REPLACE_EXISTING);

            Files.copy(proiezioniOriginale, proiezioniTest,
                    StandardCopyOption.REPLACE_EXISTING);

            // Creazione del CSV delle prenotazioni
            Files.writeString(
                    prenotazioniTest,
                    "codice_prenotazione,email_cliente,titolo_film,"
                            + "data_ora_proiezione,numero_biglietti,"
                            + "data_ora_prenotazione,posti_prenotati\n"
            );

            System.out.println("Copie dei CSV create correttamente.\n");

            // Inizializzazione dei repository
            RepoUtenti repoUtenti = new RepoUtenti(utentiTest.toString());

            RepoProiezioni repoProiezioni =
                    new RepoProiezioni(proiezioniTest.toString());

            RepoPrenotazioni repoPrenotazioni =
                    new RepoPrenotazioni(
                            repoUtenti,
                            repoProiezioni,
                            prenotazioniTest.toString()
                    );

            // Ricerca di un cliente registrato
            Utente cliente = repoUtenti.getUtenti().stream()
                    .filter(u -> u.getRuolo() == Ruolo.CLIENTE)
                    .findFirst()
                    .orElse(null);

            // Ricerca di una proiezione
            Proiezioni proiezione = repoProiezioni.getProiezioni()
                    .stream()
                    .findFirst()
                    .orElse(null);

            if (cliente == null || proiezione == null) {
                System.out.println(
                        "Test interrotto: cliente o proiezione non disponibili."
                );
                return;
            }

            // TEST 1: inserimento prenotazione
            System.out.println("TEST 1 - Inserimento prenotazione");

            List<Posto> postiPrimaPrenotazione = List.of(
                    new Posto("A", 1),
                    new Posto("A", 2)
            );

            Prenotazione prenotazione = new Prenotazione(
                    "TEST001",
                    cliente,
                    proiezione,
                    postiPrimaPrenotazione
            );

            boolean inserimento =
                    repoPrenotazioni.aggiungiPrenotazione(prenotazione);

            System.out.println("Esito: " + inserimento);
            System.out.println();

            // TEST 2: codice duplicato
            System.out.println("TEST 2 - Codice duplicato");

            Prenotazione duplicata = new Prenotazione(
                    "TEST001",
                    cliente,
                    proiezione,
                    List.of(new Posto("A", 3))
            );

            boolean duplicato =
                    repoPrenotazioni.aggiungiPrenotazione(duplicata);

            System.out.println("Inserimento duplicato: " + duplicato);
            System.out.println();

            // TEST 3: controllo dei posti già occupati
            System.out.println("TEST 3 - Posto già occupato");

            Prenotazione postoOccupato = new Prenotazione(
                    "TEST004",
                    cliente,
                    proiezione,
                    List.of(new Posto("A", 1))
            );

            boolean occupato =
                    repoPrenotazioni.aggiungiPrenotazione(postoOccupato);

            System.out.println(
                    "Prenotazione di A1 già occupato: " + occupato
            );
            System.out.println();

            // TEST 4: controllo della capienza della sala
            System.out.println("TEST 4 - Limite posti disponibili");

            List<Posto> postiRimanenti =
                    repoPrenotazioni.getPostiDisponibili(proiezione);

            // Dopo TEST001 rimangono 198 posti
            Prenotazione completamentoSala = new Prenotazione(
                    "TEST002",
                    cliente,
                    proiezione,
                    new ArrayList<>(postiRimanenti)
            );

            boolean completamento =
                    repoPrenotazioni.aggiungiPrenotazione(completamentoSala);

            System.out.println(
                    "Prenotazione degli ultimi 198 posti: " + completamento
            );

            // Prova a prenotare un posto quando la sala è piena
            Prenotazione oltreCapienza = new Prenotazione(
                    "TEST003",
                    cliente,
                    proiezione,
                    List.of(new Posto("A", 3))
            );

            boolean oltreLimite =
                    repoPrenotazioni.aggiungiPrenotazione(oltreCapienza);

            System.out.println(
                    "Prenotazione oltre la capienza: " + oltreLimite
            );

            System.out.println();

            // TEST 5: verifica della persistenza
            System.out.println("TEST 5 - Persistenza CSV");

            RepoPrenotazioni nuovoRepo = new RepoPrenotazioni(
                    repoUtenti,
                    repoProiezioni,
                    prenotazioniTest.toString()
            );

            System.out.println(
                    "Prenotazioni ricaricate: "
                            + nuovoRepo.getPrenotazioni().size()
            );

            System.out.println(
                    "Ricerca TEST001: "
                            + (nuovoRepo.cercaPrenotazione("TEST001") != null)
            );

            System.out.println(
                    "Posti TEST001: "
                            + nuovoRepo.cercaPrenotazione("TEST001")
                            .getPostiPrenotati()
            );

            System.out.println(
                    "Biglietti prenotati: "
                            + nuovoRepo.getBigliettiPrenotati(proiezione)
            );

            System.out.println();

            // TEST 6: eliminazione prenotazione
            System.out.println("TEST 6 - Eliminazione prenotazione");

            boolean eliminata =
                    nuovoRepo.eliminaPrenotazione("TEST001");

            System.out.println("Eliminazione TEST001: " + eliminata);

            System.out.println(
                    "TEST001 ancora presente: "
                            + (nuovoRepo.cercaPrenotazione("TEST001") != null)
            );

            System.out.println(
                    "Biglietti prenotati dopo eliminazione: "
                            + nuovoRepo.getBigliettiPrenotati(proiezione)
            );

            // Verifica che i posti siano tornati disponibili
            System.out.println(
                    "Posti A1 e A2 nuovamente disponibili: "
                            + nuovoRepo.getPostiDisponibili(proiezione)
                            .containsAll(postiPrimaPrenotazione)
            );

            System.out.println();

            // Verifica persistenza dopo eliminazione
            System.out.println(
                    "TEST FINALE - Persistenza dopo eliminazione"
            );

            RepoPrenotazioni repoRicaricato = new RepoPrenotazioni(
                    repoUtenti,
                    repoProiezioni,
                    prenotazioniTest.toString()
            );

            System.out.println(
                    "Prenotazioni ricaricate: "
                            + repoRicaricato.getPrenotazioni().size()
            );

            System.out.println(
                    "TEST001 presente dopo ricaricamento: "
                            + (repoRicaricato.cercaPrenotazione("TEST001") != null)
            );

            System.out.println(
                    "TEST002 presente dopo ricaricamento: "
                            + (repoRicaricato.cercaPrenotazione("TEST002") != null)
            );

            System.out.println(
                    "Biglietti prenotati dopo ricaricamento: "
                            + repoRicaricato.getBigliettiPrenotati(proiezione)
            );

        } catch (IOException e) {
            System.out.println(
                    "Errore durante l'esecuzione dei test: "
                            + e.getMessage()
            );
        }
    }
}