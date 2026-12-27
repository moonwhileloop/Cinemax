package model;

import java.util.Objects;

/**
 * Rappresenta un posto numerato all'interno della sala cinematografica.
 *
 * La sala è composta da 10 file (A-J), ciascuna con 20 posti.
 */
public class Posto {

    private static final String FILE_VALIDE = "ABCDEFGHIJ";
    private static final int POSTI_PER_FILA = 20;

    private final String fila;
    private final int numero;

    /**
     * Crea un posto verificando che fila e numero siano validi.
     *
     * @param fila lettera della fila (A-J)
     * @param numero numero del posto (1-20)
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

    public String getFila() {
        return fila;
    }

    public int getNumero() {
        return numero;
    }

    /**
     * Restituisce il codice identificativo del posto.
     *
     * @return codice del posto, ad esempio A4
     */
    @Override
    public String toString() {
        return fila + numero;
    }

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

    @Override
    public int hashCode() {
        return Objects.hash(fila, numero);
    }
}
