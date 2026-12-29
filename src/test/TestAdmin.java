package test;

import repository.RepoUtenti;
import service.GestioneUtenti;
import service.GestioneAdmin;
import java.util.Scanner;

public class TestAdmin {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        RepoUtenti repoUtenti = new RepoUtenti();
        GestioneUtenti gestioneUtenti =
                new GestioneUtenti(repoUtenti, scanner);

        GestioneAdmin gestioneAdmin =
                new GestioneAdmin(gestioneUtenti, repoUtenti, scanner);

        gestioneAdmin.avviaMenuAdmin();
    }
}