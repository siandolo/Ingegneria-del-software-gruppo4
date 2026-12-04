package it.unisa.diem.softeng.gruppo4.servizi;

import it.unisa.diem.softeng.gruppo4.modello.Prenotazione;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @brief Segnala che una prenotazione, o una serie, si sovrappone a prenotazioni già presenti.
 *
 * Contiene le prenotazioni in archivio che causano il conflitto, così
 * l'interfaccia può mostrarle con aula, docente, data e fascia oraria (FI3.7–FI3.9, IU4).
 */
public class SovrapposizioneException extends Exception {

    private static final long serialVersionUID = 1L;

    // prenotazioni già in archivio in conflitto, ordinate per data;
    // transient perché Prenotazione non è serializzabile e l'eccezione non viene mai salvata
    private final transient List<Prenotazione> conflitti;

    /**
     * @brief Crea l'eccezione con l'elenco delle prenotazioni in conflitto.
     * @param[in] conflitti Prenotazioni già presenti in archivio che si sovrappongono,
     *            ordinate per data; per una serie le loro date sono le date in conflitto.
     * @post getConflitti() restituisce una copia non modificabile di conflitti.
     */
    public SovrapposizioneException(List<Prenotazione> conflitti) {
        super("La prenotazione si sovrappone a prenotazioni già presenti");
        this.conflitti = Collections.unmodifiableList(new ArrayList<>(conflitti));
    }

    /**
     * @brief Restituisce le prenotazioni in conflitto.
     * @return Elenco non modificabile delle prenotazioni in conflitto, ordinate per data.
     */
    public List<Prenotazione> getConflitti() {
        return conflitti;
    }
}
