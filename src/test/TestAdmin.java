package test;

import repository.RepoUtenti;
import service.GestioneUtenti;
import service.GestioneAdmin;

public class TestAdmin {

    public static void main(String[] args) {

        RepoUtenti repoUtenti = new RepoUtenti();
        GestioneUtenti gestioneUtenti = new GestioneUtenti(repoUtenti);

        GestioneAdmin gestioneAdmin =
                new GestioneAdmin(gestioneUtenti, repoUtenti);

        gestioneAdmin.avviaMenuAdmin();
    }
}