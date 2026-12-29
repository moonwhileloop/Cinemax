package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Rappresenta una proiezione cinematografica.
 *
 * <p>Una proiezione associa un film a una specifica data e ora di inizio
 * e definisce il costo del relativo biglietto.
 * Ogni proiezione è identificata da un codice univoco e si svolge
 * in una sala con una capienza massima di 200 posti.</p>
 *
 * @author Martina Molteni
 * @version 1.0
 */
public class Proiezioni {

    private static final int POSTI_TOTALI = 200;

    private int idProiezione;
    private Film film;
    private LocalDateTime dataEoraInizio;
    private double costoBiglietto;

    private static final DateTimeFormatter FORMATTER_DATA_ORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /**
     * Crea una nuova proiezione inizializzando tutti i suoi attributi.
     *
     * @param idProiezione identificativo univoco della proiezione
     * @param film film associato alla proiezione
     * @param dataEoraInizio data e ora di inizio della proiezione
     * @param costoBiglietto costo unitario del biglietto
     */
    public Proiezioni(int idProiezione, Film film, LocalDateTime dataEoraInizio, double costoBiglietto) {
        this.idProiezione = idProiezione;
        this.film = film;
        this.dataEoraInizio = dataEoraInizio;
        this.costoBiglietto = costoBiglietto;
    }

    /**
     * Restituisce il film associato alla proiezione.
     *
     * @return film proiettato
     */
    public Film getFilm() {
        return film;
    }

    /**
     * Imposta il film associato alla proiezione.
     *
     * @param film nuovo film da associare alla proiezione
     */
    public void setFilm(Film film) {
        this.film = film;
    }

    /**
     * Restituisce l'identificativo univoco della proiezione.
     *
     * @return identificativo della proiezione
     */
    public int getIdProiezione() {
        return idProiezione;
    }

    /**
     * Imposta l'identificativo della proiezione.
     *
     * @param idProiezione nuovo identificativo della proiezione
     */
    public void setIdProiezione(int idProiezione) {
        this.idProiezione = idProiezione;
    }

    /**
     * Restituisce la data e l'ora di inizio della proiezione.
     *
     * @return data e ora di inizio della proiezione
     */
    public LocalDateTime getDataEoraInizio() {
        return dataEoraInizio;
    }

    /**
     * Imposta la data e l'ora di inizio della proiezione.
     *
     * @param dataEoraInizio nuova data e ora di inizio
     */
    public void setDataEoraInizio(LocalDateTime dataEoraInizio) {
        this.dataEoraInizio = dataEoraInizio;
    }

    /**
     * Restituisce il costo unitario del biglietto.
     *
     * @return costo del biglietto per la specifica proiezione
     */
    public double getCostoBiglietto() {
        return costoBiglietto;
    }

    /**
     * Imposta il costo unitario del biglietto.
     *
     * @param costoBiglietto nuovo costo del biglietto
     */
    public void setCostoBiglietto(double costoBiglietto) {
        this.costoBiglietto = costoBiglietto;
    }

    /**
     * Calcola il numero di posti ancora disponibili sottraendo
     * i posti già prenotati dalla capienza totale della sala.
     *
     * @param postiPrenotati numero di posti già prenotati per la proiezione
     * @return numero di posti ancora disponibili
     */
    public int getPostiDisponibili(int postiPrenotati) {
        return POSTI_TOTALI - postiPrenotati;
    }

    /**
     * Restituisce una rappresentazione testuale della proiezione,
     * contenente il film associato, la data e l'ora di inizio
     * e il costo del biglietto.
     *
     * @return rappresentazione testuale della proiezione
     */
    @Override
    public String toString() {
        return "Proiezione: " +
                "film= " + film +
                ", data e ora inizio film = " + dataEoraInizio.format(FORMATTER_DATA_ORA) +
                ", costo del biglietto= " + costoBiglietto;
    }
}