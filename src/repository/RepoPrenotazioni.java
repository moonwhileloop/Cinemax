
package repository;

import model.Prenotazione;
import model.Utente;
import model.Proiezioni;
import model.Posto;
import model.Sala;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.csv.CSVPrinter;

import java.io.BufferedWriter;
import java.io.Reader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestisce la persistenza e il recupero delle prenotazioni del cinema.
 *
 * Il repository consente di registrare, cercare, aggiornare ed eliminare
 * le prenotazioni, gestendo l'assegnazione e la disponibilità dei posti
 * per ciascuna proiezione.
 *
 * Le prenotazioni vengono caricate e salvate tramite un file CSV.
 */
public class RepoPrenotazioni {

    private final List<Prenotazione> prenotazioni;

    private static final String FILE_PRENOTAZIONI = "data/prenotazioni.csv";

    private final String filePrenotazioni;

    private final RepoUtenti repoUtenti;
    private final RepoProiezioni repoProiezioni;

    private static final DateTimeFormatter FORMATO_DATA_ORA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final String[] INTESTAZIONI = {
            "codice_prenotazione",
            "email_cliente",
            "titolo_film",
            "data_ora_proiezione",
            "numero_biglietti",
            "data_ora_prenotazione",
            "posti_prenotati",
            "data_ora_ultima_modifica"
    };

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
     * Restituisce una copia della lista delle prenotazioni presenti
     * nel repository.
     *
     * @return nuova lista contenente le prenotazioni registrate
     */
    public List<Prenotazione> getPrenotazioni() {
        return new ArrayList<>(prenotazioni);
    }

    /**
     * Carica le prenotazioni dal file CSV.
     *
     * Verifica l'esistenza del cliente e della proiezione associati a ciascuna
     * prenotazione, controlla la validità dei posti e impedisce conflitti
     * con posti già occupati.
     *
     * Le prenotazioni appartenenti al vecchio formato CSV, prive dei posti
     * assegnati, vengono migrate automaticamente attribuendo i primi posti
     * disponibili.
     *
     * Le prenotazioni non valide o non caricabili vengono ignorate.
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

                LocalDateTime dataOraPrenotazione = null;

                if (record.isSet("data_ora_prenotazione")) {

                    String valoreDataOra =
                            record.get("data_ora_prenotazione");

                    if (valoreDataOra != null && !valoreDataOra.isBlank()) {
                        dataOraPrenotazione = LocalDateTime.parse(
                                valoreDataOra,
                                FORMATO_DATA_ORA
                        );
                    }
                }

                LocalDateTime dataOraUltimaModifica = null;

                if (record.isSet("data_ora_ultima_modifica")) {

                    String valoreUltimaModifica =
                            record.get("data_ora_ultima_modifica");

                    if (valoreUltimaModifica != null
                            && !valoreUltimaModifica.isBlank()) {

                        dataOraUltimaModifica = LocalDateTime.parse(
                                valoreUltimaModifica,
                                FORMATO_DATA_ORA
                        );
                    }
                }

                Utente cliente = repoUtenti.cercaPerMail(email);

                Proiezioni proiezione =
                        repoProiezioni.cercaProiezione(titolo, dataOra);

                if (cliente == null || proiezione == null) {
                    System.out.println(
                            "Prenotazione " + codice +
                                    " non caricata: cliente o proiezione non trovati."
                    );
                    continue;
                }

                List<Posto> postiAssegnati = new ArrayList<>();

                // Controlla se il CSV contiene già i posti assegnati.
                String valorePosti = "";

                if (record.isSet("posti_prenotati")) {
                    valorePosti = record.get("posti_prenotati");
                }

                if (valorePosti != null && !valorePosti.isBlank()) {

                    String[] codiciPosti = valorePosti.split(";");

                    for (String codicePosto : codiciPosti) {

                        Sala sala = new Sala();
                        Posto posto = sala.cercaPosto(codicePosto);

                        if (posto == null) {
                            throw new IllegalArgumentException(
                                    "Posto non valido nella prenotazione " + codice
                            );
                        }

                        postiAssegnati.add(posto);
                    }

                    if (postiAssegnati.size() != numeroBiglietti) {
                        throw new IllegalArgumentException(
                                "Numero di posti non corrispondente alla prenotazione "
                                        + codice
                        );
                    }

                } else {

                    // Migrazione delle vecchie prenotazioni.
                    List<Posto> postiLiberi = getPostiDisponibili(proiezione);

                    if (postiLiberi.size() < numeroBiglietti) {
                        System.out.println(
                                "Prenotazione " + codice +
                                        " non caricata: posti disponibili insufficienti."
                        );
                        continue;
                    }

                    for (int i = 0; i < numeroBiglietti; i++) {
                        postiAssegnati.add(postiLiberi.get(i));
                    }
                }

                // Verifica che i posti non siano già occupati.
                List<Posto> postiOccupati = getPostiOccupati(proiezione);

                boolean conflitto = false;

                for (Posto posto : postiAssegnati) {
                    for (Posto occupato : postiOccupati) {

                        if (posto.getFila().equals(occupato.getFila())
                                && posto.getNumero() == occupato.getNumero()) {
                            conflitto = true;
                            break;
                        }
                    }

                    if (conflitto) {
                        break;
                    }
                }

                if (conflitto) {
                    System.out.println(
                            "Prenotazione " + codice +
                                    " non caricata: uno o più posti risultano già occupati."
                    );
                    continue;
                }

                Prenotazione prenotazione = new Prenotazione(
                        codice,
                        cliente,
                        proiezione,
                        postiAssegnati,
                        dataOraPrenotazione != null
                                ? dataOraPrenotazione
                                : LocalDateTime.now()
                );

                prenotazione.setDataOraUltimaModifica(dataOraUltimaModifica);

                prenotazioni.add(prenotazione);
            }

            System.out.println(
                    "Prenotazioni caricate correttamente: " + prenotazioni.size()
            );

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
     * Calcola il numero totale di biglietti prenotati per una proiezione,
     * contando i posti attualmente occupati.
     *
     * @param proiezione proiezione da verificare
     * @return numero totale di biglietti prenotati
     */
    public int getBigliettiPrenotati(Proiezioni proiezione) {

        return getPostiOccupati(proiezione).size();
    }

    /**
     * Restituisce tutti i posti già occupati per una determinata proiezione.
     *
     * @param proiezione proiezione da verificare
     * @return lista dei posti occupati
     */
    public List<Posto> getPostiOccupati(Proiezioni proiezione) {

        List<Posto> postiOccupati = new ArrayList<>();

        if (proiezione == null) {
            return postiOccupati;
        }

        for (Prenotazione prenotazione : prenotazioni) {

            if (prenotazione.getProiezione() == proiezione) {
                postiOccupati.addAll(prenotazione.getPostiPrenotati());
            }
        }

        return postiOccupati;
    }

    /**
     * Individua tutti i posti ancora liberi nella sala per una determinata
     * proiezione, escludendo quelli già occupati dalle prenotazioni esistenti.
     *
     * @param proiezione proiezione da verificare
     * @return lista dei posti disponibili, oppure lista vuota se la proiezione
     *         è null
     */
    public List<Posto> getPostiDisponibili(Proiezioni proiezione) {

        List<Posto> postiDisponibili = new ArrayList<>();

        if (proiezione == null) {
            return postiDisponibili;
        }

        Sala sala = new Sala();

        List<Posto> postiOccupati = getPostiOccupati(proiezione);

        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 20; j++) {

                Posto posto = sala.getPosto(i, j);

                boolean occupato = false;

                for (Posto postoOccupato : postiOccupati) {

                    if (posto.getFila().equals(postoOccupato.getFila())
                            && posto.getNumero() == postoOccupato.getNumero()) {
                        occupato = true;
                        break;
                    }
                }

                if (!occupato) {
                    postiDisponibili.add(posto);
                }
            }
        }

        return postiDisponibili;
    }

    /**
     * Registra una nuova prenotazione nel repository e nel file CSV.
     *
     * Verifica la validità dei dati, l'unicità del codice di prenotazione,
     * la corrispondenza tra numero di biglietti e posti selezionati,
     * l'assenza di posti già occupati e di selezioni duplicate.
     *
     * @param prenotazione prenotazione da registrare
     * @return true se la prenotazione è stata salvata correttamente,
     *         false altrimenti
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

        if (cercaPrenotazione(
                prenotazione.getCodicePrenotazione()) != null) {

            System.out.println("Codice prenotazione già utilizzato.");
            return false;
        }

        List<Posto> postiOccupati =
                getPostiOccupati(prenotazione.getProiezione());

        List<Posto> postiDaPrenotare =
                prenotazione.getPostiPrenotati();

        if (postiDaPrenotare.size() != prenotazione.getNumeroBigliettiPrenotati()) {
            return false;
        }

        for (Posto posto : postiDaPrenotare) {

            for (Posto occupato : postiOccupati) {

                if (posto.getFila().equals(occupato.getFila())
                        && posto.getNumero() == occupato.getNumero()) {

                    System.out.println("Uno o più posti sono già occupati.");
                    return false;
                }
            }
        }

        // Verifica che non siano stati selezionati posti duplicati.
        for (int i = 0; i < postiDaPrenotare.size(); i++) {
            for (int j = i + 1; j < postiDaPrenotare.size(); j++) {

                if (postiDaPrenotare.get(i).getFila()
                        .equals(postiDaPrenotare.get(j).getFila())
                        && postiDaPrenotare.get(i).getNumero()
                        == postiDaPrenotare.get(j).getNumero()) {

                    System.out.println("Hai selezionato lo stesso posto più volte.");
                    return false;
                }
            }
        }

        if (!aggiornaIntestazioneCSV()) {
            return false;
        }

        if (!salvaPrenotazione(prenotazione)) {
            return false;
        }

        prenotazioni.add(prenotazione);

        System.out.println("Prenotazione registrata correttamente.");

        return true;
    }

    /**
     * Verifica che il file CSV contenga le intestazioni previste dal formato
     * attuale.
     *
     * Se il file non esiste o è vuoto, crea il CSV con le intestazioni corrette.
     * Se necessario, aggiorna il formato del file conservando i dati esistenti.
     *
     * @return true se il formato del CSV è stato verificato o aggiornato
     *         correttamente, false in caso di errore
     */
    private boolean aggiornaIntestazioneCSV() {

        Path percorso = Paths.get(filePrenotazioni);

        try {

            if (percorso.getParent() != null) {
                Files.createDirectories(percorso.getParent());
            }

            if (!Files.exists(percorso) || Files.size(percorso) == 0) {

                try (BufferedWriter writer = Files.newBufferedWriter(
                        percorso,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.TRUNCATE_EXISTING);
                     CSVPrinter csvPrinter = new CSVPrinter(
                             writer,
                             CSVFormat.DEFAULT.builder()
                                     .setHeader(INTESTAZIONI)
                                     .get())) {
                    csvPrinter.flush();
                }

                return true;
            }

            List<List<String>> righe = new ArrayList<>();
            boolean aggiornamentoNecessario;

            try (Reader reader = Files.newBufferedReader(percorso);
                 CSVParser parser = CSVFormat.DEFAULT.builder()
                         .setHeader()
                         .setSkipHeaderRecord(true)
                         .setTrim(true)
                         .get()
                         .parse(reader)) {

                aggiornamentoNecessario =
                        !parser.getHeaderMap().containsKey("posti_prenotati")
                                || !parser.getHeaderMap().containsKey("data_ora_ultima_modifica");

                if (!aggiornamentoNecessario) {
                    return true;
                }

                for (CSVRecord record : parser) {

                    List<String> valori = new ArrayList<>();

                    valori.add(record.get("codice_prenotazione"));
                    valori.add(record.get("email_cliente"));
                    valori.add(record.get("titolo_film"));
                    valori.add(
                            record.isSet("data_ora_prenotazione")
                                    ? record.get("data_ora_prenotazione")
                                    : ""
                    );
                    valori.add(
                            record.isSet("posti_prenotati")
                                    ? record.get("posti_prenotati")
                                    : ""
                    );
                    valori.add(record.get("numero_biglietti"));

                    valori.add(
                            record.isSet("data_ora_prenotazione")
                                    ? record.get("data_ora_prenotazione")
                                    : ""
                    );
                    valori.add(
                            record.isSet("data_ora_ultima_modifica")
                                    ? record.get("data_ora_ultima_modifica")
                                    : ""
                    );

                    // I posti verranno migrati al caricamento.
                    valori.add("");

                    righe.add(valori);
                }
            }

            try (BufferedWriter writer = Files.newBufferedWriter(
                    percorso,
                    StandardOpenOption.TRUNCATE_EXISTING);
                 CSVPrinter csvPrinter = new CSVPrinter(
                         writer,
                         CSVFormat.DEFAULT.builder()
                                 .setHeader(INTESTAZIONI)
                                 .get())) {

                for (List<String> riga : righe) {
                    csvPrinter.printRecord(riga);
                }
            }

            return true;

        } catch (IOException | IllegalArgumentException e) {

            System.out.println(
                    "Errore durante l'aggiornamento del CSV: "
                            + e.getMessage()
            );

            return false;
        }
    }

    /**
     * Salva una singola prenotazione aggiungendola in fondo al CSV.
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
                    prenotazione.getNumeroBigliettiPrenotati(),
                    prenotazione.getDataOraPrenotazione()
                            .format(FORMATO_DATA_ORA),
                    serializzaPosti(prenotazione.getPostiPrenotati()),
                    prenotazione.getDataOraUltimaModifica() != null
                            ? prenotazione.getDataOraUltimaModifica()
                            .format(FORMATO_DATA_ORA)
                            : ""
            );

            return true;

        } catch (IOException e) {

            System.out.println(
                    "Errore durante il salvataggio della prenotazione: "
                            + e.getMessage()
            );

            return false;
        }
    }

    /**
     * Converte l'elenco dei posti in una stringa separata da punto e virgola.
     *
     * @param posti elenco dei posti
     * @return stringa contenente i codici dei posti
     */
    private String serializzaPosti(List<Posto> posti) {

        List<String> codici = new ArrayList<>();

        for (Posto posto : posti) {
            codici.add(posto.toString());
        }

        return String.join(";", codici);
    }

    /**
     * Elimina una prenotazione dal repository e aggiorna il file CSV.
     *
     * Se il salvataggio non riesce, ripristina la prenotazione nella lista
     * del repository.
     *
     * @param codicePrenotazione codice identificativo della prenotazione
     * @return true se l'eliminazione è stata completata correttamente,
     *         false altrimenti
     */
    public boolean eliminaPrenotazione(String codicePrenotazione) {

        if (codicePrenotazione == null || codicePrenotazione.isBlank()) {
            return false;
        }

        Prenotazione prenotazione = cercaPrenotazione(codicePrenotazione);

        if (prenotazione == null) {
            System.out.println("Prenotazione non trovata.");
            return false;
        }

        prenotazioni.remove(prenotazione);

        if (!salvaTutteLePrenotazioni()) {
            prenotazioni.add(prenotazione);
            return false;
        }
        return true;
    }

    /**
     * Riscrive tutte le prenotazioni nel CSV.
     *
     * @return true se il salvataggio è riuscito
     */
    private boolean salvaTutteLePrenotazioni() {

        Path percorso = Paths.get(filePrenotazioni);

        try (BufferedWriter writer = Files.newBufferedWriter(
                percorso,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
        );
             CSVPrinter csvPrinter = new CSVPrinter(
                     writer,
                     CSVFormat.DEFAULT.builder()
                             .setHeader(INTESTAZIONI)
                             .get())) {

            for (Prenotazione prenotazione : prenotazioni) {

                csvPrinter.printRecord(
                        prenotazione.getCodicePrenotazione(),
                        prenotazione.getCliente().getEmail(),
                        prenotazione.getProiezione().getFilm().getTitolo(),
                        prenotazione.getProiezione()
                                .getDataEoraInizio()
                                .format(FORMATO_DATA_ORA),
                        prenotazione.getNumeroBigliettiPrenotati(),
                        prenotazione.getDataOraPrenotazione()
                                .format(FORMATO_DATA_ORA),
                        serializzaPosti(prenotazione.getPostiPrenotati()),
                        prenotazione.getDataOraUltimaModifica() != null
                                ? prenotazione.getDataOraUltimaModifica()
                                .format(FORMATO_DATA_ORA)
                                : ""
                );
            }

            return true;

        } catch (IOException e) {

            System.out.println(
                    "Errore durante il salvataggio delle prenotazioni: "
                            + e.getMessage()
            );

            return false;
        }
    }

    /**
     * Cerca tutte le prenotazioni associate a un indirizzo email.
     *
     * @param email indirizzo email del cliente
     * @return lista delle prenotazioni del cliente
     */
    public List<Prenotazione> cercaPrenotazioniPerEmail(String email) {

        List<Prenotazione> risultati = new ArrayList<>();

        if (email == null || email.isBlank()) {
            return risultati;
        }

        for (Prenotazione prenotazione : prenotazioni) {

            if (prenotazione.getCliente().getEmail()
                    .equalsIgnoreCase(email)) {

                risultati.add(prenotazione);
            }
        }

        return risultati;
    }

    /**
     * Salva nel file CSV le modifiche apportate a una prenotazione
     * già presente nel repository.
     *
     * @param prenotazione prenotazione modificata
     * @return true se il salvataggio è riuscito, false se la prenotazione
     *         non è presente nel repository o si è verificato un errore
     */
    public boolean aggiornaPrenotazione(Prenotazione prenotazione) {

        if (prenotazione == null || !prenotazioni.contains(prenotazione)) {
            return false;
        }

        return salvaTutteLePrenotazioni();
    }

    /**
     * Verifica se nel repository è presente almeno una prenotazione
     * associata alla proiezione indicata.
     *
     * @param proiezione proiezione da verificare
     * @return true se esiste almeno una prenotazione associata,
     *         false altrimenti
     */
    public boolean esistonoPrenotazioniPerProiezione(Proiezioni proiezione) {

        if (proiezione == null) {
            return false;
        }

        for (Prenotazione prenotazione : prenotazioni) {

            if (prenotazione.getProiezione() == proiezione) {
                return true;
            }
        }

        return false;
    }
}