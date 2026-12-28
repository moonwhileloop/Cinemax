
package service;

import model.Utente;
import model.Proiezioni;
import model.Posto;
import model.Sala;
import model.Prenotazione;

import repository.RepoPrenotazioni;
import repository.RepoProiezioni;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

/**
 * Gestisce le operazioni disponibili nell'area clienti di CINEMAX.
 * Permette ai clienti autenticati di cercare le proiezioni,
 * effettuare prenotazioni, visualizzare le proprie prenotazioni,
 * modificarle e annullarle.
 */
public class GestionePrenotazioni {

    private final RepoPrenotazioni repoPrenotazioni;
    private final RepoProiezioni repoProiezioni;
    private final RicercaProiezioni ricercaProiezioni;
    private final GestioneUtenti gestioneUtenti;
    private final Scanner scanner;

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    private static final DateTimeFormatter FORMATO_DATA_ORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /**
     * Inizializza il servizio per la gestione delle prenotazioni,
     * collegandolo ai repository e ai servizi necessari e creando
     * il servizio dedicato alla ricerca delle proiezioni.
     *
     * @param repoPrenotazioni repository per la gestione delle prenotazioni
     * @param repoProiezioni repository per il recupero delle proiezioni
     * @param gestioneUtenti servizio per la gestione e la registrazione degli utenti
     * @param scanner scanner per l'acquisizione dei dati da tastiera
     */
    public GestionePrenotazioni(
            RepoPrenotazioni repoPrenotazioni,
            RepoProiezioni repoProiezioni,
            GestioneUtenti gestioneUtenti,
            Scanner scanner) {

        this.repoPrenotazioni = repoPrenotazioni;
        this.repoProiezioni = repoProiezioni;
        this.ricercaProiezioni = new RicercaProiezioni(repoProiezioni);
        this.gestioneUtenti = gestioneUtenti;
        this.scanner = scanner;
    }

    /**
     * Avvia il menu dell'area clienti e gestisce le operazioni
     * selezionate dall'utente.
     * Il menu rimane attivo fino alla richiesta di logout.
     * Può essere avviato dopo l'autenticazione oppure direttamente
     * dopo la registrazione di un nuovo cliente.
     *
     * @param cliente cliente autenticato o appena registrato
     *                che accede all'area riservata
     */
    public void avviaMenuCliente(Utente cliente) {

        int scelta;

        do {
            System.out.println("\n===== AREA CLIENTE =====");
            System.out.println("1. Cerca proiezioni");
            System.out.println("2. Visualizza le mie prenotazioni");
            System.out.println("3. Modifica una prenotazione");
            System.out.println("4. Annulla una prenotazione");
            System.out.println("0. Logout");
            System.out.print("Scelta: ");

            try {
                scelta = Integer.parseInt(scanner.nextLine());

                switch (scelta) {

                    case 1:
                        ricercaProiezioni(cliente, false);
                        break;

                    case 2:
                        visualizzaMiePrenotazioni(cliente);
                        break;

                    case 3:
                        modificaPrenotazione(cliente);
                        break;

                    case 4:
                        annullaPrenotazione(cliente);
                        break;

                    case 0:
                        System.out.println("Logout effettuato.");
                        break;

                    default:
                        System.out.println("Scelta non valida.");
                }

            } catch (NumberFormatException e) {
                scelta = -1;
                System.out.println("Numero non valido.");
            }

        } while (scelta != 0);
    }

    /**
     * Avvia il menu dell'area Guest e gestisce le operazioni
     * selezionate dall'utente.
     * Permette di cercare le proiezioni senza effettuare prenotazioni
     * e di registrarsi come nuovo cliente.
     * In caso di registrazione completata, avvia direttamente
     * il menu dell'area Cliente.
     * Al termine della sessione Cliente, il controllo ritorna
     * al menu principale.
     *
     * Il menu rimane attivo fino alla richiesta di ritorno
     * al menu principale o al completamento della registrazione
     * e della successiva sessione Cliente.
     */
    public void avviaMenuGuest() {

        int scelta;

        do {
            System.out.println("1. Cerca proiezioni");
            System.out.println("2. Registrati");
            System.out.println("0. Torna al menu principale");

            try {
                scelta = Integer.parseInt(scanner.nextLine());

                switch (scelta) {

                    case 1:
                        ricercaProiezioni(null, true);
                        break;

                    case 2:
                        Utente clienteRegistrato = gestioneUtenti.avviaRegistrazioneCliente();

                        if (clienteRegistrato != null) {
                            avviaMenuCliente(clienteRegistrato);
                            scelta = 0;
                        }
                        break;

                    case 0:
                        System.out.println("Ritorno al menu principale.");
                        break;

                    default:
                        System.out.println("Scelta non valida.");
                }

            } catch (NumberFormatException e) {
                scelta = -1;
                System.out.println("Numero non valido.");
            }

        } while (scelta != 0);
    }

    /**
     * Recupera e visualizza tutte le prenotazioni associate
     * all'indirizzo email del cliente autenticato.
     * Per ogni prenotazione mostra i dati della proiezione,
     * i posti assegnati, il costo totale e le informazioni
     * relative alla creazione e all'eventuale ultima modifica.
     *
     * @param cliente cliente di cui visualizzare le prenotazioni
     */
    private void visualizzaMiePrenotazioni(Utente cliente) {

        System.out.println("\n===== LE MIE PRENOTAZIONI =====");

        List<Prenotazione> prenotazioni =
                repoPrenotazioni.cercaPrenotazioniPerEmail(cliente.getEmail());

        if (prenotazioni.isEmpty()) {
            System.out.println("Non hai ancora effettuato prenotazioni.");
            return;
        }

        for (Prenotazione prenotazione : prenotazioni) {

            Proiezioni proiezione = prenotazione.getProiezione();

            System.out.println("\n----------------------------------");

            System.out.println("Codice prenotazione: "
                    + prenotazione.getCodicePrenotazione());

            System.out.println("Film: "
                    + proiezione.getFilm().getTitolo());

            System.out.println("Data: "
                    + proiezione.getDataEoraInizio()
                    .format(FORMATO_DATA_ORA));

            System.out.println("Numero biglietti: "
                    + prenotazione.getNumeroBigliettiPrenotati());

            System.out.println("Posti assegnati: "
                    + prenotazione.getPostiPrenotati());

            System.out.println("Costo totale: "
                    + prenotazione.getCostoTotale() + " €");

            if (prenotazione.getDataOraPrenotazione() != null) {
                System.out.println("Prenotazione effettuata il: "
                        + prenotazione.getDataOraPrenotazione()
                        .format(FORMATO_DATA_ORA));
            }

            if (prenotazione.getDataOraUltimaModifica() != null) {
                System.out.println("Ultima modifica: "
                        + prenotazione.getDataOraUltimaModifica()
                        .format(FORMATO_DATA_ORA));
            }
        }

        System.out.println("----------------------------------");
    }

    /**
     * Gestisce l'annullamento di una prenotazione.
     * Verifica che la prenotazione esista, appartenga al cliente
     * autenticato e sia relativa a una proiezione non ancora iniziata.
     * Prima di procedere richiede la conferma dell'operazione
     * e, in caso di esito positivo, elimina la prenotazione
     * tramite il repository.
     *
     * @param cliente cliente che richiede l'annullamento
     */
    private void annullaPrenotazione(Utente cliente) {

        System.out.println("\n===== ANNULLAMENTO PRENOTAZIONE =====");

        System.out.print("Inserisci il codice della prenotazione: ");
        String codice = scanner.nextLine().trim();

        if (codice.isBlank()) {
            System.out.println("Il codice non può essere vuoto.");
            return;
        }

        Prenotazione prenotazione =
                repoPrenotazioni.cercaPrenotazione(codice);

        if (prenotazione == null) {
            System.out.println("Prenotazione non trovata.");
            return;
        }

        if (!prenotazione.getCliente().getEmail()
                .equalsIgnoreCase(cliente.getEmail())) {

            System.out.println(
                    "Non puoi annullare una prenotazione appartenente a un altro cliente."
            );
            return;
        }

        if (!prenotazione.getProiezione().getDataEoraInizio()
                .isAfter(LocalDateTime.now())) {

            System.out.println(
                    "Non è possibile annullare una prenotazione "
                            + "per una proiezione già iniziata o passata."
            );
            return;
        }

        System.out.println("\n===== RIEPILOGO PRENOTAZIONE =====");

        System.out.println("Codice: "
                + prenotazione.getCodicePrenotazione());

        System.out.println("Film: "
                + prenotazione.getProiezione().getFilm().getTitolo());

        System.out.println("Numero biglietti: "
                + prenotazione.getNumeroBigliettiPrenotati());

        System.out.println("Costo totale: "
                + prenotazione.getCostoTotale() + " €");

        System.out.print("\nConfermi l'annullamento? (S/N): ");
        String conferma = scanner.nextLine().trim();

        if (!conferma.equalsIgnoreCase("S")) {
            System.out.println("Annullamento non effettuato.");
            return;
        }

        boolean esito =
                repoPrenotazioni.eliminaPrenotazione(codice);

        if (esito) {
            System.out.println("Prenotazione annullata correttamente.");
        } else {
            System.out.println(
                    "Errore durante l'annullamento della prenotazione."
            );
        }
    }

    /**
     * Gestisce il completamento di una prenotazione per la proiezione
     * selezionata dal cliente.
     * Acquisisce il numero di biglietti, verifica la disponibilità
     * dei posti e, per i film con un requisito di età minima pari
     * o superiore a 18 anni, verifica l'età di ciascuno spettatore.
     * Successivamente visualizza la disposizione dei posti in sala,
     * permette di selezionare i posti desiderati e registra
     * la prenotazione tramite il repository.
     *
     * @param cliente cliente che effettua la prenotazione
     * @param proiezioneScelta proiezione per la quale effettuare
     *                         la prenotazione
     */
    private void completaPrenotazione(
            Utente cliente,
            Proiezioni proiezioneScelta) {

        int etaMinima = proiezioneScelta.getFilm().getEtaMinima();

        int numeroBiglietti;

        while (true) {

            System.out.print("\nQuanti biglietti desideri prenotare? ");

            try {
                numeroBiglietti =
                        Integer.parseInt(scanner.nextLine().trim());

                if (numeroBiglietti <= 0) {
                    System.out.println(
                            "Il numero di biglietti deve essere maggiore di zero."
                    );
                    continue;
                }

                break;

            } catch (NumberFormatException e) {
                System.out.println("Inserisci un numero valido.");
            }
        }

        int bigliettiPrenotati =
                repoPrenotazioni.getBigliettiPrenotati(proiezioneScelta);

        int postiDisponibili =
                proiezioneScelta.getPostiDisponibili(bigliettiPrenotati);

        if (numeroBiglietti > postiDisponibili) {
            System.out.println("Posti disponibili insufficienti.");
            return;
        }

        if (etaMinima >= 18) {

            System.out.println("\n===== VERIFICA ETÀ SPETTATORI =====");

            for (int i = 0; i < numeroBiglietti; i++) {

                while (true) {

                    System.out.print(
                            "Inserisci la data di nascita dello spettatore "
                                    + "del biglietto " + (i + 1)
                                    + " (dd/MM/yyyy): "
                    );

                    String dataInserita = scanner.nextLine().trim();

                    try {
                        LocalDate dataNascita =
                                LocalDate.parse(dataInserita, FORMATO_DATA);

                        if (dataNascita.isAfter(LocalDate.now())) {
                            System.out.println(
                                    "La data di nascita non può essere futura."
                            );
                            continue;
                        }

                        int etaSpettatore = Period.between(
                                dataNascita,
                                LocalDate.now()
                        ).getYears();

                        if (etaSpettatore < etaMinima) {
                            System.out.println(
                                    "Prenotazione non consentita: "
                                            + "lo spettatore non soddisfa "
                                            + "il requisito di età minima."
                            );
                            return;
                        }

                        System.out.println(
                                "Età verificata: " + etaSpettatore + " anni."
                        );

                        break;

                    } catch (DateTimeParseException e) {
                        System.out.println(
                                "Data non valida. Inserisci dd/MM/yyyy."
                        );
                    }
                }
            }

            System.out.println("Verifica dell'età completata.");
        }

        List<Posto> postiDisponibiliPerProiezione =
                repoPrenotazioni.getPostiDisponibili(proiezioneScelta);

        System.out.println(
                "\n==================== SALA CINEMAX ===================="
        );
        System.out.println("                          SCHERMO");
        System.out.println();

        Sala sala = new Sala();

        for (int i = 0; i < 10; i++) {

            for (int j = 0; j < 20; j++) {

                Posto posto = sala.getPosto(i, j);

                if (postiDisponibiliPerProiezione.contains(posto)) {
                    System.out.printf("%-5s", "[" + posto + "]");
                } else {
                    System.out.printf("%-5s", "[XX]");
                }
            }

            System.out.println();
        }

        System.out.println("\nXX = posto occupato");
        System.out.println("==================================");

        List<Posto> postiScelti = new ArrayList<>();

        for (int i = 0; i < numeroBiglietti; i++) {

            boolean postoValido = false;

            while (!postoValido) {

                System.out.print("Seleziona il posto " + (i + 1) + ": ");

                String codicePosto = scanner.nextLine().trim();

                if (!codicePosto.matches("(?i)[A-J](?:[1-9]|1[0-9]|20)")) {
                    System.out.println(
                            "Codice posto non valido. Inserisci un posto da A1 a J20."
                    );
                    continue;
                }

                List<Posto> disponibilitaAggiornata =
                        repoPrenotazioni.getPostiDisponibili(proiezioneScelta);

                Posto postoScelto = null;

                for (Posto posto : disponibilitaAggiornata) {

                    if (posto.toString().equalsIgnoreCase(codicePosto)) {
                        postoScelto = posto;
                        break;
                    }
                }

                if (postoScelto == null || postiScelti.contains(postoScelto)) {

                    System.out.println(
                            "Posto non disponibile o già selezionato. Riprova."
                    );

                } else {
                    postiScelti.add(postoScelto);
                    postoValido = true;
                }
            }
        }

        String codicePrenotazione =
                UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Prenotazione prenotazione = new Prenotazione(
                codicePrenotazione,
                cliente,
                proiezioneScelta,
                postiScelti
        );

        boolean esito =
                repoPrenotazioni.aggiungiPrenotazione(prenotazione);

        if (esito) {

            System.out.println("\n===== PRENOTAZIONE COMPLETATA =====");
            System.out.println("Codice prenotazione: " + codicePrenotazione);
            System.out.println("Film: "
                    + proiezioneScelta.getFilm().getTitolo());
            System.out.println("Numero biglietti: " + numeroBiglietti);
            System.out.println("Costo totale: "
                    + prenotazione.getCostoTotale() + " €");

        } else {
            System.out.println("Impossibile completare la prenotazione.");
        }
    }

    /**
     * Gestisce la ricerca delle proiezioni da parte di un cliente o di un Guest.
     * <p>
     * Permette di utilizzare singolarmente o combinare i filtri relativi a
     * titolo, genere, intervallo di date e fascia di prezzo.
     * Recupera le proiezioni future corrispondenti ai criteri inseriti,
     * escludendo quelle prive di posti disponibili, e mostra i risultati.
     * <p>
     * Permette di selezionare una proiezione:
     * <ul>
     *     <li>Il cliente autenticato può procedere con la prenotazione.</li>
     *     <li>Il Guest può consultare i dettagli del film e della proiezione,
     *     senza poter effettuare prenotazioni.</li>
     * </ul>
     *
     * @param cliente cliente autenticato che effettua la ricerca; null se
     *                la ricerca viene effettuata da un Guest
     * @param guest indica se la ricerca viene effettuata in modalità Guest
     */
    public void ricercaProiezioni(Utente cliente, boolean guest) {

        System.out.println("\n===== RICERCA PROIEZIONI =====");

        String titolo = null;
        String genere = null;
        LocalDate dataInizio = null;
        LocalDate dataFine = null;
        Double prezzoMinimo = null;
        Double prezzoMassimo = null;

        if (chiediConferma("Vuoi cercare per titolo? (S/N): ")) {
            System.out.print("Inserisci il titolo o una parola chiave: ");
            titolo = scanner.nextLine().trim();
        }

        if (chiediConferma("Vuoi cercare per genere? (S/N): ")) {
            System.out.print("Inserisci il genere: ");
            genere = scanner.nextLine().trim();
        }

        // Filtro per intervallo di date.
        if (chiediConferma("Vuoi cercare per intervallo di date? (S/N): ")) {

            while (true) {

                dataInizio = leggiDataRicerca(
                        "Inserisci la data iniziale (dd/MM/yyyy, INVIO per omettere): "
                );

                dataFine = leggiDataRicerca(
                        "Inserisci la data finale (dd/MM/yyyy, INVIO per omettere): "
                );

                // Verifica l'intervallo solo se entrambe le date sono presenti.
                if (dataInizio != null && dataFine != null
                        && dataInizio.isAfter(dataFine)) {

                    System.out.println(
                            "La data iniziale non può essere successiva alla data finale."
                    );

                } else {
                    break;
                }
            }
        }

        // Filtro per fascia di prezzo.
        if (chiediConferma("Vuoi cercare per fascia di prezzo? (S/N): ")) {

            while (true) {

                prezzoMinimo = leggiPrezzo(
                        "Inserisci il prezzo minimo: "
                );

                prezzoMassimo = leggiPrezzo(
                        "Inserisci il prezzo massimo: "
                );

                if (prezzoMinimo > prezzoMassimo) {

                    System.out.println(
                            "Il prezzo minimo non può essere superiore al prezzo massimo."
                    );

                } else {
                    break;
                }
            }
        }

        List<Proiezioni> risultati;

        try {
            risultati = ricercaProiezioni.cercaProiezioni(
                    titolo,
                    genere,
                    dataInizio,
                    dataFine,
                    prezzoMinimo,
                    prezzoMassimo
            );

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return;
        }

        List<Proiezioni> proiezioniDisponibili = new ArrayList<>();

        for (Proiezioni proiezione : risultati) {

            if (!repoPrenotazioni.getPostiDisponibili(proiezione).isEmpty()) {
                proiezioniDisponibili.add(proiezione);
            }
        }

        if (proiezioniDisponibili.isEmpty()) {
            System.out.println(
                    "\nNessuna proiezione disponibile corrisponde ai criteri inseriti."
            );
            return;
        }

        System.out.println("\n===== PROIEZIONI DISPONIBILI =====");

        for (int i = 0; i < proiezioniDisponibili.size(); i++) {

            Proiezioni proiezione = proiezioniDisponibili.get(i);

            int postiDisponibili =
                    repoPrenotazioni.getPostiDisponibili(proiezione).size();

            System.out.printf(
                    "%n%d. %s%n",
                    i + 1,
                    proiezione.getFilm().getTitolo()
            );

            System.out.println(
                    "   Genere: " + proiezione.getFilm().getGenere()
            );

            System.out.println(
                    "   Data e ora: "
                            + proiezione.getDataEoraInizio().format(FORMATO_DATA_ORA)
            );

            System.out.printf(
                    "   Prezzo: %.2f €%n",
                    proiezione.getCostoBiglietto()
            );

            System.out.println(
                    "   Posti disponibili: " + postiDisponibili
            );
        }

        int scelta;

        while (true) {

            System.out.print(
                    "\nSeleziona una proiezione (0 per tornare indietro): "
            );

            try {
                scelta = Integer.parseInt(scanner.nextLine().trim());

                if (scelta == 0) {
                    return;
                }

                if (scelta >= 1 && scelta <= proiezioniDisponibili.size()) {
                    break;
                }

                System.out.println("Selezione non valida.");

            } catch (NumberFormatException e) {
                System.out.println("Inserisci un numero valido.");
            }
        }

        Proiezioni proiezioneScelta =
                proiezioniDisponibili.get(scelta - 1);

        if (guest) {
            // Il Guest può soltanto consultare i dettagli.
            System.out.println("\n===== DETTAGLI PROIEZIONE =====");

            System.out.println("Titolo: "
                    + proiezioneScelta.getFilm().getTitolo());

            System.out.println("Genere: "
                    + proiezioneScelta.getFilm().getGenere());

            System.out.println("Regista: "
                    + proiezioneScelta.getFilm().getRegista());

            System.out.println("Anno: "
                    + proiezioneScelta.getFilm().getAnno());

            System.out.println("Durata: "
                    + proiezioneScelta.getFilm().getDurata() + " minuti");

            System.out.println("Età minima: "
                    + proiezioneScelta.getFilm().getEtaMinima() + " anni");

            System.out.println("Data e ora: "
                    + proiezioneScelta.getDataEoraInizio()
                    .format(FORMATO_DATA_ORA));

            System.out.printf("Costo biglietto: %.2f €%n",
                    proiezioneScelta.getCostoBiglietto());

            System.out.println("Posti liberi: "
                    + repoPrenotazioni.getPostiDisponibili(proiezioneScelta).size());

        } else {
            completaPrenotazione(cliente, proiezioneScelta);
        }
    }

    /**
     * Richiede una conferma tramite inserimento di S oppure N.
     * Ripete la richiesta finché non viene inserita una risposta valida.
     *
     * @param messaggio messaggio da visualizzare prima dell'inserimento
     * @return true se viene inserito S, false se viene inserito N
     */
    private boolean chiediConferma(String messaggio) {

        while (true) {

            System.out.print(messaggio);
            String risposta = scanner.nextLine().trim();

            if (risposta.equalsIgnoreCase("S")) {
                return true;
            }

            if (risposta.equalsIgnoreCase("N")) {
                return false;
            }

            System.out.println("Inserisci S oppure N.");
        }
    }

    /**
     * Acquisisce una data facoltativa e ne verifica il formato e la validità.
     * Accetta date odierne o future e restituisce null se l'utente
     * lascia il campo vuoto.
     *
     * @param messaggio messaggio da visualizzare prima dell'inserimento
     * @return data acquisita oppure null se il campo viene lasciato vuoto
     */
    private LocalDate leggiDataRicerca(String messaggio) {

        while (true) {

            System.out.print(messaggio);
            String dataInserita = scanner.nextLine().trim();

            // Se il campo è vuoto, non applica questo limite temporale.
            if (dataInserita.isBlank()) {
                return null;
            }

            try {
                LocalDate data = LocalDate.parse(dataInserita, FORMATO_DATA);

                if (data.isBefore(LocalDate.now())) {
                    System.out.println(
                            "Non è possibile effettuare ricerche per date antecedenti a oggi."
                    );
                    continue;
                }

                return data;

            } catch (DateTimeParseException e) {
                System.out.println(
                        "Data non valida. Inserisci dd/MM/yyyy."
                );
            }
        }
    }

    /**
     * Acquisisce un prezzo e ne verifica la validità.
     * Accetta valori numerici finiti e non negativi, consentendo
     * sia il punto sia la virgola come separatore decimale.
     * Ripete la richiesta in caso di valore non valido.
     *
     * @param messaggio messaggio da visualizzare prima dell'inserimento
     * @return prezzo acquisito come valore double
     */
    private double leggiPrezzo(String messaggio) {

        while (true) {

            System.out.print(messaggio);
            String prezzoInserito = scanner.nextLine().trim();

            try {
                double prezzo = Double.parseDouble(
                        prezzoInserito.replace(',', '.')
                );

                if (!Double.isFinite(prezzo) || prezzo < 0) {
                    System.out.println(
                            "Inserisci un prezzo valido e non negativo."
                    );
                    continue;
                }

                return prezzo;

            } catch (NumberFormatException e) {
                System.out.println(
                        "Inserisci un prezzo numerico valido."
                );
            }
        }
    }

    /**
     * Gestisce la modifica di una prenotazione del cliente autenticato.
     * Verifica l'esistenza della prenotazione, la titolarità e la
     * possibilità di effettuare la modifica in base alla data della
     * proiezione.
     * Propone le altre proiezioni future dello stesso film che
     * consentono di mantenere invariati i posti assegnati e il numero
     * di biglietti.
     * Aggiorna la prenotazione e registra la data e l'ora dell'ultima
     * modifica. In caso di errore nel salvataggio ripristina
     * i dati precedenti.
     *
     * @param cliente cliente autenticato che richiede la modifica
     */
    private void modificaPrenotazione(Utente cliente) {

        System.out.println("\n===== MODIFICA PRENOTAZIONE =====");

        System.out.print("Inserisci il codice della prenotazione: ");
        String codice = scanner.nextLine().trim();

        Prenotazione prenotazione =
                repoPrenotazioni.cercaPrenotazione(codice);

        if (prenotazione == null
                || !prenotazione.getCliente().getEmail()
                .equalsIgnoreCase(cliente.getEmail())) {

            System.out.println("Prenotazione non trovata.");
            return;
        }

        Proiezioni vecchiaProiezione = prenotazione.getProiezione();

        if (!vecchiaProiezione.getDataEoraInizio()
                .toLocalDate().isAfter(LocalDate.now())) {

            System.out.println(
                    "Non è possibile modificare una prenotazione "
                            + "relativa a una proiezione di oggi o passata."
            );
            return;
        }

        int numeroBiglietti =
                prenotazione.getNumeroBigliettiPrenotati();

        String titoloFilm =
                vecchiaProiezione.getFilm().getTitolo();

        List<Posto> postiPrenotati =
                prenotazione.getPostiPrenotati();

        List<Proiezioni> proiezioniDisponibili = new ArrayList<>();

        for (Proiezioni proiezione : repoProiezioni.getProiezioni()) {

            boolean stessoFilm =
                    proiezione.getFilm().getTitolo()
                            .equalsIgnoreCase(titoloFilm);

            boolean proiezioneDiversa =
                    proiezione != vecchiaProiezione;

            boolean futura =
                    proiezione.getDataEoraInizio()
                            .toLocalDate().isAfter(LocalDate.now());

            if (!stessoFilm || !proiezioneDiversa || !futura) {
                continue;
            }

            List<Posto> postiLiberi =
                    repoPrenotazioni.getPostiDisponibili(proiezione);

            if (postiLiberi.size() < numeroBiglietti) {
                continue;
            }

            boolean postiCompatibili = true;

            for (Posto postoPrenotato : postiPrenotati) {

                boolean disponibile = false;

                for (Posto postoLibero : postiLiberi) {

                    if (postoPrenotato.toString()
                            .equalsIgnoreCase(postoLibero.toString())) {

                        disponibile = true;
                        break;
                    }
                }

                if (!disponibile) {
                    postiCompatibili = false;
                    break;
                }
            }

            if (postiCompatibili) {
                proiezioniDisponibili.add(proiezione);
            }
        }

        if (proiezioniDisponibili.isEmpty()) {

            System.out.println(
                    "Non ci sono altre proiezioni disponibili "
                            + "che consentano di mantenere gli stessi posti."
            );
            return;
        }

        proiezioniDisponibili.sort(
                Comparator.comparing(Proiezioni::getDataEoraInizio)
        );

        System.out.println(
                "\nProiezioni disponibili per " + titoloFilm + ":"
        );

        for (int i = 0; i < proiezioniDisponibili.size(); i++) {

            Proiezioni proiezione = proiezioniDisponibili.get(i);

            System.out.println(
                    (i + 1) + ". "
                            + proiezione.getDataEoraInizio()
                            .format(FORMATO_DATA_ORA)
                            + " - "
                            + proiezione.getCostoBiglietto()
                            + " €"
            );
        }

        int scelta;

        while (true) {

            System.out.print("\nSeleziona la nuova proiezione: ");

            try {
                scelta = Integer.parseInt(scanner.nextLine().trim());

                if (scelta >= 1 && scelta <= proiezioniDisponibili.size()) {
                    break;
                }

                System.out.println("Selezione non valida.");

            } catch (NumberFormatException e) {
                System.out.println("Inserisci un numero valido.");
            }
        }

        Proiezioni nuovaProiezione =
                proiezioniDisponibili.get(scelta - 1);

        LocalDateTime vecchiaDataOraUltimaModifica =
                prenotazione.getDataOraUltimaModifica();

        prenotazione.setProiezione(nuovaProiezione);
        prenotazione.setDataOraUltimaModifica(LocalDateTime.now());

        boolean esito =
                repoPrenotazioni.aggiornaPrenotazione(prenotazione);

        if (esito) {

            System.out.println("\n===== PRENOTAZIONE MODIFICATA =====");

            System.out.println("Codice prenotazione: "
                    + prenotazione.getCodicePrenotazione());

            System.out.println("Film: " + titoloFilm);

            System.out.println("Nuova proiezione: "
                    + nuovaProiezione.getDataEoraInizio()
                    .format(FORMATO_DATA_ORA));

            System.out.println("Numero biglietti: " + numeroBiglietti);

            System.out.println("Posti assegnati: " + postiPrenotati);

        } else {

            prenotazione.setProiezione(vecchiaProiezione);

            prenotazione.setDataOraUltimaModifica(
                    vecchiaDataOraUltimaModifica
            );

            System.out.println(
                    "Errore durante la modifica della prenotazione."
            );
        }
    }
}
