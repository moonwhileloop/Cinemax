package service;

import model.Utente;
import repository.RepoUtenti;
import model.Ruolo;
import Util.PasswordUtil;

import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

import java.time.LocalDate;

import java.util.Scanner;

/**
 * Gestisce le operazioni relative agli utenti del sistema CINEMAX.
 *
 * <p>Si occupa della registrazione, dell'autenticazione, della ricerca
 * e della validazione dei dati degli utenti, delegando l'accesso
 * e la gestione dei dati al repository {@link RepoUtenti}.
 * </p>
 *
 * <p>Gestisce inoltre l'acquisizione dei dati necessari alla registrazione
 * di nuovi clienti e la verifica dei requisiti delle credenziali.
 * </p>
 *
 */
public class GestioneUtenti {

    private final RepoUtenti repoUtenti;
    private final Scanner scanner;

    /**
     * Inizializza il servizio per la gestione degli utenti.
     *
     * <p>Associa il repository utilizzato per accedere ai dati degli utenti
     * e lo scanner utilizzato per acquisire gli input.
     * </p>
     *
     * @param repoUtenti repository utilizzata per accedere e gestire i dati degli utenti
     * @param scanner scanner utilizzato per acquisire i dati inseriti dall'utente
     * @throws IllegalArgumentException se la repository o lo scanner sono {@code null}
     */
    public GestioneUtenti(RepoUtenti repoUtenti, Scanner scanner) {
        if (repoUtenti == null || scanner == null) {
            throw new IllegalArgumentException(
                    "La repository e lo Scanner non possono essere null."
            );
        }

        this.repoUtenti = repoUtenti;
        this.scanner = scanner;
    }

    /**
     * Registra un nuovo cliente nel sistema.
     *
     * <p>Verifica che l'utente non sia {@code null} e delega al repository
     * l'inserimento e il salvataggio dei relativi dati.</p>
     *
     * @param utente cliente da registrare
     * @return {@code true} se la registrazione è avvenuta con successo,
     *         {@code false} altrimenti
     */
    public boolean registrazioneCliente(Utente utente) {
        if (utente == null)
            return false;

        return repoUtenti.aggiungiUtente(utente);
    }

    /**
     * Registra un nuovo utente nel sistema.
     *
     * <p>Verifica che l'utente non sia {@code null} e delega al repository
     * l'inserimento e il salvataggio dei relativi dati.</p>
     *
     * @param utente utente da registrare
     * @return {@code true} se la registrazione è avvenuta con successo,
     *         {@code false} altrimenti
     */
    public boolean registraUtente(Utente utente) {
        if (utente == null)
            return false;

        return repoUtenti.aggiungiUtente(utente);
    }

    /**
     * Effettua l'autenticazione di un utente tramite email e password.
     *
     * <p>Ricerca l'utente nel repository attraverso l'indirizzo email
     * e verifica la correttezza della password inserita.
     * </p>
     *
     * <p>Se le credenziali risultano valide restituisce l'utente autenticato;
     * in caso contrario, restituisce {@code null}.
     * </p>
     *
     * @param mail indirizzo email dell'utente
     * @param password password inserita dall'utente
     * @return l'utente autenticato se le credenziali sono valide,
     *         {@code null} altrimenti
     */
    public Utente loginUtente(String mail, String password) {

        if (mail == null || mail.isBlank() || password == null) {
            return null;
        }

        Utente utente = repoUtenti.cercaPerMail(mail);

        if (utente != null && utente.verificaPassword(password)) {
            return utente;
        }

        return null;
    }

    /**
     * Verifica che una data di nascita sia valida.
     *
     * <p>La data deve essere diversa da {@code null} e precedente alla data
     * corrente.
     * </p>
     *
     * @param dataNascita data di nascita da verificare
     * @return {@code true} se la data è valida, {@code false} altrimenti
     */
    public boolean verificaDataNascita(LocalDate dataNascita) {
        return dataNascita != null && dataNascita.isBefore(LocalDate.now());
    }

    /**
     * Verifica che tutti i campi obbligatori dell'utente siano compilati.
     *
     * <p>Controlla la presenza di nome, cognome, email, username, domicilio
     * e password. Restituisce il nome del primo campo mancante o vuoto,
     * interrompendo la verifica al primo errore rilevato.
     * </p>
     *
     * @param utente utente di cui verificare i dati
     * @return nome del primo campo non compilato, oppure {@code null}
     *         se tutti i campi obbligatori sono presenti
     */
    public String verificaCampiObbligatori(Utente utente) {

        if (utente == null)
            return "utente";

        if (utente.getNome() == null || utente.getNome().isBlank())
            return "nome";

        if (utente.getCognome() == null || utente.getCognome().isBlank())
            return "cognome";

        if (utente.getEmail() == null || utente.getEmail().isBlank())
            return "email";

        if (utente.getUsername() == null || utente.getUsername().isBlank())
            return "username";

        if (utente.getDomicilio() == null || utente.getDomicilio().isBlank())
            return "domicilio";

        if (utente.getPasswordHash() == null || utente.getPasswordHash().isBlank())
            return "password";

        return null;
    }

    /**
     * Verifica che una password rispetti i requisiti minimi di sicurezza.
     *
     * <p>La password deve contenere almeno 8 caratteri, una lettera maiuscola,
     * una lettera minuscola, un numero e almeno un carattere speciale.</p>
     *
     * @param password password da verificare
     * @return {@code true} se la password rispetta tutti i requisiti,
     *         {@code false} altrimenti
     */
    public boolean verificaPassword(String password) {

        if (password == null || password.length() < 8)
            return false;

        return password.matches(".*[A-Z].*")
                && password.matches(".*[a-z].*")
                && password.matches(".*[0-9].*")
                && password.matches(".*[^A-Za-z0-9].*");
    }

    /**
     * Cerca un utente registrato tramite il suo indirizzo email.
     *
     * <p>Se l'indirizzo email è {@code null} o vuoto, restituisce
     * direttamente {@code null}; altrimenti delega la ricerca al repository.
     * </p>
     *
     * @param email indirizzo email dell'utente da cercare
     * @return l'utente corrispondente all'indirizzo email,
     *         oppure {@code null} se non viene trovato
     */
    public Utente cercaUtentePerMail(String email) {
        if (email == null || email.isBlank())
            return null;

        return repoUtenti.cercaPerMail(email);
    }

    /**
     * Cerca un utente registrato tramite il suo username.
     *
     * <p>Se lo username è {@code null} o vuoto restituisce direttamente
     * {@code null} altrimenti delega la ricerca al repository.
     * </p>
     *
     * @param username username dell'utente da cercare
     * @return l'utente corrispondente allo username,
     *         oppure {@code null} se non viene trovato
     */
    public Utente cercaUtentePerUsername(String username) {
        if (username == null || username.isBlank())
            return null;

        return repoUtenti.cercaPerUsername(username);
    }

    /**
     * Avvia la procedura di registrazione di un nuovo cliente.
     *
     * <p>Acquisisce i dati personali e le credenziali del cliente
     * verificando la validità della data di nascita e la compilazione
     * dei campi obbligatori.
     * </p>
     *
     * <p>Controlla inoltre che email e username non siano già utilizzati
     * e che la password rispetti i requisiti minimi di sicurezza.
     * La password viene sottoposta ad hashing prima di essere memorizzata.
     * </p>
     *
     * <p>Se tutti i controlli vengono superati, delega la registrazione
     * al metodo {@link #registrazioneCliente(Utente)}.
     * </p>
     *
     * @return il nuovo cliente registrato, oppure {@code null}
     *         se la registrazione non è riuscita
     */
    public Utente avviaRegistrazioneCliente() {

        System.out.println("Registrazione utente...");

        System.out.println("Nome:");
        String nome = scanner.nextLine();

        System.out.println("Cognome:");
        String cognome = scanner.nextLine();

        System.out.println("Mail:");
        String mail3 = scanner.nextLine();

        System.out.println("Username:");
        String username = scanner.nextLine();

        // Controllo della data di nascita
        DateTimeFormatter formatter = DateTimeFormatter
                .ofPattern("dd/MM/uuuu")
                .withResolverStyle(ResolverStyle.STRICT);

        LocalDate dataNascita3 = null;

        while (dataNascita3 == null) {
            System.out.println("Data di nascita (gg/MM/aaaa):");
            String dataNascita = scanner.nextLine();

            try {
                LocalDate dataInserita =
                        LocalDate.parse(dataNascita, formatter);

                if (verificaDataNascita(dataInserita)) {
                    dataNascita3 = dataInserita;
                } else {
                    System.out.println(
                            "Data di nascita non valida. Riprova!"
                    );
                }

            } catch (DateTimeParseException e) {
                System.out.println(
                        "Data non valida. Inserire una data nel formato gg/MM/aaaa."
                );
            }
        }

        System.out.println("Domicilio:");
        String domicilio = scanner.nextLine();

        System.out.println(
                "Password:\n(La password deve rispettare i seguenti requisiti:" +
                        "\n - minimo 8 caratteri;" +
                        "\n - almeno una lettera minuscola" +
                        "\n - almeno una lettera maiuscola;" +
                        "\n - almeno un numero;" +
                        "\n - almeno un carattere speciale.)"
        );

        String password3 = scanner.nextLine();

        Utente nuovoUtente = new Utente(
                nome,
                cognome,
                mail3,
                username,
                PasswordUtil.hashPassword(password3),
                dataNascita3,
                domicilio,
                Ruolo.CLIENTE
        );

        // Controllo dei campi obbligatori
        String campoMancante;

        while ((campoMancante =
                verificaCampiObbligatori(nuovoUtente)) != null) {

            System.out.println(
                    "Il campo " + campoMancante +
                            " è obbligatorio. Inseriscilo nuovamente:"
            );

            switch (campoMancante) {

                case "nome":
                    nome = scanner.nextLine();
                    nuovoUtente.setNome(nome);
                    break;

                case "cognome":
                    cognome = scanner.nextLine();
                    nuovoUtente.setCognome(cognome);
                    break;

                case "email":
                    mail3 = scanner.nextLine();
                    nuovoUtente.setEmail(mail3);
                    break;

                case "username":
                    username = scanner.nextLine();
                    nuovoUtente.setUsername(username);
                    break;

                case "domicilio":
                    domicilio = scanner.nextLine();
                    nuovoUtente.setDomicilio(domicilio);
                    break;

                case "password":
                    password3 = scanner.nextLine();
                    nuovoUtente.setPassword(
                            PasswordUtil.hashPassword(password3)
                    );
                    break;
            }
        }

        // Controllo dello username duplicato
        while (cercaUtentePerUsername(
                nuovoUtente.getUsername()) != null) {

            System.out.println(
                    "Username già utilizzato. Inserisci un nuovo username:"
            );

            username = scanner.nextLine();
            nuovoUtente.setUsername(username);
        }

        // Controllo dell'email duplicata
        while (cercaUtentePerMail(
                nuovoUtente.getEmail()) != null) {

            System.out.println(
                    "Email già utilizzata. Inserisci una nuova email:"
            );

            mail3 = scanner.nextLine();
            nuovoUtente.setEmail(mail3);
        }

        // Controllo dei requisiti minimi della password
        while (!verificaPassword(password3)) {

            System.out.println(
                    "La password non rispetta i requisiti minimi. Inserire una nuova password:"
            );

            password3 = scanner.nextLine();

            nuovoUtente.setPassword(
                    PasswordUtil.hashPassword(password3)
            );
        }

        // Registrazione del nuovo cliente
        boolean registrazioneRiuscita =
                registrazioneCliente(nuovoUtente);

        if (registrazioneRiuscita) {
            System.out.println("Registrazione completata!");
            return nuovoUtente;
        } else {
            System.out.println("Registrazione non riuscita.");
            return null;
        }
    }

}