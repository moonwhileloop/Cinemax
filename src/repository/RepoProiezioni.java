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

            System.out.println(
                    "Proiezioni caricate correttamente: " + proiezioni.size()
            );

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
     * @param proiezioneDaEscludere proiezione da escludere dal controllo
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
     * Salva una proiezione nel file CSV.
     *
     * @param proiezione proiezione da salvare
     * @return true se il salvataggio è riuscito, false altrimenti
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
     * Genera una riga CSV a partire da una proiezione.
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
     * Gestisce le virgolette presenti nei campi testuali del CSV.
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
     * @param titoloAttuale titolo attuale del film
     * @param dataOra data e ora della proiezione
     * @param nuovoTitolo nuovo titolo del film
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
     * @param titolo titolo del film
     * @param dataOraAttuale data e ora attuali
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
     * @param titolo titolo del film
     * @param dataOraAttuale data e ora attuali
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
     * Metodo interno condiviso dalle modifiche della data e dell'orario.
     *
     * @param titolo titolo del film
     * @param dataOraAttuale data e ora attuali
     * @param nuovaDataOra nuova data e ora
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
     * @param titolo titolo del film
     * @param dataOra data e ora della proiezione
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
     * Elimina una proiezione esistente dalla repository.
     *
     * @param titolo titolo del film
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
     * @return lista delle proiezioni previste nella data indicata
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