package model;

import java.util.Objects;

/**
 * Rappresenta un posto numerato all'interno della sala cinematografica.
 *
 * <p>La sala è composta da 10 file, identificate dalle lettere
 * da A a J ciascuna contenente 20 posti numerati da 1 a 20.</p>
 *
 * <p>Ogni posto è identificato univocamente dalla combinazione
 * della fila e del numero.</p>
 */
public class Posto {

    private static final String FILE_VALIDE = "ABCDEFGHIJ";
    private static final int POSTI_PER_FILA = 20;

    private final String fila;
    private final int numero;

    /**
     * Crea un nuovo posto verificando la validità della fila
     * e del numero assegnato.
     *
     * @param fila lettera della fila (da A a J)
     * @param numero numero del posto (da 1 a 20)
     * @throws IllegalArgumentException se la fila o il numero
     *         del posto non sono validi
     */
    public Posto(String fila, int numero) {

        if (fila == null || fila.length() != 1
                || !FILE_VALIDE.contains(fila.toUpperCase())) {
            throw new IllegalArgumentException("Fila non valida.");
        }

        if (numero < 1 || numero > POSTI_PER_FILA) {
            throw new IllegalArgumentException("Numero del posto non valido.");
        }

        this.fila = fila.toUpperCase();
        this.numero = numero;
    }

    /**
     * Restituisce la lettera della fila.
     *
     * @return lettera della fila
     */
    public String getFila() {
        return fila;
    }

    /**
     * Restituisce il numero del posto.
     *
     * @return numero del posto
     */
    public int getNumero() {
        return numero;
    }

    /**
     * Restituisce il codice identificativo del posto,
     * composto dalla lettera della fila e dal numero.
     *
     * @return codice del posto, ad esempio A4
     */
    @Override
    public String toString() {
        return fila + numero;
    }

    /**
     * Verifica se un altro oggetto rappresenta lo stesso posto.
     *
     * <p>Due posti sono considerati uguali se hanno la stessa
     * fila e lo stesso numero.</p>
     *
     * @param obj oggetto da confrontare
     * @return {@code true} se l'oggetto rappresenta lo stesso posto,
     *         {@code false} altrimenti
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Posto altro)) {
            return false;
        }

        return numero == altro.numero
                && fila.equals(altro.fila);
    }

    /**
     * Restituisce il codice hash del posto, calcolato
     * utilizzando la fila e il numero.
     *
     * @return codice hash del posto
     */
    @Override
    public int hashCode() {
        return Objects.hash(fila, numero);
    }
}