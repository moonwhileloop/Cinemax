package model;

/**
 * Rappresenta la sala cinematografica e la disposizione dei suoi posti.
 *
 * <p>La sala è composta da 10 file, identificate dalle lettere A-J,
 * ciascuna contenente 20 posti, per un totale di 200 posti.
 * </p>
 */
public class Sala {

    private static final int NUMERO_FILE = 10;
    private static final int POSTI_PER_FILA = 20;
    private static final String FILE = "ABCDEFGHIJ";

    private final Posto[][] posti;

    /**
     * Crea la sala cinematografica e inizializza tutti i posti
     * associando a ciascuno una fila e un numero identificativo.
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
     * Restituisce il posto situato agli indici specificati.
     *
     * @param indiceFila indice della fila (da 0 a 9)
     * @param indicePosto indice del posto all'interno della fila (da 0 a 19)
     * @return il posto corrispondente agli indici indicati
     * @throws IndexOutOfBoundsException se uno degli indici non rientra
     *         nei limiti della sala
     */
    public Posto getPosto(int indiceFila, int indicePosto) {

        if (indiceFila < 0 || indiceFila >= NUMERO_FILE
                || indicePosto < 0 || indicePosto >= POSTI_PER_FILA) {
            throw new IndexOutOfBoundsException("Posizione non valida.");
        }

        return posti[indiceFila][indicePosto];
    }

    /**
     * Cerca un posto nella sala utilizzando il suo codice identificativo.
     *
     * <p>Il codice è composto dalla lettera della fila e dal numero
     * del posto, ad esempio A4.
     * </p>
     *
     * @param codice codice identificativo del posto
     * @return il posto corrispondente al codice indicato oppure null
     *         se il codice è nullo, vuoto o non identifica un posto valido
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
     * Restituisce il numero complessivo di posti disponibili nella struttura
     * della sala, indipendentemente dalle eventuali prenotazioni.
     *
     * @return numero totale di posti della sala
     */
    public int getNumeroPosti() {
        return NUMERO_FILE * POSTI_PER_FILA;
    }
}