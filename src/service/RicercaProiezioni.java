
package service;

import model.Proiezioni;
import repository.RepoProiezioni;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class RicercaProiezioni {

    private final RepoProiezioni repoProiezioni;

    /**
     * Inizializza il servizio di ricerca delle proiezioni.
     *
     * @param repoProiezioni repository delle proiezioni
     */
    public RicercaProiezioni(RepoProiezioni repoProiezioni) {
        this.repoProiezioni = repoProiezioni;
    }

    /**
     * Cerca le proiezioni future in base ai criteri specificati.
     * Tutti i criteri sono opzionali e possono essere combinati.
     *
     * @param titolo parola chiave da cercare nel titolo del film
     * @param genere genere del film
     * @param dataInizio data iniziale dell'intervallo
     * @param dataFine data finale dell'intervallo
     * @param prezzoMinimo prezzo minimo del biglietto
     * @param prezzoMassimo prezzo massimo del biglietto
     * @return lista delle proiezioni che soddisfano i criteri,
     *         ordinata cronologicamente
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
