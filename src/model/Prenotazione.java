
package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Rappresenta una prenotazione effettuata da un cliente per una determinata
 * proiezione cinematografica.
 *
 * Ogni prenotazione contiene un codice identificativo, il cliente che l'ha
 * effettuata, la proiezione scelta, i posti assegnati e la data e l'ora
 * in cui è stata effettuata.
 */
public class Prenotazione {

    /** Codice identificativo univoco della prenotazione. */
    private String codicePrenotazione;

    /** Cliente che ha effettuato la prenotazione. */
    private Utente cliente;

    /** Proiezione cinematografica a cui si riferisce la prenotazione. */
    private Proiezioni proiezione;

    /** Data e ora in cui è stata effettuata la prenotazione. */
    private LocalDateTime dataOraPrenotazione;

    /** Data e ora dell'ultima modifica della prenotazione. */
    private LocalDateTime dataOraUltimaModifica;

    /** Elenco dei posti assegnati alla prenotazione. */
    private List<Posto> postiPrenotati;

    /**
     * Crea una prenotazione con posti assegnati.
     * La data e l'ora vengono impostate automaticamente al momento
     * della creazione.
     *
     * @param codicePrenotazione codice identificativo della prenotazione
     * @param cliente cliente che effettua la prenotazione
     * @param proiezione proiezione scelta
     * @param postiPrenotati elenco dei posti selezionati
     */
    public Prenotazione(String codicePrenotazione, Utente cliente,
                        Proiezioni proiezione, List<Posto> postiPrenotati) {

        this(codicePrenotazione, cliente, proiezione, postiPrenotati,
                LocalDateTime.now());
    }

    /**
     * Crea una prenotazione con posti assegnati, specificando
     * la data e l'ora in cui è stata effettuata.
     *
     * @param codicePrenotazione codice identificativo della prenotazione
     * @param cliente cliente che effettua la prenotazione
     * @param proiezione proiezione scelta
     * @param postiPrenotati elenco dei posti selezionati
     * @param dataOraPrenotazione data e ora della prenotazione
     */
    public Prenotazione(String codicePrenotazione, Utente cliente,
                        Proiezioni proiezione, List<Posto> postiPrenotati,
                        LocalDateTime dataOraPrenotazione) {

        this.codicePrenotazione = codicePrenotazione;
        this.cliente = cliente;
        this.proiezione = proiezione;
        this.postiPrenotati = new ArrayList<>(postiPrenotati);
        this.dataOraPrenotazione = dataOraPrenotazione;
    }

    /**
     * Restituisce il codice identificativo della prenotazione.
     *
     * @return codice della prenotazione
     */
    public String getCodicePrenotazione() {
        return codicePrenotazione;
    }

    /**
     * Modifica il codice identificativo della prenotazione.
     *
     * @param codicePrenotazione nuovo codice identificativo
     */
    public void setCodicePrenotazione(String codicePrenotazione) {
        this.codicePrenotazione = codicePrenotazione;
    }

    /**
     * Restituisce il cliente associato alla prenotazione.
     *
     * @return cliente della prenotazione
     */
    public Utente getCliente() {
        return cliente;
    }

    /**
     * Modifica il cliente associato alla prenotazione.
     *
     * @param cliente nuovo cliente
     */
    public void setCliente(Utente cliente) {
        this.cliente = cliente;
    }

    /**
     * Restituisce la proiezione associata alla prenotazione.
     *
     * @return proiezione scelta
     */
    public Proiezioni getProiezione() {
        return proiezione;
    }

    /**
     * Modifica la proiezione associata alla prenotazione.
     *
     * @param proiezione nuova proiezione
     */
    public void setProiezione(Proiezioni proiezione) {
        this.proiezione = proiezione;
    }

    /**
     * Restituisce il numero di biglietti prenotati.
     * Il numero viene ricavato automaticamente dalla quantità
     * di posti assegnati.
     *
     * @return numero di biglietti prenotati
     */
    public int getNumeroBigliettiPrenotati() {
        return postiPrenotati.size();
    }

    /**
     * Restituisce la data e l'ora della prenotazione.
     *
     * @return data e ora della prenotazione
     */
    public LocalDateTime getDataOraPrenotazione() {
        return dataOraPrenotazione;
    }

    /**
     * Modifica la data e l'ora della prenotazione.
     *
     * @param dataOraPrenotazione nuova data e ora
     */
    public void setDataOraPrenotazione(LocalDateTime dataOraPrenotazione) {
        this.dataOraPrenotazione = dataOraPrenotazione;
    }

    /**
     * Restituisce la data e l'ora dell'ultima modifica della prenotazione.
     *
     * @return data e ora dell'ultima modifica, oppure null se la prenotazione
     *         non è mai stata modificata
     */
    public LocalDateTime getDataOraUltimaModifica() {
        return dataOraUltimaModifica;
    }

    /**
     * Imposta la data e l'ora dell'ultima modifica della prenotazione.
     *
     * @param dataOraUltimaModifica data e ora dell'ultima modifica
     */
    public void setDataOraUltimaModifica(LocalDateTime dataOraUltimaModifica) {
        this.dataOraUltimaModifica = dataOraUltimaModifica;
    }

    /**
     * Restituisce una copia dell'elenco dei posti prenotati.
     *
     * @return lista dei posti assegnati alla prenotazione
     */
    public List<Posto> getPostiPrenotati() {
        return new ArrayList<>(postiPrenotati);
    }

    /**
     * Modifica l'elenco dei posti assegnati alla prenotazione.
     *
     * @param postiPrenotati nuovo elenco dei posti
     */
    public void setPostiPrenotati(List<Posto> postiPrenotati) {
        this.postiPrenotati = new ArrayList<>(postiPrenotati);
    }

    /**
     * Calcola il costo complessivo della prenotazione.
     *
     * @return costo totale della prenotazione
     */
    public double getCostoTotale() {
        return proiezione.getCostoBiglietto() * getNumeroBigliettiPrenotati();
    }

    /**
     * Restituisce una rappresentazione testuale della prenotazione.
     *
     * @return rappresentazione testuale della prenotazione
     */
    @Override
    public String toString() {
        return "Prenotazione{" +
                "codicePrenotazione='" + codicePrenotazione + '\'' +
                ", cliente=" + cliente +
                ", proiezione=" + proiezione +
                ", numeroBigliettiPrenotati=" + getNumeroBigliettiPrenotati() +
                ", postiPrenotati=" + postiPrenotati +
                ", dataOraPrenotazione=" + dataOraPrenotazione +
                ", dataOraUltimaModifica=" + dataOraUltimaModifica +
                '}';
    }
}
