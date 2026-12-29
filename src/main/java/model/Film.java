package model;

/**
 * Rappresenta un film presente nel catalogo.
 *
 * <p>Contiene le informazioni necessarie per descrivere un film:
 * titolo, genere cinematografico, regista, anno di uscita,
 * durata ed età minima consigliata per la visione.</p>
 *
 * @author Martina Molteni
 * @version 1.0
 */
public class Film {

    private String titolo;
    private String genere;
    private String regista;
    private int anno;
    private int durata;
    private int etaMinima;

    /**
     * Crea un nuovo film inizializzando tutti i suoi attributi.
     *
     * @param titolo titolo del film
     * @param genere genere cinematografico del film
     * @param regista nome del regista
     * @param anno anno di uscita del film
     * @param durata durata del film espressa in minuti
     * @param etaMinima età minima consigliata per la visione
     */
    public Film(String titolo, String genere, String regista, int anno, int durata, int etaMinima) {
        this.titolo = titolo;
        this.genere = genere;
        this.regista = regista;
        this.anno = anno;
        this.durata = durata;
        this.etaMinima = etaMinima;
    }

    /**
     * Restituisce il titolo del film.
     *
     * @return titolo del film
     */
    public String getTitolo() {
        return titolo;
    }

    /**
     * Imposta il titolo del film.
     *
     * @param titolo nuovo titolo del film
     */
    public void setTitolo(String titolo) {
        this.titolo = titolo;
    }

    /**
     * Restituisce il genere cinematografico del film.
     *
     * @return genere del film
     */
    public String getGenere() {
        return genere;
    }

    /**
     * Imposta il genere cinematografico del film.
     *
     * @param genere nuovo genere del film
     */
    public void setGenere(String genere) {
        this.genere = genere;
    }

    /**
     * Restituisce il regista del film.
     *
     * @return nome del regista
     */
    public String getRegista() {
        return regista;
    }

    /**
     * Imposta il regista del film.
     *
     * @param regista nuovo regista del film
     */
    public void setRegista(String regista) {
        this.regista = regista;
    }

    /**
     * Restituisce l'anno di uscita del film.
     *
     * @return anno di uscita del film
     */
    public int getAnno() {
        return anno;
    }

    /**
     * Imposta l'anno di uscita del film.
     *
     * @param anno nuovo anno di uscita del film
     */
    public void setAnno(int anno) {
        this.anno = anno;
    }

    /**
     * Restituisce la durata del film.
     *
     * @return durata del film espressa in minuti
     */
    public int getDurata() {
        return durata;
    }

    /**
     * Imposta la durata del film.
     *
     * @param durata nuova durata del film espressa in minuti
     */
    public void setDurata(int durata) {
        this.durata = durata;
    }

    /**
     * Restituisce l'età minima consigliata per la visione del film.
     *
     * @return età minima consigliata
     */
    public int getEtaMinima() {
        return etaMinima;
    }

    /**
     * Imposta l'età minima consigliata per la visione del film.
     *
     * @param etaMinima nuova età minima consigliata
     */
    public void setEtaMinima(int etaMinima) {
        this.etaMinima = etaMinima;
    }

    /**
     * Restituisce una rappresentazione testuale del film
     * contenente tutte le sue informazioni.
     *
     * @return stringa contenente gli attributi del film
     */
    @Override
    public String toString() {
        return "model.Film: " +
                "titolo= '" + titolo + '\'' +
                ", genere= '" + genere + '\'' +
                ", regista= '" + regista + '\'' +
                ", anno= " + anno +
                ", durata (minuti)= " + durata +
                ", età minima richiesta= " + etaMinima;
    }
}