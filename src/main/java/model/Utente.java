package model;

import Util.PasswordUtil;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;

/**
 * Rappresenta un utente registrato alla piattaforma CineMax.
 *
 * <p>Contiene le informazioni personali e le credenziali dell'utente,
 * oltre al ruolo assegnato, che determina le funzionalità
 * a cui può accedere all'interno dell'applicazione.
 * </p>
 *
 * <p>I ruoli disponibili sono definiti nell'enumerazione {@link Ruolo}:</p>
 * <ul>
 *     <li>CLIENTE</li>
 *     <li>BIGLIETTAIO</li>
 *     <li>PROIEZIONISTA</li>
 *     <li>ADMIN</li>
 * </ul>
 *
 * @author Martina Molteni
 * @version 1.0
 */
public class Utente {

    private String nome;
    private String cognome;
    private String email;
    private String username;
    private String password;
    private LocalDate dataNascita;
    private String domicilio;
    private Ruolo ruolo;

    private static final DateTimeFormatter FORMATTER_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Crea un utente inizializzando tutte le sue caratteristiche personali,
     * le credenziali di accesso e il ruolo assegnato.
     *
     * @param nome nome dell'utente
     * @param cognome cognome dell'utente
     * @param email indirizzo email dell'utente
     * @param username nome utente scelto per l'accesso alla piattaforma
     * @param password password dell'utente, memorizzata sotto forma di hash
     * @param dataNascita data di nascita dell'utente
     * @param domicilio domicilio dell'utente
     * @param ruolo ruolo assegnato all'utente, definito nell'enumerazione {@link Ruolo}
     */
    public Utente(String nome, String cognome, String email, String username, String password, LocalDate dataNascita, String domicilio, Ruolo ruolo) {
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
        this.username = username;
        this.password = password;
        this.dataNascita = dataNascita;
        this.domicilio = domicilio;
        this.ruolo = ruolo;
    }

    /**
     * Restituisce il nome dell'utente.
     *
     * @return nome dell'utente
     */
    public String getNome() {
        return nome;
    }

    /**
     * Imposta il nome dell'utente.
     *
     * @param nome nuovo nome dell'utente
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Restituisce il cognome dell'utente.
     *
     * @return cognome dell'utente
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * Imposta il cognome dell'utente.
     *
     * @param cognome nuovo cognome dell'utente
     */
    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    /**
     * Restituisce l'indirizzo email dell'utente.
     *
     * @return indirizzo email dell'utente
     */
    public String getEmail() {
        return email;
    }

    /**
     * Imposta l'indirizzo email dell'utente.
     *
     * @param email nuovo indirizzo email dell'utente
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Restituisce lo username dell'utente.
     *
     * @return username dell'utente
     */
    public String getUsername() {
        return username;
    }

    /**
     * Imposta lo username dell'utente.
     *
     * @param username nuovo username dell'utente
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Imposta la password dell'utente.
     *
     * @param password password da assegnare all'utente
     */
    public void setPassword(String password) { //da cifrare
        this.password = password;
    }

    /**
     * Restituisce la password memorizzata sotto forma di hash.
     *
     * @return hash della password dell'utente
     */
    public String getPasswordHash() {
        return password;
    }

    /**
     * Verifica se la password inserita corrisponde a quella memorizzata
     * per l'utente confrontando i rispettivi hash.
     *
     * @param passwordInserita password in chiaro inserita dall'utente
     * @return true se la password inserita corrisponde a quella memorizzata,
     *         false altrimenti
     */
    public boolean verificaPassword(String passwordInserita) {
        return password.equals(PasswordUtil.hashPassword(passwordInserita));
    }

    /**
     * Restituisce la data di nascita dell'utente.
     *
     * @return data di nascita dell'utente
     */
    public LocalDate getDataNascita() {
        return dataNascita;
    }

    /**
     * Imposta la data di nascita dell'utente.
     *
     * @param dataNascita nuova data di nascita dell'utente
     */
    public void setDataNascita(LocalDate dataNascita) {
        this.dataNascita = dataNascita;
    }

    /**
     * Restituisce il domicilio dell'utente.
     *
     * @return domicilio dell'utente
     */
    public String getDomicilio() {
        return domicilio;
    }

    /**
     * Imposta il domicilio dell'utente.
     *
     * @param domicilio nuovo domicilio dell'utente
     */
    public void setDomicilio(String domicilio) {
        this.domicilio = domicilio;
    }

    /**
     * Restituisce il ruolo assegnato all'utente.
     *
     * @return ruolo dell'utente
     */
    public Ruolo getRuolo() {
        return ruolo;
    }

    /**
     * Imposta il ruolo dell'utente.
     *
     * @param ruolo nuovo ruolo da assegnare all'utente
     */
    public void setRuolo(Ruolo ruolo) {
        this.ruolo = ruolo;
    }

    /**
     * Calcola e restituisce l'età attuale dell'utente
     * a partire dalla data di nascita.
     *
     * @return età dell'utente espressa in anni
     */
    public int getEta() {
        return Period.between(dataNascita, LocalDate.now()).getYears();
    }

    /**
     * Restituisce una rappresentazione testuale dell'utente.
     *
     * <p>La stringa contiene le principali informazioni dell'utente:
     * nome, cognome, username, data di nascita, età, domicilio e ruolo.
     * </p>
     *
     * @return stringa contenente le informazioni dell'utente
     */
    @Override
    public String toString() {
        return "model.Utente:\n" +
                "nome: " + nome + "\n" +
                "cognome: " + cognome + "\n" +
                "username: " + username + "\n" +
                "data di nascita: " + dataNascita.format(FORMATTER_DATA) + "\n" +
                "età: " + getEta() + "\n" +
                "domicilio: " + domicilio + "\n" +
                "ruolo: " + ruolo;
    }

}