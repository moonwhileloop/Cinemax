package service;

import model.Utente;
import model.Proiezioni;
import model.Posto;
import model.Sala;

import repository.RepoPrenotazioni;
import repository.RepoProiezioni;

import java.time.format.ResolverStyle;
import java.time.LocalDate;
import java.util.Locale;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

import model.Prenotazione;

import java.util.ArrayList;
import java.util.UUID;

public class GestionePrenotazioni {

    private final RepoPrenotazioni repoPrenotazioni;
    private final RepoProiezioni repoProiezioni;
    private final Scanner scanner;

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    /**
     * Inizializza il servizio per la gestione delle prenotazioni,
     * associando i repository necessari e lo scanner per l'input.
     *
     * @param repoPrenotazioni repository per la gestione delle prenotazioni
     * @param repoProiezioni   repository per il recupero delle proiezioni
     * @param scanner          scanner utilizzato per acquisire i dati inseriti
     *                         dal cliente
     */
    public GestionePrenotazioni(
            RepoPrenotazioni repoPrenotazioni,
            RepoProiezioni repoProiezioni,
            Scanner scanner) {

        this.repoPrenotazioni = repoPrenotazioni;
        this.repoProiezioni = repoProiezioni;
        this.scanner = scanner;
    }

    /**
     * Avvia il menu dell'area clienti e gestisce le operazioni
     * disponibili per il cliente autenticato.
     * <p>
     * Permette di avviare una prenotazione cercando le proiezioni
     * per data oppure per titolo del film. Consente inoltre di
     * visualizzare e annullare le proprie prenotazioni.
     *
     * @param cliente cliente autenticato che accede all'area riservata
     */
    public void avviaMenuCliente(Utente cliente) {

        int scelta;

        do {
            System.out.println("\n===== AREA CLIENTE =====");
            System.out.println("1. Prenota per data");
            System.out.println("2. Prenota per titolo");
            System.out.println("3. Visualizza le mie prenotazioni");
            System.out.println("4. Annulla una prenotazione");
            System.out.println("0. Logout");
            System.out.print("Scelta: ");

            try {
                scelta = Integer.parseInt(scanner.nextLine());

                switch (scelta) {

                    case 1:
                        visualizzaProiezioniPerData(cliente);
                        break;

                    case 2:
                        cercaFilmPerTitolo(cliente);
                        break;

                    case 3:
                        visualizzaMiePrenotazioni(cliente);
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
     * Permette al cliente di cercare le proiezioni previste
     * in una determinata data e di selezionarne una per la prenotazione.
     * <p>
     * Richiede una data valida nel formato dd/MM/yyyy e non antecedente
     * alla data odierna. In caso di formato errato o data passata,
     * richiede nuovamente l'inserimento.
     * <p>
     * Mostra le proiezioni future con posti disponibili, numerandole
     * per consentire al cliente di scegliere quella desiderata.
     * La proiezione selezionata viene passata alla procedura
     * di completamento della prenotazione.
     * In caso di selezione non numerica o fuori dall'intervallo
     * delle proiezioni disponibili, richiede nuovamente l'inserimento.
     *
     * @param cliente cliente che effettua la prenotazione
     */
    private void visualizzaProiezioniPerData(Utente cliente) {

        System.out.println("\n===== RICERCA PROIEZIONI PER DATA =====");

        LocalDate data;

        // Richiede una data valida e non antecedente a oggi
        while (true) {

            System.out.print("Inserisci la data (dd/MM/yyyy): ");

            String dataInserita = scanner.nextLine().trim();

            try {
                data = LocalDate.parse(dataInserita, FORMATO_DATA);

                if (data.isBefore(LocalDate.now())) {
                    System.out.println(
                            "La data non può essere antecedente a quella odierna. Riprova."
                    );
                    continue;
                }

                break;

            } catch (DateTimeParseException e) {
                System.out.println(
                        "Formato data non valido. Inserisci la data nel formato dd/MM/yyyy."
                );
            }
        }

        // Recupera le proiezioni della data selezionata
        List<Proiezioni> proiezioni =
                repoProiezioni.cercaProiezioniPerData(data);

        // Mantiene soltanto le proiezioni future con posti disponibili
        List<Proiezioni> disponibili = new ArrayList<>();

        for (Proiezioni proiezione : proiezioni) {

            boolean futura =
                    !proiezione.getDataEoraInizio().isBefore(LocalDateTime.now());

            int prenotati =
                    repoPrenotazioni.getBigliettiPrenotati(proiezione);

            int postiDisponibili =
                    proiezione.getPostiDisponibili(prenotati);

            if (futura && postiDisponibili > 0) {
                disponibili.add(proiezione);
            }
        }

        if (disponibili.isEmpty()) {
            System.out.println(
                    "Non ci sono proiezioni future con posti disponibili per questa data."
            );
            return;
        }

        // Mostra le proiezioni disponibili numerandole
        System.out.println("\n===== PROIEZIONI DEL "
                + data.format(FORMATO_DATA) + " =====");

        for (int i = 0; i < disponibili.size(); i++) {

            Proiezioni proiezione = disponibili.get(i);

            int prenotati =
                    repoPrenotazioni.getBigliettiPrenotati(proiezione);

            int postiDisponibili =
                    proiezione.getPostiDisponibili(prenotati);

            System.out.println("\n" + (i + 1) + ". Film: "
                    + proiezione.getFilm().getTitolo());

            System.out.println("Genere: "
                    + proiezione.getFilm().getGenere());

            System.out.println("Durata: "
                    + proiezione.getFilm().getDurata() + " minuti");

            System.out.println("Orario: "
                    + proiezione.getDataEoraInizio()
                    .format(DateTimeFormatter.ofPattern("HH:mm")));

            System.out.println("Prezzo: "
                    + proiezione.getCostoBiglietto() + " €");

            System.out.println("Posti disponibili: "
                    + postiDisponibili);
        }

        System.out.println("\n----------------------------------");

        // Richiede la selezione della proiezione
        int scelta;

        while (true) {

            System.out.print("Inserisci il numero della proiezione desiderata: ");

            try {

                scelta = Integer.parseInt(scanner.nextLine().trim());

                if (scelta < 1 || scelta > disponibili.size()) {
                    System.out.println("Selezione non valida. Riprova.");
                    continue;
                }

                break;

            } catch (NumberFormatException e) {

                System.out.println("Numero non valido.");
            }
        }

        Proiezioni proiezioneScelta = disponibili.get(scelta - 1);

        // Avvia la procedura comune di prenotazione
        completaPrenotazione(cliente, proiezioneScelta);
    }

    /**
     * Visualizza tutte le prenotazioni associate al cliente autenticato.
     * <p>
     * Per ogni prenotazione mostra il codice identificativo,
     * il film, la data e l'orario della proiezione, il numero
     * di biglietti, i posti assegnati, il costo totale e la data
     * e l'ora di effettuazione della prenotazione, se disponibili.
     *
     * @param cliente cliente autenticato di cui visualizzare
     *                le prenotazioni
     */
    private void visualizzaMiePrenotazioni(Utente cliente) {

        System.out.println("\n===== LE MIE PRENOTAZIONI =====");

        // Recupera le prenotazioni associate all'email del cliente
        List<Prenotazione> prenotazioni =
                repoPrenotazioni.cercaPrenotazioniPerEmail(cliente.getEmail());

        if (prenotazioni.isEmpty()) {
            System.out.println("Non hai ancora effettuato prenotazioni.");
            return;
        }

        // Mostra le prenotazioni recuperate
        for (Prenotazione prenotazione : prenotazioni) {

            Proiezioni proiezione = prenotazione.getProiezione();

            System.out.println("\n----------------------------------");

            System.out.println("Codice prenotazione: "
                    + prenotazione.getCodicePrenotazione());

            System.out.println("Film: "
                    + proiezione.getFilm().getTitolo());

            System.out.println("Data: "
                    + proiezione.getDataEoraInizio().format(FORMATO_DATA));

            System.out.println("Orario: "
                    + proiezione.getDataEoraInizio()
                    .format(DateTimeFormatter.ofPattern("HH:mm")));

            System.out.println("Numero biglietti: "
                    + prenotazione.getNumeroBigliettiPrenotati());

            System.out.println("Posti assegnati: "
                    + prenotazione.getPostiPrenotati());

            System.out.println("Costo totale: "
                    + prenotazione.getCostoTotale() + " €");

            // Mostra la data e l'ora di creazione della prenotazione
            if (prenotazione.getDataOraPrenotazione() != null) {
                System.out.println("Prenotazione effettuata il: "
                        + prenotazione.getDataOraPrenotazione()
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            }
        }

        System.out.println("----------------------------------");
    }


    /**
     * Gestisce l'annullamento di una prenotazione da parte del cliente.
     * <p>
     * Verifica che la prenotazione esista e che appartenga al cliente
     * autenticato. Successivamente richiede una conferma prima
     * di procedere con l'eliminazione dal repository.
     *
     * @param cliente cliente autenticato che richiede l'annullamento
     *                della prenotazione
     */
    private void annullaPrenotazione(Utente cliente) {

        System.out.println("\n===== ANNULLAMENTO PRENOTAZIONE =====");

        // Richiede il codice della prenotazione
        System.out.print("Inserisci il codice della prenotazione: ");

        String codice = scanner.nextLine().trim();

        if (codice.isBlank()) {
            System.out.println("Il codice non può essere vuoto.");
            return;
        }

        // Cerca la prenotazione nel repository
        Prenotazione prenotazione =
                repoPrenotazioni.cercaPrenotazione(codice);

        if (prenotazione == null) {
            System.out.println("Prenotazione non trovata.");
            return;
        }

        // Verifica che la prenotazione appartenga al cliente autenticato
        if (!prenotazione.getCliente().getEmail()
                .equalsIgnoreCase(cliente.getEmail())) {

            System.out.println(
                    "Non puoi annullare una prenotazione appartenente a un altro cliente."
            );
            return;
        }

        // Mostra un riepilogo della prenotazione
        System.out.println("\n===== RIEPILOGO PRENOTAZIONE =====");

        System.out.println("Codice: "
                + prenotazione.getCodicePrenotazione());

        System.out.println("Film: "
                + prenotazione.getProiezione().getFilm().getTitolo());

        System.out.println("Numero biglietti: "
                + prenotazione.getNumeroBigliettiPrenotati());

        System.out.println("Costo totale: "
                + prenotazione.getCostoTotale() + " €");

        // Richiede conferma prima dell'eliminazione
        System.out.print("\nConfermi l'annullamento? (S/N): ");

        String conferma = scanner.nextLine().trim();

        if (!conferma.equalsIgnoreCase("S")) {
            System.out.println("Annullamento non effettuato.");
            return;
        }

        // Elimina la prenotazione dal repository
        boolean esito =
                repoPrenotazioni.eliminaPrenotazione(codice);

        if (esito) {
            System.out.println("Prenotazione annullata correttamente.");
        } else {
            System.out.println("Errore durante l'annullamento della prenotazione.");
        }
    }


    /**
     * Permette al cliente di cercare le proiezioni utilizzando
     * il titolo completo o una parte del titolo del film.
     * <p>
     * La ricerca non distingue tra lettere maiuscole e minuscole.
     * Vengono mostrate esclusivamente le proiezioni future
     * con posti ancora disponibili.
     * <p>
     * Le proiezioni vengono numerate per consentire al cliente
     * di selezionarne una e avviare direttamente la prenotazione.
     *
     * In caso di selezione non numerica o fuori dall'intervallo
     * delle proiezioni disponibili, richiede nuovamente l'inserimento.
     *
     * @param cliente cliente che effettua la prenotazione
     */
    private void cercaFilmPerTitolo(Utente cliente) {

        System.out.println("\n===== RICERCA FILM PER TITOLO =====");
        System.out.print("Inserisci il titolo o una parola chiave: ");

        String parola = scanner.nextLine().trim();

        if (parola.isBlank()) {
            System.out.println("Inserisci un titolo valido.");
            return;
        }

        // Normalizza la parola inserita
        String parolaNormalizzata = parola.toLowerCase(Locale.ROOT);

        // Recupera tutte le proiezioni
        List<Proiezioni> proiezioni = repoProiezioni.getProiezioni();

        // Recupera la data e l'ora attuali
        LocalDateTime adesso = LocalDateTime.now();

        // Crea una lista con le proiezioni corrispondenti alla ricerca
        List<Proiezioni> disponibili = new ArrayList<>();

        for (Proiezioni proiezione : proiezioni) {

            String titolo = proiezione.getFilm()
                    .getTitolo()
                    .toLowerCase(Locale.ROOT);

            LocalDateTime dataOraProiezione =
                    proiezione.getDataEoraInizio();

            // Verifica la corrispondenza parziale del titolo
            boolean corrispondenza =
                    titolo.contains(parolaNormalizzata);

            // Verifica che la proiezione sia ancora futura
            boolean futura =
                    !dataOraProiezione.isBefore(adesso);

            // Verifica che siano presenti posti disponibili
            int prenotati =
                    repoPrenotazioni.getBigliettiPrenotati(proiezione);

            int postiDisponibili =
                    proiezione.getPostiDisponibili(prenotati);

            if (corrispondenza && futura && postiDisponibili > 0) {
                disponibili.add(proiezione);
            }
        }

        if (disponibili.isEmpty()) {
            System.out.println(
                    "Nessuna proiezione futura con posti disponibili "
                            + "trovata per il titolo inserito."
            );
            return;
        }

        // Mostra le proiezioni trovate numerandole
        System.out.println("\n===== RISULTATI DELLA RICERCA =====");

        for (int i = 0; i < disponibili.size(); i++) {

            Proiezioni proiezione = disponibili.get(i);

            int prenotati =
                    repoPrenotazioni.getBigliettiPrenotati(proiezione);

            int postiDisponibili =
                    proiezione.getPostiDisponibili(prenotati);

            System.out.println("\n" + (i + 1) + ". "
                    + proiezione.getFilm().getTitolo());

            System.out.println("Data: "
                    + proiezione.getDataEoraInizio()
                    .format(FORMATO_DATA));

            System.out.println("Orario: "
                    + proiezione.getDataEoraInizio()
                    .format(DateTimeFormatter.ofPattern("HH:mm")));

            System.out.println("Prezzo: "
                    + proiezione.getCostoBiglietto() + " €");

            System.out.println("Posti disponibili: "
                    + postiDisponibili);
        }

        System.out.println("\n----------------------------------");

        // Richiede la selezione della proiezione
        int scelta;

        while (true) {

            System.out.print("Inserisci il numero della proiezione desiderata: ");

            try {

                scelta = Integer.parseInt(scanner.nextLine().trim());

                if (scelta < 1 || scelta > disponibili.size()) {
                    System.out.println("Selezione non valida. Riprova.");
                    continue;
                }

                break;

            } catch (NumberFormatException e) {

                System.out.println("Inserisci un numero valido.");
            }
        }

        if (scelta < 1 || scelta > disponibili.size()) {
            System.out.println("Selezione non valida.");
            return;
        }

        // Recupera la proiezione selezionata
        Proiezioni proiezioneScelta = disponibili.get(scelta - 1);

        // Avvia la procedura comune di prenotazione
        completaPrenotazione(cliente, proiezioneScelta);
    }


    /**
     * Gestisce il completamento della prenotazione di uno o più biglietti
     * per una proiezione precedentemente selezionata dal cliente.
     *
     * Richiede il numero di biglietti desiderati e verifica la disponibilità
     * dei posti.
     *
     * Per i film con un limite di età pari o superiore a 18 anni,
     * richiede la data di nascita di ogni spettatore e verifica che
     * ciascuno soddisfi il requisito di età minima previsto.
     *
     * Mostra la disposizione della sala cinematografica e permette
     * al cliente di selezionare i posti desiderati tra quelli liberi.
     * In caso di inserimento di un codice non valido, di un posto occupato
     * o già selezionato, richiede nuovamente l'inserimento senza
     * interrompere la procedura di prenotazione.
     *
     * In caso di inserimento di un numero di biglietti non valido
     * o minore o uguale a zero, richiede nuovamente l'inserimento
     * senza interrompere la procedura di prenotazione.
     *
     * Infine genera un codice identificativo e registra
     * la prenotazione tramite il repository.
     *
     * @param cliente cliente che effettua la prenotazione
     * @param proiezioneScelta proiezione selezionata dal cliente
     */
    private void completaPrenotazione(
            Utente cliente,
            Proiezioni proiezioneScelta) {

        // Recupera l'età minima richiesta per il film
        int etaMinima = proiezioneScelta.getFilm().getEtaMinima();

        // Chiede il numero di biglietti
        int numeroBiglietti;

        while (true) {

            System.out.print("\nQuanti biglietti desideri prenotare? ");

            try {

                numeroBiglietti = Integer.parseInt(scanner.nextLine().trim());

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

        // Verifica la disponibilità dei posti
        int bigliettiPrenotati =
                repoPrenotazioni.getBigliettiPrenotati(proiezioneScelta);

        int postiDisponibili =
                proiezioneScelta.getPostiDisponibili(bigliettiPrenotati);

        if (numeroBiglietti > postiDisponibili) {
            System.out.println("Posti disponibili insufficienti.");
            return;
        }

        // Verifica l'età di ogni spettatore per i film con limite di almeno 18 anni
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

                        // Verifica che la data non sia futura
                        if (dataNascita.isAfter(LocalDate.now())) {
                            System.out.println(
                                    "La data di nascita non può essere futura."
                            );
                            continue;
                        }

                        // Calcola l'età dello spettatore
                        int etaSpettatore = java.time.Period.between(
                                dataNascita,
                                LocalDate.now()
                        ).getYears();

                        // Verifica il requisito di età minima
                        if (etaSpettatore < etaMinima) {
                            System.out.println(
                                    "Prenotazione non consentita: "
                                            + "lo spettatore non soddisfa "
                                            + "il requisito di età minima."
                            );
                            return;
                        }

                        System.out.println("Età verificata: "
                                + etaSpettatore + " anni.");

                        break;

                    } catch (DateTimeParseException e) {
                        System.out.println(
                                "Data non valida. Inserisci una data "
                                        + "nel formato dd/MM/yyyy."
                        );
                    }
                }
            }

            System.out.println("Verifica dell'età completata.");
        }

        // Recupera i posti ancora disponibili per la proiezione
        List<Posto> postiDisponibiliPerProiezione =
                repoPrenotazioni.getPostiDisponibili(proiezioneScelta);

        // Mostra la disposizione della sala
        System.out.println("\n==================== SALA CINEMAX ====================");
        System.out.println("                          SCHERMO                   ");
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

        // Chiede al cliente di selezionare i posti
        List<Posto> postiScelti = new ArrayList<>();

        for (int i = 0; i < numeroBiglietti; i++) {

            boolean postoValido = false;

            while (!postoValido) {

                System.out.print("Seleziona il posto " + (i + 1) + ": ");

                String codicePosto = scanner.nextLine().trim();

                // Verifica che il codice rispetti il formato previsto
                if (!codicePosto.matches("(?i)[A-J](?:[1-9]|1[0-9]|20)")) {

                    System.out.println(
                            "Codice posto non valido. Inserisci un posto da A1 a J20."
                    );

                    continue;
                }

                // Aggiorna la disponibilità prima di ogni selezione
                List<Posto> disponibilitaAggiornata =
                        repoPrenotazioni.getPostiDisponibili(proiezioneScelta);

                Posto postoScelto = null;

                // Cerca il posto tra quelli disponibili
                for (Posto posto : disponibilitaAggiornata) {

                    if (posto.toString().equalsIgnoreCase(codicePosto)) {
                        postoScelto = posto;
                        break;
                    }
                }

                // Verifica che il posto sia disponibile e non sia già stato scelto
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

        // Genera un codice univoco per la prenotazione
        String codicePrenotazione =
                UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // Crea la prenotazione con i posti selezionati
        Prenotazione prenotazione = new Prenotazione(
                codicePrenotazione,
                cliente,
                proiezioneScelta,
                postiScelti
        );

        // Registra la prenotazione nel repository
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

}
