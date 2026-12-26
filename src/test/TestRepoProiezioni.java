
package test;

import model.Film;
import model.Proiezioni;
import repository.RepoProiezioni;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Classe di test per verificare il caricamento
 * e la gestione delle proiezioni dal file CSV.
 *
 * @author Martina
 * @version 1.0
 */
public class TestRepoProiezioni {

    public static void main(String[] args) {

        Path fileOriginale = Path.of("data/proiezioni.csv");
        Path fileTest = Path.of("data/proiezioni_test.csv");

        try {

            // Crea una copia del CSV originale
            Files.copy(
                    fileOriginale,
                    fileTest,
                    StandardCopyOption.REPLACE_EXISTING
            );

            System.out.println("Copia del CSV creata correttamente.");

            // Inizializza la repository utilizzando il CSV di test
            RepoProiezioni repo = new RepoProiezioni(fileTest.toString());

            // TEST 1: caricamento delle proiezioni
            List<Proiezioni> elenco = repo.getProiezioni();

            System.out.println("\n--- TEST CARICAMENTO ---");
            System.out.println("Numero di proiezioni: " + elenco.size());

            if (!elenco.isEmpty()) {
                System.out.println("\nPrima proiezione:");
                System.out.println(elenco.get(0));
            }

            // TEST 2: ricerca di una proiezione
            System.out.println("\n--- TEST RICERCA PROIEZIONE ---");

            LocalDateTime dataOra = LocalDateTime.of(2027, 12, 30, 10, 30);

            Proiezioni trovata = repo.cercaProiezione("A Beautiful Mind", dataOra);

            if (trovata != null) {
                System.out.println("Proiezione trovata:");
                System.out.println(trovata);
            } else {
                System.out.println("Proiezione non trovata.");
            }

            // TEST 3: aggiunta di una nuova proiezione
            System.out.println("\n--- TEST AGGIUNTA PROIEZIONE ---");

            Film nuovoFilm = new Film(
                    "Film di prova",
                    "Commedia",
                    "Regista Test",
                    2026,
                    110,
                    0
            );

            LocalDateTime nuovaDataOra = LocalDateTime.of(2030, 1, 15, 18, 30);

            Proiezioni nuovaProiezione = new Proiezioni(
                    0,
                    nuovoFilm,
                    nuovaDataOra,
                    9.50
            );

            boolean aggiunta = repo.aggiungiProiezione(nuovaProiezione);

            System.out.println("Esito aggiunta: " + aggiunta);

            // TEST 4: verifica del rifiuto di una proiezione sovrapposta
            System.out.println("\n--- TEST PROIEZIONE DUPLICATA ---");

            Film altroFilm = new Film(
                    "Altro film",
                    "Drammatico",
                    "Altro regista",
                    2025,
                    100,
                    12
            );

            Proiezioni duplicata = new Proiezioni(
                    0,
                    altroFilm,
                    nuovaDataOra,
                    8.50
            );

            boolean aggiuntaDuplicata = repo.aggiungiProiezione(duplicata);

            System.out.println("Esito aggiunta duplicata: " + aggiuntaDuplicata);

            // TEST 5: verifica del rifiuto di un prezzo non valido
            System.out.println("\n--- TEST PREZZO NON VALIDO ---");

            Proiezioni prezzoNonValido = new Proiezioni(
                    0,
                    altroFilm,
                    LocalDateTime.of(2030, 1, 16, 18, 30),
                    0.0
            );

            boolean aggiuntaPrezzoNonValido = repo.aggiungiProiezione(prezzoNonValido);

            System.out.println("Esito aggiunta con prezzo non valido: "
                    + aggiuntaPrezzoNonValido);

            // TEST 6: verifica della persistenza nel CSV
            System.out.println("\n--- TEST PERSISTENZA ---");

            RepoProiezioni repoRicaricata = new RepoProiezioni(fileTest.toString());

            Proiezioni proiezioneSalvata = repoRicaricata.cercaProiezione(
                    "Film di prova",
                    nuovaDataOra
            );

            if (proiezioneSalvata != null) {
                System.out.println("Proiezione recuperata correttamente dal CSV:");
                System.out.println(proiezioneSalvata);
            } else {
                System.out.println("Errore: proiezione non trovata nel CSV.");
            }

            // TEST 7: eliminazione della proiezione di prova
            System.out.println("\n--- TEST ELIMINAZIONE PROIEZIONE ---");

            boolean eliminata = repoRicaricata.eliminaProiezione(
                    "Film di prova",
                    nuovaDataOra
            );

            System.out.println("Esito eliminazione: " + eliminata);

            // Verifica che la proiezione non sia più presente in memoria
            Proiezioni proiezioneEliminata = repoRicaricata.cercaProiezione(
                    "Film di prova",
                    nuovaDataOra
            );

            if (proiezioneEliminata == null) {
                System.out.println("Proiezione eliminata correttamente dalla lista.");
            } else {
                System.out.println("Errore: la proiezione è ancora presente nella lista.");
            }

            // TEST 8: verifica della persistenza dell'eliminazione nel CSV
            System.out.println("\n--- TEST PERSISTENZA ELIMINAZIONE ---");

            RepoProiezioni repoDopoEliminazione =
                    new RepoProiezioni(fileTest.toString());

            Proiezioni proiezioneDopoEliminazione =
                    repoDopoEliminazione.cercaProiezione(
                            "Film di prova",
                            nuovaDataOra
                    );

            if (proiezioneDopoEliminazione == null) {
                System.out.println("Eliminazione persistente: proiezione non presente nel CSV.");
            } else {
                System.out.println("Errore: la proiezione è ancora presente nel CSV.");
            }

            // TEST 9: ricerca delle proiezioni per data
            System.out.println("\n--- TEST RICERCA PROIEZIONI PER DATA ---");

            if (!elenco.isEmpty()) {

                // Utilizza la data della prima proiezione presente nel CSV
                LocalDate dataRicerca = elenco.get(0)
                        .getDataEoraInizio()
                        .toLocalDate();

                List<Proiezioni> risultati =
                        repo.cercaProiezioniPerData(dataRicerca);

                System.out.println("Data ricercata: " + dataRicerca);
                System.out.println("Proiezioni trovate: " + risultati.size());

                for (Proiezioni proiezione : risultati) {
                    System.out.println(
                            proiezione.getFilm().getTitolo()
                                    + " - "
                                    + proiezione.getDataEoraInizio()
                    );
                }

            } else {
                System.out.println("Impossibile effettuare il test: nessuna proiezione disponibile.");
            }

        } catch (IOException e) {

            System.out.println("Errore durante la preparazione del file di test.");
            e.printStackTrace();
        }
    }
}