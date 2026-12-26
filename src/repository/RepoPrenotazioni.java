
package repository;

import model.Prenotazione;
import model.Utente;
import model.Proiezioni;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.csv.CSVPrinter;

import java.io.BufferedWriter;
import java.nio.file.StandardOpenOption;
import java.io.Reader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class RepoPrenotazioni {

    private final List<Prenotazione> prenotazioni;

    private static final String FILE_PRENOTAZIONI = "data/prenotazioni.csv";

    private final String filePrenotazioni;

    private final RepoUtenti repoUtenti;
    private final RepoProiezioni repoProiezioni;

    private static final DateTimeFormatter FORMATO_DATA_ORA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Crea il repository utilizzando il percorso predefinito.
     *
     * @param repoUtenti repository degli utenti
     * @param repoProiezioni repository delle proiezioni
     */
    public RepoPrenotazioni(
            RepoUtenti repoUtenti,
            RepoProiezioni repoProiezioni) {

        this(repoUtenti, repoProiezioni, FILE_PRENOTAZIONI);
    }

    /**
     * Crea il repository utilizzando un percorso personalizzato.
     *
     * @param repoUtenti repository degli utenti
     * @param repoProiezioni repository delle proiezioni
     * @param filePrenotazioni percorso del CSV
     */
    public RepoPrenotazioni(
            RepoUtenti repoUtenti,
            RepoProiezioni repoProiezioni,
            String filePrenotazioni) {

        this.repoUtenti = repoUtenti;
        this.repoProiezioni = repoProiezioni;
        this.filePrenotazioni = filePrenotazioni;

        this.prenotazioni = new ArrayList<>();

        caricaPrenotazioni();
    }

    /**
     * Restituisce una copia della lista delle prenotazioni.
     *
     * @return lista delle prenotazioni
     */
    public List<Prenotazione> getPrenotazioni() {
        return new ArrayList<>(prenotazioni);
    }

    /**
     * Carica le prenotazioni dal file CSV.
     */
    private void caricaPrenotazioni() {

        Path percorso = Paths.get(filePrenotazioni);

        if (!Files.exists(percorso)) {
            System.out.println("File delle prenotazioni non trovato.");
            return;
        }

        try (Reader reader = Files.newBufferedReader(percorso);
             CSVParser parser = CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setTrim(true)
                     .get()
                     .parse(reader)) {

            for (CSVRecord record : parser) {

                String codice = record.get("codice_prenotazione");
                String email = record.get("email_cliente");
                String titolo = record.get("titolo_film");

                LocalDateTime dataOra = LocalDateTime.parse(
                        record.get("data_ora_proiezione"),
                        FORMATO_DATA_ORA
                );

                int numeroBiglietti = Integer.parseInt(
                        record.get("numero_biglietti")
                );

                // Recupera il cliente tramite email
                Utente cliente = repoUtenti.cercaPerMail(email);

                // Recupera la proiezione tramite titolo e data/ora
                Proiezioni proiezione =
                        repoProiezioni.cercaProiezione(titolo, dataOra);

                // Verifica che cliente e proiezione esistano
                if (cliente == null || proiezione == null) {
                    System.out.println(
                            "Prenotazione " + codice +
                                    " non caricata: cliente o proiezione non trovati."
                    );
                    continue;
                }

                Prenotazione prenotazione = new Prenotazione(
                        codice,
                        cliente,
                        proiezione,
                        numeroBiglietti
                );

                prenotazioni.add(prenotazione);
            }

        } catch (IOException | IllegalArgumentException e) {
            System.out.println(
                    "Errore durante il caricamento delle prenotazioni: "
                            + e.getMessage()
            );
        }
    }

    /**
     * Cerca una prenotazione tramite il suo codice.
     *
     * @param codicePrenotazione codice da cercare
     * @return prenotazione trovata oppure null
     */
    public Prenotazione cercaPrenotazione(String codicePrenotazione) {

        if (codicePrenotazione == null || codicePrenotazione.isBlank()) {
            return null;
        }

        for (Prenotazione prenotazione : prenotazioni) {

            if (prenotazione.getCodicePrenotazione()
                    .equalsIgnoreCase(codicePrenotazione)) {

                return prenotazione;
            }
        }

        return null;
    }


    /**
     * Calcola il numero di biglietti già prenotati per una proiezione.
     *
     * @param proiezione proiezione da verificare
     * @return numero totale di biglietti prenotati
     */
    public int getBigliettiPrenotati(Proiezioni proiezione) {

        if (proiezione == null) {
            return 0;
        }

        int totale = 0;

        for (Prenotazione prenotazione : prenotazioni) {

            if (prenotazione.getProiezione() == proiezione) {
                totale += prenotazione.getNumeroBigliettiPrenotati();
            }
        }

        return totale;
    }


    /**
     * Aggiunge una nuova prenotazione e la salva nel CSV.
     *
     * @param prenotazione prenotazione da aggiungere
     * @return true se l'inserimento è riuscito
     */
    public boolean aggiungiPrenotazione(Prenotazione prenotazione) {

        if (prenotazione == null ||
                prenotazione.getCodicePrenotazione() == null ||
                prenotazione.getCodicePrenotazione().isBlank() ||
                prenotazione.getCliente() == null ||
                prenotazione.getProiezione() == null ||
                prenotazione.getNumeroBigliettiPrenotati() <= 0) {

            System.out.println("Dati della prenotazione non validi.");
            return false;
        }

        // Controllo dell'unicità del codice
        if (cercaPrenotazione(
                prenotazione.getCodicePrenotazione()) != null) {

            System.out.println("Codice prenotazione già utilizzato.");
            return false;
        }

        // Controllo dei posti disponibili
        int postiOccupati = getBigliettiPrenotati(
                prenotazione.getProiezione());

        int postiDisponibili =
                prenotazione.getProiezione().getPostiDisponibili(postiOccupati);

        if (prenotazione.getNumeroBigliettiPrenotati() >
                postiDisponibili) {

            System.out.println("Posti disponibili insufficienti.");
            return false;
        }

        // Salvataggio su CSV
        if (!salvaPrenotazione(prenotazione)) {
            return false;
        }

        prenotazioni.add(prenotazione);

        System.out.println("Prenotazione registrata correttamente.");

        return true;
    }


    /**
     * Salva una prenotazione nel file CSV.
     *
     * @param prenotazione prenotazione da salvare
     * @return true se il salvataggio è riuscito
     */
    private boolean salvaPrenotazione(Prenotazione prenotazione) {

        Path percorso = Paths.get(filePrenotazioni);

        try (BufferedWriter writer = Files.newBufferedWriter(
                percorso,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );
             CSVPrinter csvPrinter = new CSVPrinter(
                     writer,
                     CSVFormat.DEFAULT
             )) {

            csvPrinter.printRecord(
                    prenotazione.getCodicePrenotazione(),
                    prenotazione.getCliente().getEmail(),
                    prenotazione.getProiezione().getFilm().getTitolo(),
                    prenotazione.getProiezione()
                            .getDataEoraInizio()
                            .format(FORMATO_DATA_ORA),
                    prenotazione.getNumeroBigliettiPrenotati()
            );

            csvPrinter.flush();

            return true;

        } catch (IOException e) {

            System.out.println(
                    "Errore durante il salvataggio della prenotazione: "
                            + e.getMessage()
            );

            return false;
        }
    }


    public boolean eliminaPrenotazione(String codicePrenotazione) {

        // Verifica che il codice sia valido
        if (codicePrenotazione == null || codicePrenotazione.isBlank()) {
            return false;
        }

        // Cerca la prenotazione
        Prenotazione prenotazione = cercaPrenotazione(codicePrenotazione);

        if (prenotazione == null) {
            System.out.println("Prenotazione non trovata.");
            return false;
        }

        // Rimuove la prenotazione dalla lista
        prenotazioni.remove(prenotazione);

        // Aggiorna il file CSV
        if (!salvaTutteLePrenotazioni()) {
            prenotazioni.add(prenotazione);
            return false;
        }

        System.out.println("Prenotazione eliminata correttamente.");
        return true;
    }


    private boolean salvaTutteLePrenotazioni() {

        Path percorso = Paths.get(filePrenotazioni);

        // Intestazioni del CSV
        String[] intestazioni = {
                "codice_prenotazione",
                "email_cliente",
                "titolo_film",
                "data_ora_proiezione",
                "numero_biglietti"
        };

        // Riscrive il file da zero
        try (BufferedWriter writer = Files.newBufferedWriter(
                percorso,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
        )) {

            CSVFormat formato = CSVFormat.DEFAULT.builder()
                    .setHeader(intestazioni)
                    .build();

            try (CSVPrinter csvPrinter = new CSVPrinter(writer, formato)) {

                for (Prenotazione prenotazione : prenotazioni) {

                    csvPrinter.printRecord(
                            prenotazione.getCodicePrenotazione(),
                            prenotazione.getCliente().getEmail(),
                            prenotazione.getProiezione().getFilm().getTitolo(),
                            prenotazione.getProiezione()
                                    .getDataEoraInizio()
                                    .format(FORMATO_DATA_ORA),
                            prenotazione.getNumeroBigliettiPrenotati()
                    );
                }
            }

            return true;

        } catch (IOException e) {
            System.out.println("Errore durante il salvataggio delle prenotazioni: "
                    + e.getMessage());
            return false;
        }
    }
}
