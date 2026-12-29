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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


/**
 * Repository responsabile della gestione delle proiezioni cinematografiche.
 *
 * <p>Gestisce il caricamento, la ricerca, l'inserimento, la modifica e
 * l'eliminazione delle proiezioni, mantenendo i dati sincronizzati con
 * il file CSV.
 * </p>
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
     * Crea una repository utilizzando il percorso predefinito del file CSV.
     */
    public RepoProiezioni() {
        this(FILE_PROIEZIONI);
    }


    /**
     * Crea una repository utilizzando un percorso personalizzato.
     *
     * @param fileProiezioni percorso del file CSV da utilizzare
     */
    public RepoProiezioni(String fileProiezioni) {
        this.fileProiezioni = fileProiezioni;
        this.proiezioni = new ArrayList<>();
        caricaProiezioni();
    }


    /**
     * Restituisce una copia della lista delle proiezioni presenti nella repository.
     *
     * <p>La lista restituita è indipendente da quella interna, ma contiene
     * gli stessi riferimenti agli oggetti Proiezioni.
     * </p>
     *
     * @return copia della lista delle proiezioni
     */
    public List<Proiezioni> getProiezioni() {
        return new ArrayList<>(proiezioni);
    }


    /**
     * Carica le proiezioni dal file CSV e le inserisce nella lista interna.
     *
     * <p>Per ogni record ricostruisce il film associato e i relativi dati
     * della proiezione.
     * </p>
     *
     * @throws IllegalStateException se si verifica un errore durante
     *                               la lettura del file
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

        try (Reader reader = Files.newBufferedReader(
                file.toPath(), StandardCharsets.UTF_8);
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

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Errore durante il caricamento delle proiezioni.", e
            );
        }
    }


    /**
     * Cerca una proiezione in base al titolo del film e alla data e ora
     * di inizio.
     *
     * Il confronto del titolo non distingue tra maiuscole e minuscole.
     *
     * @param titolo titolo del film associato alla proiezione
     * @param dataOra data e ora di inizio della proiezione
     * @return la proiezione trovata oppure null se non esiste
     */
    public Proiezioni cercaProiezione(
            String titolo,
            LocalDateTime dataOra) {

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
     * Cerca un film tra quelli associati alle proiezioni presenti
     * nella repository.
     *
     * Il confronto del titolo non distingue tra maiuscole e minuscole.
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
     * Verifica se l'intervallo temporale di una nuova proiezione
     * si sovrappone a quello di una proiezione già presente nella repository.
     *
     * La durata di ciascuna proiezione viene determinata in base alla
     * durata del film associato.
     *
     * @param nuovaProiezione proiezione da verificare
     * @param proiezioneDaEscludere proiezione da escludere dal controllo,
     *                              oppure null se nessuna deve essere esclusa
     * @return true se esiste una sovrapposizione temporale, false altrimenti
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
     * <p>Prima dell'inserimento verifica la validità dei dati e l'eventuale
     * sovrapposizione con altre proiezioni. Se i controlli vengono superati,
     * salva la proiezione nel file CSV e la aggiunge alla lista interna.
     * </p>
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

        if (verificaSovrapposizione(proiezione, null)) {

            System.out.println(
                    "La proiezione si sovrappone a un'altra proiezione già programmata."
            );

            return false;
        }

        if (!salvaProiezione(proiezione)) {
            return false;
        }

        proiezioni.add(proiezione);

        System.out.println("Proiezione aggiunta correttamente.");

        return true;
    }


    /**
     * Salva una proiezione aggiungendo un nuovo record al file CSV.
     *
     * @param proiezione proiezione da salvare
     * @return true se il salvataggio è riuscito, false in caso di errore
     */
    private boolean salvaProiezione(Proiezioni proiezione) {

        Path percorso = Path.of(fileProiezioni);

        try {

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

            String riga = creaRigaCSV(proiezione);

            Files.writeString(
                    percorso,
                    riga + System.lineSeparator(),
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
     * Riscrive il file CSV utilizzando tutte le proiezioni attualmente
     * presenti nella lista interna.
     *
     * @return true se il salvataggio è riuscito, false in caso di errore
     */
    private boolean salvaTutteLeProiezioni() {

        Path percorso = Path.of(fileProiezioni);

        try (BufferedWriter writer = Files.newBufferedWriter(
                percorso,
                StandardCharsets.UTF_8,
                StandardOpenOption.WRITE,
                StandardOpenOption.TRUNCATE_EXISTING)) {

            writer.write(
                    "data_ora_proiezione,titolo_film,genere,regista,anno,durata_minuti,eta_minima,prezzo_biglietto"
            );

            writer.newLine();

            for (Proiezioni proiezione : proiezioni) {

                writer.write(creaRigaCSV(proiezione));
                writer.newLine();
            }

            return true;

        } catch (IOException e) {

            System.out.println(
                    "Errore durante l'aggiornamento del file delle proiezioni."
            );

            e.printStackTrace();

            return false;
        }
    }


    /**
     * Converte una proiezione in una riga formattata secondo la struttura
     * del file CSV.
     *
     * I dati del film associato vengono inclusi nella stessa riga.
     *
     * @param proiezione proiezione da convertire
     * @return riga formattata in CSV
     */
    private String creaRigaCSV(Proiezioni proiezione) {

        Film film = proiezione.getFilm();

        return String.format(
                Locale.US,
                "\"%s\",\"%s\",\"%s\",\"%s\",%d,%d,%d,%.2f",
                escapeCSV(
                        proiezione.getDataEoraInizio().format(FORMATO_DATA_ORA)
                ),
                escapeCSV(film.getTitolo()),
                escapeCSV(film.getGenere()),
                escapeCSV(film.getRegista()),
                film.getAnno(),
                film.getDurata(),
                film.getEtaMinima(),
                proiezione.getCostoBiglietto()
        );
    }


    /**
     * Gestisce le virgolette presenti nei valori testuali destinati
     * al file CSV, raddoppiandole secondo la convenzione CSV.
     *
     * @param valore valore da convertire
     * @return valore con le virgolette correttamente gestite
     */
    private String escapeCSV(String valore) {
        return valore.replace("\"", "\"\"");
    }


    /**
     * Modifica il titolo del film associato a una specifica proiezione.
     *
     * Identifica la proiezione tramite il titolo attuale e la data e ora
     * di inizio. Se il salvataggio non riesce, ripristina il titolo precedente.
     *
     * @param titoloAttuale titolo attuale del film
     * @param dataOra data e ora di inizio della proiezione
     * @param nuovoTitolo nuovo titolo da assegnare al film
     * @return true se la modifica è riuscita, false altrimenti
     */
    public boolean modificaTitoloProiezione(
            String titoloAttuale,
            LocalDateTime dataOra,
            String nuovoTitolo) {

        if (titoloAttuale == null || titoloAttuale.isBlank()
                || dataOra == null
                || nuovoTitolo == null || nuovoTitolo.isBlank()) {

            return false;
        }

        Proiezioni proiezione = cercaProiezione(titoloAttuale, dataOra);

        if (proiezione == null) {

            System.out.println("Proiezione non trovata.");
            return false;
        }

        String vecchioTitolo = proiezione.getFilm().getTitolo();

        proiezione.getFilm().setTitolo(nuovoTitolo.trim());

        if (!salvaTutteLeProiezioni()) {

            proiezione.getFilm().setTitolo(vecchioTitolo);

            return false;
        }

        System.out.println("Titolo del film modificato correttamente.");

        return true;
    }


    /**
     * Modifica la data di una proiezione mantenendo invariato l'orario.
     *
     * @param titolo titolo del film associato alla proiezione
     * @param dataOraAttuale data e ora attuali della proiezione
     * @param nuovaData nuova data della proiezione
     * @return true se la modifica è riuscita, false altrimenti
     */
    public boolean modificaDataProiezione(
            String titolo,
            LocalDateTime dataOraAttuale,
            LocalDate nuovaData) {

        if (titolo == null || titolo.isBlank()
                || dataOraAttuale == null
                || nuovaData == null) {

            return false;
        }

        LocalDateTime nuovaDataOra = LocalDateTime.of(
                nuovaData,
                dataOraAttuale.toLocalTime()
        );

        return modificaDataOraProiezione(
                titolo,
                dataOraAttuale,
                nuovaDataOra
        );
    }


    /**
     * Modifica l'orario di una proiezione mantenendo invariata la data.
     *
     * @param titolo titolo del film associato alla proiezione
     * @param dataOraAttuale data e ora attuali della proiezione
     * @param nuovoOrario nuovo orario della proiezione
     * @return true se la modifica è riuscita, false altrimenti
     */
    public boolean modificaOraProiezione(
            String titolo,
            LocalDateTime dataOraAttuale,
            LocalTime nuovoOrario) {

        if (titolo == null || titolo.isBlank()
                || dataOraAttuale == null
                || nuovoOrario == null) {

            return false;
        }

        LocalDateTime nuovaDataOra = LocalDateTime.of(
                dataOraAttuale.toLocalDate(),
                nuovoOrario
        );

        return modificaDataOraProiezione(
                titolo,
                dataOraAttuale,
                nuovaDataOra
        );
    }


    /**
     * Modifica la data e l'orario di una proiezione.
     *
     * <p>Prima di applicare la modifica verifica che il nuovo intervallo
     * temporale non si sovrapponga a quello di altre proiezioni.
     * Se il salvataggio non riesce, ripristina la data e l'orario precedenti.
     * </p>
     *
     * @param titolo titolo del film associato alla proiezione
     * @param dataOraAttuale data e ora attuali della proiezione
     * @param nuovaDataOra nuova data e ora della proiezione
     * @return true se la modifica è riuscita, false altrimenti
     */
    private boolean modificaDataOraProiezione(
            String titolo,
            LocalDateTime dataOraAttuale,
            LocalDateTime nuovaDataOra) {

        if (nuovaDataOra == null) {
            return false;
        }

        Proiezioni proiezione = cercaProiezione(titolo, dataOraAttuale);

        if (proiezione == null) {

            System.out.println("Proiezione non trovata.");
            return false;
        }

        Proiezioni nuovaProiezione = new Proiezioni(
                proiezione.getIdProiezione(),
                proiezione.getFilm(),
                nuovaDataOra,
                proiezione.getCostoBiglietto()
        );

        if (verificaSovrapposizione(nuovaProiezione, proiezione)) {

            System.out.println(
                    "Il nuovo orario si sovrappone a un'altra proiezione."
            );

            return false;
        }

        LocalDateTime vecchiaDataOra = proiezione.getDataEoraInizio();

        proiezione.setDataEoraInizio(nuovaDataOra);

        if (!salvaTutteLeProiezioni()) {

            proiezione.setDataEoraInizio(vecchiaDataOra);

            return false;
        }

        System.out.println("Data e ora della proiezione modificate correttamente.");

        return true;
    }


    /**
     * Modifica il prezzo del biglietto di una specifica proiezione.
     *
     * Se il salvataggio non riesce, ripristina il prezzo precedente.
     *
     * @param titolo titolo del film associato alla proiezione
     * @param dataOra data e ora di inizio della proiezione
     * @param nuovoPrezzo nuovo prezzo del biglietto
     * @return true se la modifica è riuscita, false altrimenti
     */

    public boolean modificaPrezzoProiezione(
            String titolo,
            LocalDateTime dataOra,
            double nuovoPrezzo) {

        if (titolo == null || titolo.isBlank()
                || dataOra == null
                || nuovoPrezzo <= 0
                || !Double.isFinite(nuovoPrezzo)) {

            return false;
        }

        Proiezioni proiezione = cercaProiezione(titolo, dataOra);

        if (proiezione == null) {

            System.out.println("Proiezione non trovata.");
            return false;
        }

        double vecchioPrezzo = proiezione.getCostoBiglietto();

        proiezione.setCostoBiglietto(nuovoPrezzo);

        if (!salvaTutteLeProiezioni()) {

            proiezione.setCostoBiglietto(vecchioPrezzo);

            return false;
        }

        System.out.println("Prezzo del biglietto modificato correttamente.");

        return true;
    }


    /**
     * Elimina una proiezione dalla repository e aggiorna il file CSV.
     *
     * <p>Se il salvataggio non riesce, reinserisce la proiezione nella
     * posizione che occupava precedentemente nella lista.
     * </p>
     *
     * @param titolo titolo del film associato alla proiezione
     * @param dataOra data e ora di inizio della proiezione
     * @return true se l'eliminazione è riuscita, false altrimenti
     */
    public boolean eliminaProiezione(
            String titolo,
            LocalDateTime dataOra) {

        if (titolo == null || titolo.isBlank() || dataOra == null) {
            return false;
        }

        Proiezioni proiezione = cercaProiezione(titolo, dataOra);

        if (proiezione == null) {

            System.out.println("Proiezione non trovata.");
            return false;
        }

        int indice = proiezioni.indexOf(proiezione);

        proiezioni.remove(proiezione);

        if (!salvaTutteLeProiezioni()) {

            proiezioni.add(indice, proiezione);

            return false;
        }

        System.out.println("Proiezione eliminata correttamente.");

        return true;
    }

    /**
     * Restituisce tutte le proiezioni previste in una determinata data.
     *
     * @param data data da ricercare
     * @return lista delle proiezioni previste nella data indicata;
     *         lista vuota se la data è null o non ci sono risultati
     */
    public List<Proiezioni> cercaProiezioniPerData(LocalDate data) {

        List<Proiezioni> risultati = new ArrayList<>();

        if (data == null) {
            return risultati;
        }

        for (Proiezioni proiezione : proiezioni) {

            if (proiezione.getDataEoraInizio().toLocalDate().equals(data)) {
                risultati.add(proiezione);
            }
        }

        return risultati;
    }
}