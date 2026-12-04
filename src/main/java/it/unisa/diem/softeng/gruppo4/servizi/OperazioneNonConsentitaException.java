package it.unisa.diem.softeng.gruppo4.servizi;

import it.unisa.diem.softeng.gruppo4.modello.Prenotazione;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @brief Segnala che un'aula o un docente non si possono cancellare perché hanno prenotazioni future.
 *
 * Contiene le prenotazioni future che impediscono la cancellazione, così
 * l'impiegato sa quali cancellare prima (A8, FI1.6, FI2.6).
 */
public class OperazioneNonConsentitaException extends Exception {

    private static final long serialVersionUID = 1L;

    // prenotazioni future che bloccano l'operazione;
    // transient perché Prenotazione non è serializzabile e l'eccezione non viene mai salvata
    private final transient List<Prenotazione> prenotazioniFuture;

    /**
     * @brief Crea l'eccezione con un messaggio e le prenotazioni future che bloccano l'operazione.
     * @param[in] messaggio Spiegazione da mostrare all'impiegato.
     * @param[in] prenotazioniFuture Prenotazioni future che impediscono l'operazione.
     * @post getPrenotazioniFuture() restituisce una copia non modificabile di prenotazioniFuture.
     */
    public OperazioneNonConsentitaException(String messaggio, List<Prenotazione> prenotazioniFuture) {
        super(messaggio);
        this.prenotazioniFuture = Collections.unmodifiableList(new ArrayList<>(prenotazioniFuture));
    }

    /**
     * @brief Restituisce le prenotazioni future che impediscono l'operazione.
     * @return Elenco non modificabile delle prenotazioni future.
     */
    public List<Prenotazione> getPrenotazioniFuture() {
        return prenotazioniFuture;
    }
}
