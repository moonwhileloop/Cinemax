
package model;

/**
 * Rappresenta la sala cinematografica e la disposizione dei suoi posti.
 *
 * La sala è composta da 10 file (A-J), ciascuna con 20 posti,
 * per un totale di 200 posti.
 */
public class Sala {

    private static final int NUMERO_FILE = 10;
    private static final int POSTI_PER_FILA = 20;
    private static final String FILE = "ABCDEFGHIJ";

    private final Posto[][] posti;

    /**
     * Crea la sala e inizializza tutti i suoi posti.
     */
    public Sala() {

        posti = new Posto[NUMERO_FILE][POSTI_PER_FILA];

        for (int i = 0; i < NUMERO_FILE; i++) {

            String fila = String.valueOf(FILE.charAt(i));

            for (int j = 0; j < POSTI_PER_FILA; j++) {

                posti[i][j] = new Posto(fila, j + 1);
            }
        }
    }

    /**
     * Restituisce il posto corrispondente alla posizione indicata.
     *
     * @param indiceFila indice della fila (0-9)
     * @param indicePosto indice del posto (0-19)
     * @return il posto corrispondente
     * @throws IndexOutOfBoundsException se gli indici non sono validi
     */
    public Posto getPosto(int indiceFila, int indicePosto) {

        if (indiceFila < 0 || indiceFila >= NUMERO_FILE
                || indicePosto < 0 || indicePosto >= POSTI_PER_FILA) {
            throw new IndexOutOfBoundsException("Posizione non valida.");
        }

        return posti[indiceFila][indicePosto];
    }

    /**
     * Cerca un posto tramite il suo codice identificativo.
     *
     * @param codice codice del posto, ad esempio A4
     * @return il posto corrispondente oppure null se non esiste
     */
    public Posto cercaPosto(String codice) {

        if (codice == null || codice.isBlank()) {
            return null;
        }

        codice = codice.trim().toUpperCase();

        char fila = codice.charAt(0);

        int indiceFila = FILE.indexOf(fila);

        if (indiceFila == -1) {
            return null;
        }

        try {

            int numeroPosto = Integer.parseInt(codice.substring(1));

            if (numeroPosto < 1 || numeroPosto > POSTI_PER_FILA) {
                return null;
            }

            return posti[indiceFila][numeroPosto - 1];

        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Restituisce il numero totale di posti della sala.
     *
     * @return numero totale di posti
     */
    public int getNumeroPosti() {
        return NUMERO_FILE * POSTI_PER_FILA;
    }
}