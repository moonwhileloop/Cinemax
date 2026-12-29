package repository;

import model.Prenotazione;
import model.Utente;
import model.Proiezioni;
import model.Posto;
import model.Sala;
import repository.RepoProiezioni;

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
 * <p>Il repository consente di registrare, cercare, aggiornare ed eliminare
 * le prenotazioni gestendo l'assegnazione e la disponibilità dei posti
 * per ciascuna proiezione.
 * </p>
 *
 * <p>Le prenotazioni vengono caricate da un file CSV all'avvio del repository
 * e salvate sullo stesso file durante le operazioni di modifica.
 * </p>
 */
public class RepoPrenotazioni {

    private final List<Prenotazione> prenotazioni;

    private static final String FILE_PRENOTAZIONI = "data/prenotazioni.csv";

    private final String filePrenotazioni;

    private final RepoUtenti repoUtenti;
    private final repository.RepoProiezioni repoProiezioni;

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
     * Crea il repository utilizzando il percorso predefinito per il file CSV.
     *
     * @param repoUtenti repository utilizzato per recuperare i dati dei clienti
     * @param repoProiezioni repository utilizzato per recuperare le proiezioni
     */
    public RepoPrenotazioni(
            RepoUtenti repoUtenti,
            RepoProiezioni repoProiezioni) {

        this(repoUtenti, repoProiezioni, FILE_PRENOTAZIONI);
    }

    /**
     * Crea il repository utilizzando un percorso personalizzato per il file CSV.
     *
     * @param repoUtenti repository utilizzato per recuperare i dati dei clienti
     * @param repoProiezioni repository utilizzato per recuperare le proiezioni
     * @param filePrenotazioni percorso del file CSV contenente le prenotazioni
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
     * Restituisce una copia della lista delle prenotazioni presenti nel repository.
     *
     * <p> La lista restituita è indipendente dalla lista interna del repository,
     * ma contiene riferimenti agli stessi oggetti Prenotazione.
     * </p>
     *
     * @return nuova lista contenente le prenotazioni registrate
     */
    public List<Prenotazione> getPrenotazioni() {
        return new ArrayList<>(prenotazioni);
    }

    /**
     * Carica le prenotazioni dal file CSV.
     *
     * <p>Per ogni record verifica l'esistenza del cliente e della proiezione
     * associati, controlla la validità dei posti assegnati e impedisce
     * conflitti con posti già occupati.
     * </p>
     *
     * <p>Le prenotazioni appartenenti a un precedente formato CSV prive
     * dell'indicazione dei posti assegnati vengono migrate automaticamente
     * attribuendo i primi posti disponibili.
     * </p>
     *
     * <p>Le prenotazioni non valide o non caricabili vengono ignorate.</p>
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

        } catch (IOException | IllegalArgumentException e) {
            System.out.println(
                    "Errore durante il caricamento delle prenotazioni: "
                            + e.getMessage()
            );
        }
    }

    /**
     * Cerca una prenotazione utilizzando il relativo codice identificativo.
     *
     * <p>Il confronto tra i codici non distingue tra lettere maiuscole
     * e minuscole.
     * </p>
     *
     * @param codicePrenotazione codice identificativo della prenotazione
     * @return prenotazione corrispondente al codice indicato oppure null
     *         se il codice è nullo, vuoto o non è presente nel repository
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
     * Restituisce il numero totale di biglietti prenotati per una proiezione
     * calcolandolo in base al numero di posti occupati.
     *
     * @param proiezione proiezione di cui verificare i biglietti prenotati
     * @return numero totale di biglietti prenotati per la proiezione
     */
    public int getBigliettiPrenotati(Proiezioni proiezione) {

        return getPostiOccupati(proiezione).size();
    }

    /**
     * Restituisce tutti i posti occupati dalle prenotazioni associate
     * alla proiezione indicata.
     *
     * <p>L'associazione viene verificata confrontando i riferimenti
     * agli oggetti Proiezioni.
     * </p>
     *
     * @param proiezione proiezione di cui verificare i posti occupati
     * @return lista dei posti occupati oppure lista vuota se la proiezione è null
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
     * Individua tutti i posti ancora disponibili nella sala per la proiezione
     * indicata escludendo quelli già occupati dalle prenotazioni esistenti.
     *
     * @param proiezione proiezione di cui verificare la disponibilità dei posti
     * @return lista dei posti disponibili oppure lista vuota se la proiezione è null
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
     * <p>Prima del salvataggio verifica la validità dei dati della prenotazione,
     * l'unicità del codice identificativo, la corrispondenza tra il numero
     * di biglietti e i posti selezionati, l'assenza di posti già occupati
     * e di selezioni duplicate.
     * </p>
     *
     * <p> Se il salvataggio sul file CSV riesce, la prenotazione viene aggiunta
     * alla lista interna del repository.
     * </p>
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
     * Verifica che il file CSV utilizzi le intestazioni previste dal formato
     * attuale.
     *
     * <p>Se il file non esiste o è vuoto viene creato con le intestazioni
     * corrette. Se il formato è precedente, il file viene aggiornato
     * conservando i dati esistenti.
     * </p>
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
     * Salva una singola prenotazione aggiungendola in fondo al file CSV.
     *
     * @param prenotazione prenotazione da salvare
     * @return true se il salvataggio è riuscito, false in caso di errore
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
     * Converte una lista di posti nella relativa rappresentazione testuale
     * concatenando i codici identificativi mediante il separatore punto e virgola.
     *
     * @param posti lista dei posti da serializzare
     * @return stringa contenente i codici identificativi dei posti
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
     * <p>Se il salvataggio delle modifiche non riesce, la prenotazione
     * viene reinserita nella lista interna del repository.
     * </p>
     *
     * @param codicePrenotazione codice identificativo della prenotazione da eliminare
     * @return true se l'eliminazione è stata completata correttamente,
     *         false se il codice non è valido, la prenotazione non esiste
     *         o si verifica un errore durante il salvataggio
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
     * Riscrive il file CSV utilizzando le intestazioni previste e salvando
     * tutte le prenotazioni attualmente presenti nel repository.
     *
     * @return true se il salvataggio è riuscito, false in caso di errore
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
     * Cerca tutte le prenotazioni associate a un determinato indirizzo email.
     *
     * <p>Il confronto tra gli indirizzi email non distingue tra lettere
     * maiuscole e minuscole.
     * </p>
     *
     * @param email indirizzo email del cliente
     * @return lista delle prenotazioni associate all'indirizzo email indicato
     *         oppure lista vuota se l'indirizzo è nullo, vuoto o non ha corrispondenze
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
     * <p>L'associazione viene verificata confrontando i riferimenti
     * agli oggetti Proiezioni.
     * </p>
     *
     * @param proiezione proiezione di cui verificare la presenza di prenotazioni
     * @return true se esiste almeno una prenotazione associata alla proiezione,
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