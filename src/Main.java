import java.util.Scanner;

import model.Utente;
import service.GestioneAdmin;
import repository.RepoProiezioni;
import repository.RepoUtenti;
import repository.RepoPrenotazioni;
import service.GestioneProiezioni;
import service.GestioneUtenti;
import service.GestionePrenotazioni;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        // Inizializzazione dei repository
        RepoUtenti repoUtenti = new RepoUtenti();
        RepoProiezioni repoProiezioni = new RepoProiezioni();

        RepoPrenotazioni repoPrenotazioni =
                new RepoPrenotazioni(repoUtenti, repoProiezioni);

        // Inizializzazione dei servizi
        GestioneUtenti gestioneUtenti =
                new GestioneUtenti(repoUtenti, scanner);

        GestioneProiezioni gestioneProiezioni =
                new GestioneProiezioni(
                        repoProiezioni,
                        repoPrenotazioni,
                        scanner
                );

        GestionePrenotazioni gestionePrenotazioni = new GestionePrenotazioni(
                repoPrenotazioni, repoProiezioni, gestioneUtenti, scanner
        );

        GestioneAdmin gestioneAdmin =
                new GestioneAdmin(gestioneUtenti, repoUtenti, scanner);

        System.out.println("BENVENUTI IN CINEMAX!");
        System.out.println("SELEZIONARE UN'OPZIONE\n");
        System.out.println("Selezionare 1 per Guest");
        System.out.println("Selezionare 2 per Login");
        System.out.println("Selezionare 3 per Registrazione cliente");
        System.out.println("Selezionare 0 per uscire");

        while (true) {

            if (!scanner.hasNextInt()) {
                System.out.println("Inserire un numero valido.");
                scanner.nextLine();
                continue;
            }

            int sceltaUtente = scanner.nextInt();
            scanner.nextLine();

            switch (sceltaUtente) {

                case 1:
                    System.out.println("Accesso come Guest...");
                    gestionePrenotazioni.avviaMenuGuest();
                    break;

                case 2:
                    System.out.println("Accesso come utente registrato...");

                    System.out.println("Inserire la mail");
                    String mail2 = scanner.nextLine();

                    // Ricerca dell'utente tramite mail
                    Utente utente =
                            gestioneUtenti.cercaUtentePerMail(mail2);

                    // Controllo dell'esistenza dell'email
                    while (utente == null) {
                        System.out.println(
                                "Email non registrata. Inserisci nuovamente la mail:"
                        );

                        mail2 = scanner.nextLine();
                        utente = gestioneUtenti.cercaUtentePerMail(mail2);
                    }

                    // Richiesta della password
                    System.out.println("Inserire la password");
                    String password2 = scanner.nextLine();

                    // Controllo della password
                    while (!utente.verificaPassword(password2)) {
                        System.out.println(
                                "Password errata. Inserisci nuovamente la password:"
                        );

                        password2 = scanner.nextLine();
                    }

                    switch (utente.getRuolo()) {

                        case CLIENTE:
                            System.out.println("Accesso all'area clienti.");
                            // Accesso all'area riservata in base al ruolo
                            System.out.println("Ciao " + utente.getNome() + "!");
                            gestionePrenotazioni.avviaMenuCliente(utente);
                            break;

                        case PROIEZIONISTA:
                            System.out.println("Accesso all'area proiezionista.");
                            // Accesso all'area riservata in base al ruolo
                            System.out.println("Ciao " + utente.getNome() + "!");
                            gestioneProiezioni.avviaMenuProiezionista();
                            break;

                        case BIGLIETTAIO:
                            System.out.println("Accesso all'area biglietteria.");
                            // Accesso all'area riservata in base al ruolo
                            System.out.println("Ciao " + utente.getNome() + "!");
                            gestionePrenotazioni.avviaMenuBigliettaio();
                            break;

                        case ADMIN:
                            System.out.println("Accesso all'area amministrativa IT.");
                            System.out.println("Ciao " + utente.getNome() + "!");
                            gestioneAdmin.avviaMenuAdmin();
                            break;
                    }

                    break;

                case 3:
                    Utente clienteRegistrato =
                            gestioneUtenti.avviaRegistrazioneCliente();

                    if (clienteRegistrato != null) {
                        gestionePrenotazioni.avviaMenuCliente(clienteRegistrato);
                    }
                    break;

                case 0:
                    System.out.println("Uscita dal programma...");
                    scanner.close();
                    return;

                default:
                    System.out.println("Scelta non valida. Riprova.");
                    break;
            }
        }
    }
}
