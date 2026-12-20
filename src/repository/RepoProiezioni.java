package repository;

import model.Film;
import model.Proiezioni;

import org.apache.commons.csv.*;

import java.io.BufferedWriter;
import java.io.File;
import java.io.Reader;
import java.io.IOException;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Repository responsabile della gestione delle proiezioni cinematografiche.
 *
 * @author Martina
 * @version 1.0
 */
public class RepoProiezioni {

    private final List<Proiezioni> proiezioni;

    private static final String FILE_PROIEZIONI = "data/proiezioni.csv";

    private final String fileProiezioni;

    private static final DateTimeFormatter FORMATO_DATA_ORA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Costruttore della repository.
     * Utilizza il file CSV predefinito.
     */
    public RepoProiezioni() {
        this(FILE_PROIEZIONI);
    }

    /**
     * Costruttore della repository con percorso personalizzato.
     *
     * @param fileProiezioni percorso del file CSV da utilizzare
     */
    public RepoProiezioni(String fileProiezioni) {
        this.fileProiezioni = fileProiezioni;
        this.proiezioni = new ArrayList<>();
        caricaProiezioni();
    }

    /**
     * Restituisce l'elenco delle proiezioni cinematografiche.
     *
     * @return una copia della lista delle proiezioni
     */
    public List<Proiezioni> getProiezioni() {
        return new ArrayList<>(proiezioni);
    }

    /**
     * Carica le proiezioni cinematografiche dal file CSV.
     *
     * @throws IllegalStateException se si verifica un errore durante la lettura
     */
    private void caricaProiezioni() {

        File file = new File(fileProiezioni);

        if (!file.exists()) {
            System.out.println("File delle proiezioni non trovato.");
            return;
        }

        CSVFormat formato = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .get();

        try (Reader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8);
             CSVParser parser = formato.parse(reader)) {

            for (CSVRecord record : parser) {

                LocalDateTime dataOra = LocalDateTime.parse(
                        record.get("data_ora_proiezione"),
                        FORMATO_DATA_ORA
                );

                String titolo = record.get("titolo_film");
                String genere = record.get("genere");
                String regista = record.get("regista");

                int anno = Integer.parseInt(record.get("anno"));
                int durata = Integer.parseInt(record.get("durata_minuti"));
                int etaMinima = Integer.parseInt(record.get("eta_minima"));

                double prezzo = Double.parseDouble(
                        record.get("prezzo_biglietto")
                );

                Film film = new Film(
                        titolo,
                        genere,
                        regista,
                        anno,
                        durata,
                        etaMinima
                );

                Proiezioni proiezione = new Proiezioni(
                        0,
                        film,
                        dataOra,
                        prezzo
                );

                proiezioni.add(proiezione);
            }

            System.out.println("Proiezioni caricate correttamente: "
                    + proiezioni.size());

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Errore durante il caricamento delle proiezioni.", e
            );
        }
    }

    /**
     * Cerca una proiezione in base al titolo del film
     * e alla data e ora di inizio.
     *
     * @param titolo titolo del film
     * @param dataOra data e ora di inizio della proiezione
     * @return la proiezione trovata oppure null se non esiste
     */
    public Proiezioni cercaProiezione(String titolo, LocalDateTime dataOra) {

        if (titolo == null || titolo.isBlank() || dataOra == null) {
            return null;
        }

        for (Proiezioni proiezione : proiezioni) {

            if (proiezione.getFilm().getTitolo().equalsIgnoreCase(titolo)
                    && proiezione.getDataEoraInizio().equals(dataOra)) {

                return proiezione;
            }
        }

        return null;
    }

    /**
     * Cerca un film tra quelli associati alle proiezioni.
     *
     * @param titolo titolo del film da cercare
     * @return il film trovato oppure null se non esiste
     */
    public Film cercaFilmPerTitolo(String titolo) {

        if (titolo == null || titolo.isBlank()) {
            return null;
        }

        for (Proiezioni proiezione : proiezioni) {

            if (proiezione.getFilm().getTitolo().equalsIgnoreCase(titolo)) {
                return proiezione.getFilm();
            }
        }

        return null;
    }

    /**
     * Verifica se una nuova proiezione si sovrappone temporalmente
     * a una proiezione già presente nella repository.
     *
     * @param nuovaProiezione proiezione da verificare
     * @param proiezioneDaEscludere proiezione da escludere dal controllo,
     *                             oppure null se non deve essere esclusa nessuna
     * @return true se esiste una sovrapposizione, false altrimenti
     */
    private boolean verificaSovrapposizione(
            Proiezioni nuovaProiezione,
            Proiezioni proiezioneDaEscludere) {

        LocalDateTime nuovoInizio = nuovaProiezione.getDataEoraInizio();

        LocalDateTime nuovaFine = nuovoInizio.plusMinutes(
                nuovaProiezione.getFilm().getDurata()
        );

        for (Proiezioni esistente : proiezioni) {

            if (esistente == proiezioneDaEscludere) {
                continue;
            }

            LocalDateTime inizioEsistente = esistente.getDataEoraInizio();

            LocalDateTime fineEsistente = inizioEsistente.plusMinutes(
                    esistente.getFilm().getDurata()
            );

            if (nuovoInizio.isBefore(fineEsistente)
                    && nuovaFine.isAfter(inizioEsistente)) {

                return true;
            }
        }

        return false;
    }

    /**
     * Aggiunge una nuova proiezione alla repository.
     *
     * @param proiezione proiezione da aggiungere
     * @return true se l'inserimento è riuscito, false altrimenti
     */
    public boolean aggiungiProiezione(Proiezioni proiezione) {

        if (proiezione == null
                || proiezione.getFilm() == null
                || proiezione.getDataEoraInizio() == null
                || proiezione.getFilm().getDurata() <= 0
                || proiezione.getCostoBiglietto() <= 0
                || !Double.isFinite(proiezione.getCostoBiglietto())) {

            return false;
        }

        // Verifica che la nuova proiezione non si sovrapponga ad altre
        if (verificaSovrapposizione(proiezione, null)) {

            System.out.println("La proiezione si sovrappone a un'altra proiezione già programmata.");
            return false;
        }

        // Salva prima nel CSV
        if (!salvaProiezione(proiezione)) {
            return false;
        }

        // Aggiorna la lista in memoria
        proiezioni.add(proiezione);

        System.out.println("Proiezione aggiunta correttamente.");

        return true;
    }

    /**
     * Salva una proiezione nel file CSV.
     *
     * @param proiezione proiezione da salvare
     * @return true se il salvataggio è riuscito, false altrimenti
     */
    private boolean salvaProiezione(Proiezioni proiezione) {

        Path percorso = Path.of(fileProiezioni);

        try {

            // Verifica se il file termina con una nuova riga
            if (Files.size(percorso) > 0) {

                byte[] contenuto = Files.readAllBytes(percorso);
                byte ultimoCarattere = contenuto[contenuto.length - 1];

                if (ultimoCarattere != '\n' && ultimoCarattere != '\r') {
                    Files.write(
                            percorso,
                            new byte[]{'\n'},
                            StandardOpenOption.APPEND
                    );
                }
            }

            Film film = proiezione.getFilm();

            String riga = String.format(
                    Locale.US,
                    "\"%s\",\"%s\",%s,\"%s\",%d,%d,%d,%.2f%n",
                    proiezione.getDataEoraInizio().format(FORMATO_DATA_ORA),
                    film.getTitolo(),
                    film.getGenere(),
                    film.getRegista(),
                    film.getAnno(),
                    film.getDurata(),
                    film.getEtaMinima(),
                    proiezione.getCostoBiglietto()
            );

            Files.writeString(
                    percorso,
                    riga,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.APPEND
            );

            return true;

        } catch (IOException e) {

            System.out.println("Errore durante il salvataggio della proiezione.");
            e.printStackTrace();

            return false;
        }
    }

    /**
     * Riscrive il file CSV con tutte le proiezioni presenti nella lista.
     *
     * @return true se il salvataggio è riuscito, false altrimenti
     */
    private boolean salvaTutteLeProiezioni() {

        Path percorso = Path.of(fileProiezioni);

        try (BufferedWriter writer = Files.newBufferedWriter(
                percorso,
                StandardCharsets.UTF_8,
                StandardOpenOption.WRITE,
                StandardOpenOption.TRUNCATE_EXISTING)) {

            // Scrive nuovamente l'intestazione del CSV
            writer.write("data_ora_proiezione,titolo_film,genere,regista,anno,durata_minuti,eta_minima,prezzo_biglietto");
            writer.newLine();

            for (Proiezioni proiezione : proiezioni) {

                Film film = proiezione.getFilm();

                String riga = String.format(
                        Locale.US,
                        "\"%s\",\"%s\",%s,\"%s\",%d,%d,%d,%.2f%n",
                        proiezione.getDataEoraInizio().format(FORMATO_DATA_ORA),
                        film.getTitolo(),
                        film.getGenere(),
                        film.getRegista(),
                        film.getAnno(),
                        film.getDurata(),
                        film.getEtaMinima(),
                        proiezione.getCostoBiglietto()
                );

                writer.write(riga);
            }

            return true;

        } catch (IOException e) {

            System.out.println("Errore durante l'aggiornamento del file delle proiezioni.");
            e.printStackTrace();

            return false;
        }
    }

    /**
     * Modifica la data, l'ora e il costo di una proiezione esistente.
     *
     * @param titolo titolo del film
     * @param vecchiaDataOra data e ora attuali della proiezione
     * @param nuovaDataOra nuova data e ora della proiezione
     * @param nuovoCosto nuovo costo del biglietto
     * @return true se la modifica è riuscita, false altrimenti
     */
    public boolean modificaProiezione(
            String titolo,
            LocalDateTime vecchiaDataOra,
            LocalDateTime nuovaDataOra,
            double nuovoCosto) {

        if (titolo == null || titolo.isBlank()
                || vecchiaDataOra == null
                || nuovaDataOra == null
                || nuovoCosto <= 0
                || !Double.isFinite(nuovoCosto)) {

            return false;
        }

        Proiezioni proiezione = cercaProiezione(titolo, vecchiaDataOra);

        if (proiezione == null) {
            System.out.println("Proiezione non trovata.");
            return false;
        }

        // Verifica che il nuovo orario non generi sovrapposizioni
        if (verificaSovrapposizione(
                new Proiezioni(
                        proiezione.getIdProiezione(),
                        proiezione.getFilm(),
                        nuovaDataOra,
                        nuovoCosto
                ),
                proiezione)) {

            System.out.println("Il nuovo orario si sovrappone a un'altra proiezione.");
            return false;
        }

        // Memorizza i valori precedenti
        LocalDateTime vecchioOrario = proiezione.getDataEoraInizio();
        double vecchioCosto = proiezione.getCostoBiglietto();

        // Aggiorna la proiezione
        proiezione.setDataEoraInizio(nuovaDataOra);
        proiezione.setCostoBiglietto(nuovoCosto);

        // Aggiorna il CSV
        if (!salvaTutteLeProiezioni()) {

            // Ripristina i valori precedenti in caso di errore
            proiezione.setDataEoraInizio(vecchioOrario);
            proiezione.setCostoBiglietto(vecchioCosto);

            return false;
        }

        System.out.println("Proiezione modificata correttamente.");

        return true;
    }

    /**
     * Elimina una proiezione esistente dalla repository.
     *
     * @param titolo titolo del film
     * @param dataOra data e ora di inizio della proiezione
     * @return true se l'eliminazione è riuscita, false altrimenti
     */
    public boolean eliminaProiezione(String titolo, LocalDateTime dataOra) {

        if (titolo == null || titolo.isBlank() || dataOra == null) {
            return false;
        }

        // Cerca la proiezione da eliminare
        Proiezioni proiezione = cercaProiezione(titolo, dataOra);

        if (proiezione == null) {
            System.out.println("Proiezione non trovata.");
            return false;
        }

        // Memorizza la posizione originale nella lista
        int indice = proiezioni.indexOf(proiezione);

        // Rimuove la proiezione dalla lista
        proiezioni.remove(proiezione);

        // Aggiorna il CSV
        if (!salvaTutteLeProiezioni()) {

            // Ripristina la proiezione in caso di errore
            proiezioni.add(indice, proiezione);

            return false;
        }

        System.out.println("Proiezione eliminata correttamente.");

        return true;
    }

}