
package service;

import model.Utente;
import model.Ruolo;
import repository.RepoUtenti;
import Util.PasswordUtil;

import java.util.List;
import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Gestisce le funzionalità riservate all'amministratore del sistema CINEMAX.
 *
 * <p>La classe consente all'amministratore di accedere al menu dedicato,
 * registrare nuovi membri del personale assegnando loro un ruolo specifico
 * e visualizzare l'elenco degli utenti registrati nel sistema.</p>
 *
 * <p>La registrazione del personale viene gestita attraverso la classe
 * {@link GestioneUtenti}, mentre la consultazione e la persistenza
 * dei dati sono delegate alla classe {@link RepoUtenti}.</p>
 */
public class GestioneAdmin {

    private final GestioneUtenti gestioneUtenti;
    private final RepoUtenti repoUtenti;
    private final Scanner scanner;

    /**
     * Costruisce un nuovo gestore delle funzionalità amministrative.
     *
     * @param gestioneUtenti oggetto responsabile della gestione degli utenti
     * @param repoUtenti repository utilizzata per accedere ai dati degli utenti
     * @param scanner oggetto utilizzato per acquisire gli input da console
     */
    public GestioneAdmin(GestioneUtenti gestioneUtenti, RepoUtenti repoUtenti,
                         Scanner scanner) {
        this.gestioneUtenti = gestioneUtenti;
        this.repoUtenti = repoUtenti;
        this.scanner = scanner;
    }

    /**
     * Avvia il menu riservato all'amministratore.
     *
     * <p>Visualizza le operazioni disponibili e acquisisce la scelta
     * dell'amministratore. In base all'opzione selezionata, permette
     * di registrare un proiezionista, registrare un bigliettaio
     * oppure visualizzare gli utenti registrati.</p>
     *
     * <p>Il menu rimane attivo fino alla selezione dell'opzione di logout.</p>
     */
    public void avviaMenuAdmin() {

        int scelta;

        do {
            System.out.println("\n===== AREA AMMINISTRATIVA CINEMAX =====");
            System.out.println("1. Registra un proiezionista");
            System.out.println("2. Registra un bigliettaio");
            System.out.println("3. Visualizza utenti registrati");
            System.out.println("0. Logout");

            System.out.println("Seleziona un'opzione:");

            while (!scanner.hasNextInt()) {
                System.out.println("Inserire un numero valido.");
                scanner.nextLine();
            }

            scelta = scanner.nextInt();
            scanner.nextLine();

            switch (scelta) {

                case 1:
                    registraPersonale(Ruolo.PROIEZIONISTA);
                    break;

                case 2:
                    registraPersonale(Ruolo.BIGLIETTAIO);
                    break;

                case 3:
                    System.out.println("Visualizzazione utenti...");
                    visualizzaUtenti();
                    break;

                case 0:
                    System.out.println("Logout amministratore...");
                    break;

                default:
                    System.out.println("Scelta non valida.");
            }

        } while (scelta != 0);
    }

    /**
     * Acquisisce i dati e registra un nuovo membro del personale.
     *
     * <p>Il metodo raccoglie le informazioni anagrafiche e le credenziali
     * del nuovo utente, verifica la validità della data di nascita
     * e crea un oggetto {@link Utente} assegnandogli il ruolo ricevuto
     * come parametro.</p>
     *
     * <p>La password viene sottoposta ad hashing tramite
     * {@link PasswordUtil#hashPassword(String)} prima di essere
     * associata all'oggetto utente.</p>
     *
     * <p>La registrazione viene delegata a {@link GestioneUtenti}.
     * Se l'operazione non va a buon fine, viene mostrato un messaggio
     * di errore relativo alla registrazione.</p>
     *
     * @param ruolo ruolo da assegnare al nuovo membro del personale,
     *              ad esempio {@link Ruolo#PROIEZIONISTA}
     *              oppure {@link Ruolo#BIGLIETTAIO}
     */
    private void registraPersonale(Ruolo ruolo) {

        System.out.println("\n===== REGISTRAZIONE " + ruolo + " =====");

        System.out.println("Nome:");
        String nome = scanner.nextLine();

        System.out.println("Cognome:");
        String cognome = scanner.nextLine();

        System.out.println("Email:");
        String email = scanner.nextLine();

        System.out.println("Username:");
        String username = scanner.nextLine();

        // Controllo della data di nascita
        DateTimeFormatter formatter = DateTimeFormatter
                .ofPattern("dd/MM/uuuu")
                .withResolverStyle(ResolverStyle.STRICT);

        LocalDate dataNascita = null;

        while (dataNascita == null) {

            System.out.println("Data di nascita (gg/MM/aaaa):");
            String dataInserita = scanner.nextLine();

            try {
                LocalDate data = LocalDate.parse(dataInserita, formatter);

                if (gestioneUtenti.verificaDataNascita(data)) {
                    dataNascita = data;
                } else {
                    System.out.println("Data non valida. Riprova!");
                }

            } catch (DateTimeParseException e) {
                System.out.println("Formato non valido. Usa gg/MM/aaaa.");
            }
        }

        System.out.println("Domicilio:");
        String domicilio = scanner.nextLine();

        System.out.println("Password:");
        String password = scanner.nextLine();

        // Creazione del nuovo utente con il ruolo ricevuto dal menu
        Utente nuovoUtente = new Utente(
                nome,
                cognome,
                email,
                username,
                PasswordUtil.hashPassword(password),
                dataNascita,
                domicilio,
                ruolo
        );

        // Registrazione del nuovo utente
        boolean registrazioneRiuscita = gestioneUtenti.registraUtente(nuovoUtente);

        if (!registrazioneRiuscita) {
            System.out.println("Registrazione non riuscita.");
            System.out.println("Email o username già utilizzati.");
        }
    }

    /**
     * Visualizza l'elenco degli utenti registrati nel sistema.
     *
     * <p>Per ogni utente vengono mostrati un identificativo progressivo,
     * nome, cognome, indirizzo email e ruolo.</p>
     *
     * <p>Al termine della visualizzazione viene riportato il numero
     * totale degli utenti registrati.</p>
     *
     * <p>Se non sono presenti utenti, viene mostrato un messaggio
     * informativo.</p>
     */
    private void visualizzaUtenti() {

        List<Utente> utenti = repoUtenti.getUtenti();

        if (utenti.isEmpty()) {
            System.out.println("Non sono presenti utenti registrati.");
            return;
        }

        System.out.println("\n==================== UTENTI REGISTRATI ====================");

        System.out.printf("%-4s %-15s %-15s %-35s %-20s%n",
                "ID", "NOME", "COGNOME", "EMAIL", "RUOLO");

        System.out.println("------------------------------------------------------------------------------------------");

        for (int i = 0; i < utenti.size(); i++) {

            Utente utente = utenti.get(i);

            System.out.printf("%-4d %-15s %-15s %-35s %-20s%n",
                    i + 1,
                    utente.getNome(),
                    utente.getCognome(),
                    utente.getEmail(),
                    utente.getRuolo());
        }

        System.out.println("------------------------------------------------------------------------------------------");
        System.out.println("Totale utenti registrati: " + utenti.size());
    }
}
