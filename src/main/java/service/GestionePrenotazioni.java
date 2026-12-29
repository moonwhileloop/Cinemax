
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
 * Gestisce le operazioni relative alle prenotazioni e le funzionalità
 * disponibili nelle aree Cliente, Guest e Bigliettaio.
 * <p>
 * Permette di cercare le proiezioni, effettuare e gestire le prenotazioni,
 * consultare i dettagli delle prenotazioni e svolgere le operazioni
 * di ricerca e visualizzazione riservate al bigliettaio.
 * </p>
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
     * collegandolo ai repository e ai servizi necessari.
     *
     * <p>Crea inoltre un'istanza del servizio dedicato alla ricerca
     * delle proiezioni.
     * </p>
     *
     * @param repoPrenotazioni repository per il recupero e la gestione delle prenotazioni
     * @param repoProiezioni repository per il recupero e la gestione delle proiezioni
     * @param gestioneUtenti servizio per la gestione e la registrazione degli utenti
     * @param scanner scanner condiviso per l'acquisizione dei dati da tastiera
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
     * Avvia il menu riservato al cliente e gestisce le operazioni
     * selezionate durante la sessione.
     * <p>
     * Permette di cercare proiezioni, visualizzare le proprie prenotazioni,
     * modificarle e annullarle. Il menu rimane attivo fino alla richiesta
     * di logout.
     * </p>
     *
     * @param cliente cliente autenticato o appena registrato che accede
     *                all'area riservata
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
     * Avvia il menu dedicato agli utenti non autenticati.
     * <p>
     * Permette di consultare le proiezioni disponibili e di registrarsi
     * alla piattaforma. Se la registrazione viene completata correttamente,
     * avvia direttamente il menu dell'area Cliente.
     * <p>
     * Il menu termina quando l'utente sceglie di tornare al menu principale
     * oppure quando completa la registrazione e la successiva sessione Cliente.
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
     * Avvia il menu riservato al bigliettaio.
     * <p>
     * Permette di visualizzare le prenotazioni relative alle proiezioni
     * previste nella data corrente e di cercare una prenotazione
     * applicando diversi criteri di ricerca.
     * </p>
     *
     * Il menu rimane attivo fino alla richiesta di logout.
     */
    public void avviaMenuBigliettaio() {

        int scelta;

        do {
            System.out.println("\n===== AREA BIGLIETTAIO =====");
            System.out.println("1. Visualizza prenotazioni di oggi");
            System.out.println("2. Cerca una prenotazione");
            System.out.println("0. Logout");

            try {
                scelta = Integer.parseInt(scanner.nextLine());

                switch (scelta) {
                    case 1:
                        visualizzaPrenotazioniOggi();
                        break;

                    case 2: {
                        List<Prenotazione> risultati = cercaPrenotazioni();

                        Prenotazione prenotazioneSelezionata =
                                selezionaPrenotazione(risultati);

                        visualizzaPrenotazione(prenotazioneSelezionata);

                        break;
                    }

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
     * Recupera e visualizza le prenotazioni associate al cliente autenticato.
     * <p>
     * Per ogni prenotazione mostra il codice identificativo, il film,
     * la data e l'ora della proiezione, il numero di biglietti,
     * i posti assegnati, il costo totale e le informazioni temporali
     * relative alla creazione e all'eventuale ultima modifica.
     * </p>
     *
     * @param cliente cliente di cui recuperare e visualizzare le prenotazioni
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
     * Gestisce l'annullamento di una prenotazione da parte del cliente.
     * <p>
     * Verifica che la prenotazione esista, appartenga al cliente autenticato
     * e sia relativa a una proiezione non ancora iniziata.
     * Prima di procedere richiede una conferma e, in caso di risposta
     * affermativa, delega l'eliminazione al repository.
     * </p>
     *
     * @param cliente cliente autenticato che richiede l'annullamento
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
     * Gestisce il completamento di una prenotazione per una proiezione scelta.
     * <p>
     * Acquisisce il numero di biglietti richiesti e verifica la disponibilità
     * dei posti. Per i film con un requisito di età minima pari o superiore
     * a 18 anni, verifica anche la data di nascita di ciascuno spettatore.
     * </p>
     * <p>
     * Successivamente mostra la disposizione dei posti in sala, permette
     * al cliente di selezionare i posti desiderati e registra la prenotazione
     * tramite il repository.
     * </p>
     *
     * @param cliente cliente che effettua la prenotazione
     * @param proiezioneScelta proiezione per la quale effettuare la prenotazione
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
     * Permette di applicare singolarmente o combinare i filtri relativi
     * al titolo, al genere, all'intervallo di date e alla fascia di prezzo.
     * Recupera le proiezioni future corrispondenti ai criteri inseriti
     * ed esclude quelle prive di posti disponibili.
     * </p>
     *
     * <p>
     * Dopo aver mostrato i risultati, permette di selezionare una proiezione:
     * </p>
     * <ul>
     *     <li>Il cliente autenticato può procedere con la prenotazione.</li>
     *     <li>Il Guest può consultare i dettagli del film e della proiezione,
     *     senza poter effettuare prenotazioni.</li>
     * </ul>
     *
     * @param cliente cliente autenticato che effettua la ricerca; null
     *                se la ricerca viene effettuata da un Guest
     * @param guest true se la ricerca viene effettuata in modalità Guest,
     *              false se viene effettuata da un cliente autenticato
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
     * Richiede all'utente una conferma tramite l'inserimento di S oppure N.
     * Ripete la richiesta fino a quando non viene inserita una risposta valida.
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
     * Accetta esclusivamente date odierne o future.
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
     *
     * <p>Accetta valori numerici finiti e non negativi consentendo
     * sia il punto sia la virgola come separatore decimale.
     * Ripete la richiesta fino all'inserimento di un valore valido.
     * </p>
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
     * Gestisce la modifica di una prenotazione appartenente al cliente autenticato.
     * <p>
     * Verifica l'esistenza della prenotazione, la titolarità e la possibilità
     * di modificarla in base alla data della proiezione.
     * Propone le altre proiezioni future dello stesso film che dispongono
     * di posti sufficienti e consentono di mantenere invariati i posti assegnati.
     * </p>
     * <p>
     * Aggiorna la proiezione associata alla prenotazione e registra la data
     * e l'ora dell'ultima modifica. Se il salvataggio non va a buon fine
     * ripristina i dati precedenti.
     * </p>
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


    /**
     * Gestisce la ricerca delle prenotazioni riservata al bigliettaio.
     * <p>
     * Permette di applicare e combinare diversi criteri di ricerca:
     * titolo del film, nome e cognome del cliente, intervallo di date
     * e codice della prenotazione.
     * Se non viene specificato un intervallo di date limita la ricerca
     * alle prenotazioni relative alle proiezioni previste nella data corrente.
     * </p>
     *
     * @return elenco delle prenotazioni corrispondenti ai criteri selezionati
     */
    private List<Prenotazione> cercaPrenotazioni() {

        System.out.println("\n===== RICERCA PRENOTAZIONE =====");

        List<Prenotazione> risultati =
                new ArrayList<>(repoPrenotazioni.getPrenotazioni());

        // Ricerca per titolo del film
        if (chiediConferma("Vuoi cercare per titolo del film o parola chiave? (S/N): ")) {

            List<Prenotazione> corrispondenti =
                    cercaPrenotazioniPerFilm();

            risultati.retainAll(corrispondenti);
        }

        if (risultati.isEmpty()) {
            System.out.println("Nessuna prenotazione trovata.");
            return risultati;
        }

        // Ricerca per nome e cognome del cliente
        if (chiediConferma("Vuoi cercare per nome e cognome del cliente? (S/N): ")) {

            List<Prenotazione> corrispondenti =
                    cercaPrenotazioniPerCliente();

            risultati.retainAll(corrispondenti);
        }

        if (risultati.isEmpty()) {
            System.out.println("Nessuna prenotazione trovata.");
            return risultati;
        }

        // Ricerca per intervallo di date
        if (chiediConferma("Vuoi cercare per intervallo di date? (S/N): ")) {

            List<Prenotazione> corrispondenti =
                    cercaPrenotazioniPerData();

            risultati.retainAll(corrispondenti);

        } else {

            // Se non viene specificato un periodo, cerca le prenotazioni di oggi
            LocalDate oggi = LocalDate.now();

            risultati.removeIf(prenotazione ->
                    !prenotazione.getProiezione()
                            .getDataEoraInizio()
                            .toLocalDate()
                            .equals(oggi)
            );
        }

        // Ricerca per codice prenotazione
        if (chiediConferma("Vuoi cercare per codice prenotazione? (S/N): ")) {

            Prenotazione prenotazione =
                    cercaPrenotazionePerCodice();

            if (prenotazione == null) {
                return new ArrayList<>();
            }

            risultati.retainAll(List.of(prenotazione));
        }

        if (risultati.isEmpty()) {
            System.out.println("Nessuna prenotazione trovata.");
        }

        return risultati;
    }


    /**
     * Recupera e visualizza le prenotazioni relative alle proiezioni
     * previste nella data corrente.
     * <p>
     * Ordina i risultati in base all'orario della proiezione e mostra
     * per ciascuna prenotazione il codice, il cliente, il film,
     * la data e l'ora della proiezione e il numero di biglietti.
     * </p>
     *
     * @return elenco delle prenotazioni relative alle proiezioni di oggi,
     *         eventualmente vuoto se non ne esistono
     */
    private List<Prenotazione> visualizzaPrenotazioniOggi() {

        System.out.println("\n===== PRENOTAZIONI DI OGGI =====");

        LocalDate oggi = LocalDate.now();

        List<Prenotazione> prenotazioniOggi = new ArrayList<>();

        for (Prenotazione prenotazione : repoPrenotazioni.getPrenotazioni()) {

            LocalDate dataProiezione = prenotazione.getProiezione()
                    .getDataEoraInizio().toLocalDate();

            if (dataProiezione.equals(oggi)) {
                prenotazioniOggi.add(prenotazione);
            }
        }

        if (prenotazioniOggi.isEmpty()) {
            System.out.println("Non ci sono prenotazioni previste per oggi.");
            return prenotazioniOggi;
        }

        prenotazioniOggi.sort(
                Comparator.comparing(p ->
                        p.getProiezione().getDataEoraInizio())
        );

        for (int i = 0; i < prenotazioniOggi.size(); i++) {

            Prenotazione prenotazione = prenotazioniOggi.get(i);

            System.out.println("\n" + (i + 1) + ". Prenotazione");

            System.out.println("Codice: "
                    + prenotazione.getCodicePrenotazione());

            System.out.println("Cliente: "
                    + prenotazione.getCliente().getNome() + " "
                    + prenotazione.getCliente().getCognome());

            System.out.println("Film: "
                    + prenotazione.getProiezione().getFilm().getTitolo());

            System.out.println("Proiezione: "
                    + prenotazione.getProiezione().getDataEoraInizio()
                    .format(FORMATO_DATA_ORA));

            System.out.println("Biglietti: "
                    + prenotazione.getNumeroBigliettiPrenotati());
        }

        return prenotazioniOggi;
    }

    /**
     * Cerca una prenotazione tramite il relativo codice identificativo.
     *
     * @return prenotazione trovata oppure null se non esiste
     */
    private Prenotazione cercaPrenotazionePerCodice() {

        System.out.println("\n===== RICERCA PER CODICE =====");
        System.out.print("Inserisci il codice della prenotazione: ");

        String codice = scanner.nextLine().trim();

        Prenotazione prenotazione =
                repoPrenotazioni.cercaPrenotazione(codice);

        if (prenotazione == null) {
            System.out.println("Nessuna prenotazione trovata.");
        }

        return prenotazione;
    }

    /**
     * Cerca le prenotazioni associate a un cliente tramite nome e cognome.
     * <p>
     * Se vengono trovati più clienti con lo stesso nome e cognome
     * permette al bigliettaio di distinguerli selezionando l'indirizzo email.
     * </p>
     *
     * @return elenco delle prenotazioni del cliente selezionato,
     *         oppure una lista vuota se non vengono trovate corrispondenze
     *         o la selezione non è valida
     */
    private List<Prenotazione> cercaPrenotazioniPerCliente() {

        System.out.println("\n===== RICERCA PER CLIENTE =====");

        System.out.print("Inserisci il nome del cliente: ");
        String nome = scanner.nextLine().trim();

        System.out.print("Inserisci il cognome del cliente: ");
        String cognome = scanner.nextLine(). trim();

        List<Prenotazione> prenotazioniCorrispondenti = new ArrayList<>();
        List<String> emailClienti = new ArrayList<>();

        for (Prenotazione prenotazione : repoPrenotazioni.getPrenotazioni()) {

            Utente cliente = prenotazione.getCliente();

            if (cliente.getNome().equalsIgnoreCase(nome)
                    && cliente.getCognome().equalsIgnoreCase(cognome)) {

                prenotazioniCorrispondenti.add(prenotazione);

                String email = cliente.getEmail();

                if (!emailClienti.contains(email)) {
                    emailClienti.add(email);
                }
            }
        }

        if (prenotazioniCorrispondenti.isEmpty()) {
            System.out.println("Nessun cliente trovato.");
            return prenotazioniCorrispondenti;
        }

        String emailSelezionata;

        if (emailClienti.size() > 1) {

            System.out.println("\nSono stati trovati più clienti con questo nome:");

            for (int i = 0; i < emailClienti.size(); i++) {
                System.out.println((i + 1) + ". " + emailClienti.get(i));
            }

            System.out.print("Seleziona il cliente tramite il numero corrispondente: ");

            try {
                int scelta = Integer.parseInt(scanner.nextLine());

                if (scelta < 1 || scelta > emailClienti.size()) {
                    System.out.println("Selezione non valida.");
                    return new ArrayList<>();
                }

                emailSelezionata = emailClienti.get(scelta - 1);

            } catch (NumberFormatException e) {
                System.out.println("Numero non valido.");
                return new ArrayList<>();
            }

        } else {
            emailSelezionata = emailClienti.get(0);
        }

        List<Prenotazione> prenotazioniCliente = new ArrayList<>();

        for (Prenotazione prenotazione : prenotazioniCorrispondenti) {

            if (prenotazione.getCliente().getEmail()
                    .equalsIgnoreCase(emailSelezionata)) {

                prenotazioniCliente.add(prenotazione);
            }
        }

        return prenotazioniCliente;
    }

    /**
     * Cerca le prenotazioni in base al titolo anche parziale
     * del film associato alla proiezione.
     *
     * @return elenco delle prenotazioni corrispondenti,
     *         eventualmente vuoto se non vengono trovati risultati
     */
    private List<Prenotazione> cercaPrenotazioniPerFilm() {

        System.out.println("\n===== RICERCA PER FILM =====");
        System.out.print("Inserisci il titolo del film: ");

        String titolo = scanner.nextLine().trim();

        List<Prenotazione> prenotazioniCorrispondenti = new ArrayList<>();

        if (titolo.isEmpty()) {
            System.out.println("Il titolo non può essere vuoto.");
            return prenotazioniCorrispondenti;
        }

        for (Prenotazione prenotazione : repoPrenotazioni.getPrenotazioni()) {

            String titoloFilm = prenotazione.getProiezione()
                    .getFilm().getTitolo();

            if (titoloFilm.toLowerCase().contains(titolo.toLowerCase())) {
                prenotazioniCorrispondenti.add(prenotazione);
            }
        }

        if (prenotazioniCorrispondenti.isEmpty()) {
            System.out.println("Nessuna prenotazione trovata.");
        }

        return prenotazioniCorrispondenti;
    }

    /**
     * Cerca le prenotazioni in base alla data della proiezione.
     * <p>
     * Permette di specificare una data iniziale e una data finale facoltativa.
     * La data iniziale definisce il limite inferiore dell'intervallo
     * mentre la data finale, se presente, definisce il limite superiore.
     * </p>
     *
     * @return elenco delle prenotazioni comprese nell'intervallo specificato,
     *         eventualmente vuoto se non vengono trovati risultati
     */

    private List<Prenotazione> cercaPrenotazioniPerData() {

        System.out.println("\n===== RICERCA PER DATA =====");

        System.out.print("Inserisci la data iniziale (dd/MM/yyyy, invio per oggi): ");
        String inputInizio = scanner.nextLine().trim();

        LocalDate dataInizio;
        LocalDate dataFine = null;

        try {
            // Se la data iniziale è vuota, viene utilizzata la data odierna.
            dataInizio = inputInizio.isEmpty()
                    ? LocalDate.now()
                    : LocalDate.parse(inputInizio, FORMATO_DATA);

            System.out.print("Inserisci la data finale (invio per nessun limite): ");
            String inputFine = scanner.nextLine().trim();

            if (!inputFine.isEmpty()) {
                dataFine = LocalDate.parse(inputFine, FORMATO_DATA);
            }

        } catch (DateTimeParseException e) {
            System.out.println("Formato data non valido.");
            return new ArrayList<>();
        }

        if (dataFine != null && dataFine.isBefore(dataInizio)) {
            System.out.println("La data finale non può precedere quella iniziale.");
            return new ArrayList<>();
        }

        List<Prenotazione> prenotazioniCorrispondenti = new ArrayList<>();

        for (Prenotazione prenotazione : repoPrenotazioni.getPrenotazioni()) {

            LocalDate dataProiezione = prenotazione.getProiezione()
                    .getDataEoraInizio().toLocalDate();

            boolean dopoDataInizio =
                    !dataProiezione.isBefore(dataInizio);

            boolean entroDataFine = dataFine == null
                    || !dataProiezione.isAfter(dataFine);

            if (dopoDataInizio && entroDataFine) {
                prenotazioniCorrispondenti.add(prenotazione);
            }
        }

        if (prenotazioniCorrispondenti.isEmpty()) {
            System.out.println("Nessuna prenotazione trovata.");
        }

        return prenotazioniCorrispondenti;
    }


    /**
     * Mostra le prenotazioni individuate dalla ricerca e permette
     * al bigliettaio di selezionarne una.
     *
     * @param prenotazioni elenco delle prenotazioni trovate
     * @return prenotazione selezionata oppure null se non viene effettuata
     *         una selezione valida o si sceglie di tornare indietro
     */
    private Prenotazione selezionaPrenotazione(List<Prenotazione> prenotazioni) {

        if (prenotazioni.isEmpty()) {
            System.out.println("Nessuna prenotazione da visualizzare.");
            return null;
        }

        System.out.println("\n===== RISULTATI DELLA RICERCA =====");

        for (int i = 0; i < prenotazioni.size(); i++) {

            Prenotazione prenotazione = prenotazioni.get(i);

            System.out.println("\n" + (i + 1) + ". Prenotazione");
            System.out.println("Codice: "
                    + prenotazione.getCodicePrenotazione());

            System.out.println("Cliente: "
                    + prenotazione.getCliente().getNome() + " "
                    + prenotazione.getCliente().getCognome());

            System.out.println("Film: "
                    + prenotazione.getProiezione().getFilm().getTitolo());

            System.out.println("Proiezione: "
                    + prenotazione.getProiezione().getDataEoraInizio()
                    .format(FORMATO_DATA_ORA));
        }

        System.out.println("\n0. Torna indietro");
        System.out.print("Seleziona una prenotazione: ");

        try {
            int scelta = Integer.parseInt(scanner.nextLine());

            if (scelta == 0) {
                return null;
            }

            if (scelta < 1 || scelta > prenotazioni.size()) {
                System.out.println("Selezione non valida.");
                return null;
            }

            return prenotazioni.get(scelta - 1);

        } catch (NumberFormatException e) {
            System.out.println("Numero non valido.");
            return null;
        }
    }

    /**
     * Visualizza i dettagli di una prenotazione.
     * <p>
     * Mostra il codice identificativo, i dati del cliente, il film,
     * la data e l'ora della proiezione, i posti prenotati,
     * il numero di biglietti, il costo unitario e il costo totale.
     * </p>
     *
     * @param prenotazione prenotazione di cui visualizzare i dettagli;
     *                     se null, il metodo non esegue alcuna operazione
     */
    private void visualizzaPrenotazione(Prenotazione prenotazione) {

        if (prenotazione == null) {
            return;
        }

        System.out.println("\n===== DETTAGLIO PRENOTAZIONE =====");

        System.out.println("Codice prenotazione: "
                + prenotazione.getCodicePrenotazione());

        System.out.println("Cliente: "
                + prenotazione.getCliente().getNome() + " "
                + prenotazione.getCliente().getCognome());

        System.out.println("Email: "
                + prenotazione.getCliente().getEmail());

        System.out.println("Film: "
                + prenotazione.getProiezione().getFilm().getTitolo());

        System.out.println("Data e ora proiezione: "
                + prenotazione.getProiezione().getDataEoraInizio()
                .format(FORMATO_DATA_ORA));

        System.out.println("Posti prenotati: "
                + prenotazione.getPostiPrenotati());

        System.out.println("Numero biglietti: "
                + prenotazione.getNumeroBigliettiPrenotati());

        System.out.printf("Costo unitario: %.2f €%n",
                prenotazione.getProiezione().getCostoBiglietto());

        System.out.printf("Costo totale: %.2f €%n",
                prenotazione.getCostoTotale());
    }
}
