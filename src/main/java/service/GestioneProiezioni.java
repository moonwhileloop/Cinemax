package service;

import model.Film;
import model.Proiezioni;
import repository.RepoProiezioni;
import repository.RepoPrenotazioni;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Scanner;

/**
 * Gestisce le operazioni relative alla programmazione delle proiezioni
 * cinematografiche riservate al proiezionista.
 *
 * <p>Consente di aggiungere nuove proiezioni, modificare quelle esistenti
 * ed eliminarle interagendo con i repository delle proiezioni e delle
 * prenotazioni.
 * </p>
 *
 * <p>Prima di consentire la modifica o l'eliminazione di una proiezione,
 * verifica che non siano presenti prenotazioni associate preservando
 * così la coerenza dei dati.
 * </p>
 */
public class GestioneProiezioni {

    private final RepoProiezioni repoProiezioni;
    private final RepoPrenotazioni repoPrenotazioni;
    private final Scanner scanner;

    private static final DateTimeFormatter FORMATO_DATA_ORA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm")
                    .withResolverStyle(ResolverStyle.STRICT);

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    private static final DateTimeFormatter FORMATO_ORA =
            DateTimeFormatter.ofPattern("HH:mm")
                    .withResolverStyle(ResolverStyle.STRICT);

    /**
     * Inizializza il servizio per la gestione delle proiezioni.
     *
     * <p>Riceve i repository necessari per accedere alle proiezioni e alle
     * prenotazioni oltre allo scanner utilizzato per acquisire gli input
     * del proiezionista.
     * </p>
     *
     * @param repoProiezioni repository utilizzato per gestire le proiezioni
     * @param repoPrenotazioni repository utilizzato per verificare le prenotazioni associate
     * @param scanner scanner utilizzato per leggere gli input del proiezionista
     */
    public GestioneProiezioni(
            RepoProiezioni repoProiezioni,
            RepoPrenotazioni repoPrenotazioni,
            Scanner scanner) {

        this.repoProiezioni = repoProiezioni;
        this.repoPrenotazioni = repoPrenotazioni;
        this.scanner = scanner;
    }

    /**
     * Avvia il menu riservato al proiezionista.
     *
     * <p>Permette di aggiungere, modificare ed eliminare le proiezioni
     * cinematografiche. Il menu rimane attivo fino alla selezione
     * dell'opzione di logout.
     * </p>
     */
    public void avviaMenuProiezionista() {

        int scelta;

        do {
            System.out.println("\n===== MENU PROIEZIONISTA =====");
            System.out.println("1. Aggiungi una proiezione");
            System.out.println("2. Modifica una proiezione");
            System.out.println("3. Elimina una proiezione");
            System.out.println("0. Logout");

            scelta = leggiIntero("Seleziona un'opzione: ");

            switch (scelta) {
                case 1 -> aggiungiProiezione();
                case 2 -> modificaProiezione();
                case 3 -> eliminaProiezione();
                case 0 -> System.out.println("Logout effettuato.");
                default -> System.out.println("Scelta non valida.");
            }

        } while (scelta != 0);
    }

    /**
     * Permette al proiezionista di programmare una nuova proiezione.
     *
     * <p>Ricerca il film nel catalogo esistente tramite il titolo inserito.
     * Se il film non è presente ne richiede i dati e crea un nuovo oggetto
     * {@code Film}.
     * </p>
     *
     * <p>Successivamente acquisisce la data, l'ora e il prezzo del biglietto,
     * creando un nuovo oggetto {@code Proiezioni} e delegandone l'inserimento
     * al repository.
     * </p>
     */
    public void aggiungiProiezione() {

        System.out.println("\n===== AGGIUNGI PROIEZIONE =====");

        String titolo = leggiTesto("Titolo del film: ");

        Film film = repoProiezioni.cercaFilmPerTitolo(titolo);

        if (film == null) {

            System.out.println("\nInserimento dati del nuovo film:");

            String genere = leggiTesto("Genere: ");
            String regista = leggiTesto("Regista: ");
            int anno = leggiInteroPositivo("Anno di uscita: ");
            int durata = leggiInteroPositivo("Durata in minuti: ");
            int etaMinima = leggiIntero("Età minima: ");

            while (etaMinima < 0) {
                System.out.println("L'età minima non può essere negativa.");
                etaMinima = leggiIntero("Età minima: ");
            }

            film = new Film(
                    titolo,
                    genere,
                    regista,
                    anno,
                    durata,
                    etaMinima
            );

        } else {
            System.out.println("Film già presente nel catalogo delle proiezioni.");
        }

        LocalDateTime dataOra = leggiDataOra(
                "Data e ora della proiezione (dd/MM/yyyy HH:mm): "
        );

        double prezzo = leggiPrezzo();

        Proiezioni nuovaProiezione = new Proiezioni(
                0,
                film,
                dataOra,
                prezzo
        );

        repoProiezioni.aggiungiProiezione(nuovaProiezione);
    }


    /**
     * Permette al proiezionista di modificare una proiezione esistente.
     *
     * <p>Identifica la proiezione tramite il titolo del film e la data e ora
     * di inizio. Prima di consentire le modifiche verifica che non esistano
     * prenotazioni associate alla proiezione.
     * </p>
     *
     * <p>Se sono presenti prenotazioni l'operazione viene interrotta.
     * In caso contrario permette di modificare il titolo del film,
     * la data, l'orario o il prezzo del biglietto.</p>
     */
    public void modificaProiezione() {

        System.out.println("\n===== MODIFICA PROIEZIONE =====");

        String titolo = leggiTesto("Titolo attuale del film: ");

        LocalDateTime dataOraAttuale = leggiDataOra(
                "Data e ora attuali della proiezione (dd/MM/yyyy HH:mm): "
        );

        Proiezioni proiezione = repoProiezioni.cercaProiezione(
                titolo,
                dataOraAttuale
        );

        if (proiezione == null) {
            System.out.println("Proiezione non trovata. Verifica titolo e data/ora.");
            return;
        }

        // Verifica che non esistano prenotazioni associate alla proiezione.
        if (repoPrenotazioni.esistonoPrenotazioniPerProiezione(proiezione)) {
            System.out.println(
                    "Impossibile modificare la proiezione: " +
                            "sono presenti prenotazioni associate."
            );
            return;
        }

        int scelta;

        do {
            System.out.println("\n===== MODIFICA PROIEZIONE =====");
            System.out.println("Proiezione selezionata: "
                    + proiezione.getFilm().getTitolo());
            System.out.println("Data e ora: "
                    + proiezione.getDataEoraInizio().format(FORMATO_DATA_ORA));
            System.out.println("Prezzo: €" + proiezione.getCostoBiglietto());

            System.out.println("\n1. Modifica titolo del film");
            System.out.println("2. Modifica data della proiezione");
            System.out.println("3. Modifica orario della proiezione");
            System.out.println("4. Modifica prezzo del biglietto");
            System.out.println("0. Torna indietro");

            scelta = leggiIntero("Seleziona un'opzione: ");

            switch (scelta) {

                case 1 -> modificaTitolo(proiezione);

                case 2 -> modificaDataProiezione(proiezione);

                case 3 -> modificaOraProiezione(proiezione);

                case 4 -> modificaPrezzo(proiezione);

                case 0 -> System.out.println("Ritorno al menu precedente.");

                default -> System.out.println("Scelta non valida.");
            }

        } while (scelta != 0);
    }


    /**
     * Modifica il titolo del film associato alla proiezione selezionata.
     *
     * <p>Acquisisce il nuovo titolo e delega l'aggiornamento al repository
     * delle proiezioni.
     * </p>
     *
     * @param proiezione proiezione di cui modificare il titolo del film
     */
    private void modificaTitolo(Proiezioni proiezione) {

        System.out.println("\n===== MODIFICA TITOLO =====");

        String nuovoTitolo = leggiTesto("Nuovo titolo: ");

        repoProiezioni.modificaTitoloProiezione(
                proiezione.getFilm().getTitolo(),
                proiezione.getDataEoraInizio(),
                nuovoTitolo
        );
    }

    /**
     * Modifica la data della proiezione mantenendo invariato l'orario.
     *
     * <p>Acquisisce la nuova data e delega l'aggiornamento al repository
     * delle proiezioni.</p>
     *
     * @param proiezione proiezione di cui modificare la data
     */
    private void modificaDataProiezione(Proiezioni proiezione) {

        System.out.println("\n===== MODIFICA DATA =====");

        LocalDate nuovaData = leggiData(
                "Nuova data (dd/MM/yyyy): "
        );

        repoProiezioni.modificaDataProiezione(
                proiezione.getFilm().getTitolo(),
                proiezione.getDataEoraInizio(),
                nuovaData
        );
    }

    /**
     * Modifica l'orario della proiezione mantenendo invariata la data.
     *
     * <p>Acquisisce il nuovo orario e delega l'aggiornamento al repository
     * delle proiezioni.
     * </p>
     *
     * @param proiezione proiezione di cui modificare l'orario
     */
    private void modificaOraProiezione(Proiezioni proiezione) {

        System.out.println("\n===== MODIFICA ORARIO =====");

        LocalTime nuovoOrario = leggiOrario(
                "Nuovo orario (HH:mm): "
        );

        repoProiezioni.modificaOraProiezione(
                proiezione.getFilm().getTitolo(),
                proiezione.getDataEoraInizio(),
                nuovoOrario
        );
    }

    /**
     * Modifica il prezzo del biglietto della proiezione selezionata.
     *
     * <p>Acquisisce il nuovo prezzo e delega l'aggiornamento al repository
     * delle proiezioni.
     * </p>
     *
     * @param proiezione proiezione di cui modificare il prezzo del biglietto
     */
    private void modificaPrezzo(Proiezioni proiezione) {

        System.out.println("\n===== MODIFICA PREZZO =====");

        double nuovoPrezzo = leggiPrezzo();

        repoProiezioni.modificaPrezzoProiezione(
                proiezione.getFilm().getTitolo(),
                proiezione.getDataEoraInizio(),
                nuovoPrezzo
        );
    }

    /**
     * Permette al proiezionista di eliminare una proiezione esistente.
     *
     * <p>Identifica la proiezione tramite il titolo del film e la data e ora
     * di inizio. Prima di procedere, verifica che non esistano prenotazioni
     * associate alla proiezione.</p>
     *
     * <p>Se sono presenti prenotazioni, l'eliminazione viene impedita.
     * In caso contrario, richiede una conferma prima di delegare
     * l'eliminazione al repository.</p>
     */
    public void eliminaProiezione() {

        System.out.println("\n===== ELIMINA PROIEZIONE =====");

        String titolo = leggiTesto("Titolo del film: ");

        LocalDateTime dataOra = leggiDataOra(
                "Data e ora della proiezione (dd/MM/yyyy HH:mm): "
        );

        Proiezioni proiezione = repoProiezioni.cercaProiezione(
                titolo,
                dataOra
        );

        if (proiezione == null) {
            System.out.println("Proiezione non trovata.");
            return;
        }

        if (repoPrenotazioni.esistonoPrenotazioniPerProiezione(proiezione)) {
            System.out.println(
                    "Impossibile eliminare la proiezione: " +
                            "sono presenti prenotazioni associate."
            );
            return;
        }

        System.out.print(
                "Confermi l'eliminazione della proiezione? (s/n): "
        );

        String conferma = scanner.nextLine().trim();

        if (conferma.equalsIgnoreCase("s")) {
            repoProiezioni.eliminaProiezione(titolo, dataOra);
        } else {
            System.out.println("Eliminazione annullata.");
        }
    }

    /**
     * Acquisisce una stringa non vuota da input.
     *
     * <p>Continua a richiedere il valore finché non viene inserito un testo
     * contenente almeno un carattere.
     * </p>
     *
     * @param messaggio messaggio da mostrare all'utente
     * @return testo inserito, senza spazi iniziali o finali
     */
    private String leggiTesto(String messaggio) {

        String valore;

        do {
            System.out.print(messaggio);
            valore = scanner.nextLine().trim();

            if (valore.isEmpty()) {
                System.out.println("Il campo non può essere vuoto.");
            }

        } while (valore.isEmpty());

        return valore;
    }

    /**
     * Acquisisce un numero intero da input.
     *
     * <p>In caso di inserimento non valido richiede nuovamente il valore
     * fino all'acquisizione di un numero intero.</p>
     *
     * @param messaggio messaggio da mostrare all'utente
     * @return numero intero inserito
     */
    private int leggiIntero(String messaggio) {

        while (true) {
            System.out.print(messaggio);

            try {
                return Integer.parseInt(scanner.nextLine().trim());

            } catch (NumberFormatException e) {
                System.out.println("Inserisci un numero intero valido.");
            }
        }
    }

    /**
     * Acquisisce un numero intero strettamente positivo.
     *
     * <p>Continua a richiedere il valore finché non viene inserito un numero
     * maggiore di zero.
     * </p>
     *
     * @param messaggio messaggio da mostrare all'utente
     * @return numero intero positivo inserito
     */
    private int leggiInteroPositivo(String messaggio) {

        int valore;

        do {
            valore = leggiIntero(messaggio);

            if (valore <= 0) {
                System.out.println("Il valore deve essere maggiore di zero.");
            }

        } while (valore <= 0);

        return valore;
    }

    /**
     * Acquisisce una data e un'ora future nel formato dd/MM/uuuu HH:mm.
     *
     * <p>Verifica la correttezza del formato e che la data e l'ora inserite
     * siano successive al momento corrente. In caso contrario richiede
     * nuovamente l'inserimento.
     * </p>
     *
     * @param messaggio messaggio da mostrare all'utente
     * @return data e ora inserite
     */
    private LocalDateTime leggiDataOra(String messaggio) {

        while (true) {
            System.out.print(messaggio);

            try {
                LocalDateTime dataOra = LocalDateTime.parse(
                        scanner.nextLine().trim(),
                        FORMATO_DATA_ORA
                );

                if (!dataOra.isAfter(LocalDateTime.now())) {
                    System.out.println(
                            "La data e l'ora della proiezione devono essere future."
                    );
                    continue;
                }

                return dataOra;

            } catch (DateTimeParseException e) {
                System.out.println(
                        "Formato non valido. Esempio: 15/01/2030 18:30"
                );
            }
        }
    }

    /**
     * Acquisisce una data futura nel formato dd/MM/uuuu.
     *
     * <p>Verifica la correttezza del formato e che la data inserita sia
     * successiva alla data corrente. In caso contrario richiede
     * nuovamente l'inserimento.
     * </p>
     *
     * @param messaggio messaggio da mostrare all'utente
     * @return data inserita
     */
    private LocalDate leggiData(String messaggio) {

        while (true) {
            System.out.print(messaggio);

            try {
                LocalDate data = LocalDate.parse(
                        scanner.nextLine().trim(),
                        FORMATO_DATA
                );

                if (!data.isAfter(LocalDate.now())) {
                    System.out.println("La data deve essere futura.");
                    continue;
                }

                return data;

            } catch (DateTimeParseException e) {
                System.out.println("Formato non valido. Esempio: 15/01/2030");
            }
        }
    }

    /**
     * Acquisisce un orario valido nel formato HH:mm.
     *
     * <p>In caso di formato non valido, richiede nuovamente l'inserimento.</p>
     *
     * @param messaggio messaggio da mostrare all'utente
     * @return orario inserito
     */
    private LocalTime leggiOrario(String messaggio) {

        while (true) {
            System.out.print(messaggio);

            try {
                return LocalTime.parse(
                        scanner.nextLine().trim(),
                        FORMATO_ORA
                );

            } catch (DateTimeParseException e) {
                System.out.println("Formato non valido. Esempio: 18:30");
            }
        }
    }

    /**
     * Acquisisce un prezzo strettamente positivo.
     *
     * <p>Accetta sia la virgola sia il punto come separatore decimale
     * e verifica che il valore inserito sia numerico, finito e maggiore
     * di zero. In caso contrario richiede nuovamente l'inserimento.
     * </p>
     *
     * @return prezzo del biglietto
     */
    private double leggiPrezzo() {

        while (true) {
            System.out.print("Prezzo del biglietto (€): ");

            try {
                double prezzo = Double.parseDouble(
                        scanner.nextLine().trim().replace(',', '.')
                );

                if (Double.isFinite(prezzo) && prezzo > 0) {
                    return prezzo;
                }

                System.out.println("Il prezzo deve essere maggiore di zero.");

            } catch (NumberFormatException e) {
                System.out.println("Inserisci un prezzo valido.");
            }
        }
    }
}