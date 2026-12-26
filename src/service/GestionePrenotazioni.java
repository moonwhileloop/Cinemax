package service;

import model.Utente;
import model.Proiezioni;

import repository.RepoPrenotazioni;
import repository.RepoProiezioni;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class GestionePrenotazioni {

    private final RepoPrenotazioni repoPrenotazioni;
    private final RepoProiezioni repoProiezioni;
    private final Scanner scanner;

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu");

    /**
     * Costruttore della classe GestionePrenotazioni.
     *
     * @param repoPrenotazioni repository delle prenotazioni
     * @param repoProiezioni repository delle proiezioni
     * @param scanner scanner per l'input dell'utente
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
     * Avvia il menu riservato al cliente.
     *
     * @param cliente cliente autenticato
     */
    public void avviaMenuCliente(Utente cliente) {

        int scelta;

        do {
            System.out.println("\n===== AREA CLIENTE =====");
            System.out.println("1. Cerca proiezioni per data");
            System.out.println("2. Prenota biglietti");
            System.out.println("3. Visualizza le mie prenotazioni");
            System.out.println("4. Annulla una prenotazione");
            System.out.println("0. Logout");
            System.out.print("Scelta: ");

            try {
                scelta = Integer.parseInt(scanner.nextLine());

                switch (scelta) {

                    case 1:
                        visualizzaProiezioniPerData();
                        break;

                    case 2:
                        // Da implementare
                        break;

                    case 3:
                        // Da implementare
                        break;

                    case 4:
                        // Da implementare
                        break;

                    case 0:
                        System.out.println("Logout effettuato.");
                        break;

                    default:
                        System.out.println("Scelta non valida.");
                }

            } catch (NumberFormatException e) {
                scelta = -1;
                System.out.println("Inserisci un numero valido.");
            }

        } while (scelta != 0);
    }

    /**
     * Permette al cliente di cercare le proiezioni
     * inserendo la data desiderata.
     */
    private void visualizzaProiezioniPerData() {

        System.out.println("\n===== RICERCA PROIEZIONI =====");
        System.out.print("Inserisci la data (dd/MM/yyyy): ");

        String dataInserita = scanner.nextLine();

        LocalDate data;

        try {
            data = LocalDate.parse(dataInserita, FORMATO_DATA);

        } catch (DateTimeParseException e) {
            System.out.println("Data non valida.");
            return;
        }

        // Recupera le proiezioni della data selezionata
        List<Proiezioni> proiezioni =
                repoProiezioni.cercaProiezioniPerData(data);

        if (proiezioni.isEmpty()) {
            System.out.println(
                    "Non sono presenti proiezioni per la data selezionata."
            );
            return;
        }

        System.out.println("\n===== PROIEZIONI DEL "
                + data.format(FORMATO_DATA) + " =====");

        boolean trovata = false;

        for (Proiezioni proiezione : proiezioni) {

            // Calcola i biglietti già prenotati
            int bigliettiPrenotati =
                    repoPrenotazioni.getBigliettiPrenotati(proiezione);

            // Calcola i posti disponibili
            int postiDisponibili =
                    proiezione.getPostiDisponibili(bigliettiPrenotati);

            if (postiDisponibili > 0) {

                trovata = true;

                System.out.println("\n----------------------------------");

                System.out.println("Film: "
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
        }

        if (!trovata) {
            System.out.println(
                    "Non ci sono proiezioni con posti disponibili "
                            + "per questa data."
            );
        }

        System.out.println("----------------------------------");
    }
}