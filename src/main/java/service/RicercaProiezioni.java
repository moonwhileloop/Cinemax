
package service;

import model.Proiezioni;
import repository.RepoProiezioni;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Gestisce la ricerca delle proiezioni disponibili in base a criteri specifici.
 * <p>
 * Permette di filtrare le proiezioni future utilizzando criteri testuali,
 * intervalli di date e fasce di prezzo, anche combinandoli tra loro.
 * </p>
 */
public class RicercaProiezioni {

    private final RepoProiezioni repoProiezioni;

    /**
     * Inizializza il servizio di ricerca delle proiezioni.
     *
     * @param repoProiezioni repository utilizzata per recuperare le proiezioni
     */
    public RicercaProiezioni(RepoProiezioni repoProiezioni) {
        this.repoProiezioni = repoProiezioni;
    }

    /**
     * Cerca le proiezioni future che soddisfano i criteri specificati.
     * <p>
     * Tutti i criteri sono opzionali e possono essere combinati:
     * il titolo viene cercato tramite corrispondenza parziale senza distinzione
     * tra maiuscole e minuscole, mentre il genere viene confrontato
     * esattamente senza distinzione tra maiuscole e minuscole.
     * <p>
     * Gli intervalli di date e di prezzo includono entrambi gli estremi.
     * Le proiezioni già iniziate o passate vengono escluse dai risultati.
     * <p>
     * I risultati vengono ordinati cronologicamente dalla proiezione
     * più vicina a quella più lontana.
     *
     * @param titolo parola chiave da cercare nel titolo del film
     * @param genere genere del film da ricercare
     * @param dataInizio data iniziale dell'intervallo di ricerca, inclusa;
     *                   null per non impostare un limite iniziale
     * @param dataFine data finale dell'intervallo di ricerca, inclusa;
     *                 null per non impostare un limite finale
     * @param prezzoMinimo prezzo minimo del biglietto, incluso;
     *                     null per non impostare un limite minimo
     * @param prezzoMassimo prezzo massimo del biglietto, incluso;
     *                      null per non impostare un limite massimo
     * @return lista delle proiezioni che soddisfano i criteri,
     *         ordinata cronologicamente
     * @throws IllegalArgumentException se l'intervallo di date non è valido,
     *         se uno dei prezzi non è valido o negativo,
     *         oppure se il prezzo minimo supera quello massimo
     */
    public List<Proiezioni> cercaProiezioni(
            String titolo,
            String genere,
            LocalDate dataInizio,
            LocalDate dataFine,
            Double prezzoMinimo,
            Double prezzoMassimo) {

        // Verifica la correttezza dell'intervallo di date.
        if (dataInizio != null && dataFine != null
                && dataInizio.isAfter(dataFine)) {
            throw new IllegalArgumentException(
                    "La data iniziale non può essere successiva alla data finale."
            );
        }

        // Verifica che i prezzi siano validi.
        if (prezzoMinimo != null
                && (!Double.isFinite(prezzoMinimo) || prezzoMinimo < 0)) {
            throw new IllegalArgumentException(
                    "Il prezzo minimo deve essere un numero valido e non negativo."
            );
        }

        if (prezzoMassimo != null
                && (!Double.isFinite(prezzoMassimo) || prezzoMassimo < 0)) {
            throw new IllegalArgumentException(
                    "Il prezzo massimo deve essere un numero valido e non negativo."
            );
        }

        if (prezzoMinimo != null && prezzoMassimo != null
                && prezzoMinimo > prezzoMassimo) {
            throw new IllegalArgumentException(
                    "Il prezzo minimo non può essere superiore al prezzo massimo."
            );
        }

        List<Proiezioni> risultati = new ArrayList<>();

        LocalDateTime adesso = LocalDateTime.now();

        // Normalizza i criteri testuali.
        String titoloRicerca = titolo == null
                ? null
                : titolo.trim().toLowerCase(Locale.ROOT);

        String genereRicerca = genere == null
                ? null
                : genere.trim();

        for (Proiezioni proiezione : repoProiezioni.getProiezioni()) {

            // Esclude le proiezioni già iniziate o passate.
            if (!proiezione.getDataEoraInizio().isAfter(adesso)) {
                continue;
            }

            // Filtro per titolo.
            if (titoloRicerca != null && !titoloRicerca.isBlank()) {

                String titoloFilm = proiezione.getFilm()
                        .getTitolo()
                        .toLowerCase(Locale.ROOT);

                if (!titoloFilm.contains(titoloRicerca)) {
                    continue;
                }
            }

            // Filtro per genere.
            if (genereRicerca != null && !genereRicerca.isBlank()) {

                if (!proiezione.getFilm().getGenere()
                        .equalsIgnoreCase(genereRicerca)) {
                    continue;
                }
            }

            LocalDate dataProiezione =
                    proiezione.getDataEoraInizio().toLocalDate();

            // Filtro per data iniziale.
            if (dataInizio != null
                    && dataProiezione.isBefore(dataInizio)) {
                continue;
            }

            // Filtro per data finale.
            if (dataFine != null
                    && dataProiezione.isAfter(dataFine)) {
                continue;
            }

            double prezzo = proiezione.getCostoBiglietto();

            // Filtro per prezzo minimo.
            if (prezzoMinimo != null && prezzo < prezzoMinimo) {
                continue;
            }

            // Filtro per prezzo massimo.
            if (prezzoMassimo != null && prezzo > prezzoMassimo) {
                continue;
            }

            risultati.add(proiezione);
        }

        // Ordina i risultati dalla proiezione più vicina alla più lontana.
        risultati.sort(
                Comparator.comparing(Proiezioni::getDataEoraInizio)
        );

        return risultati;
    }
}
