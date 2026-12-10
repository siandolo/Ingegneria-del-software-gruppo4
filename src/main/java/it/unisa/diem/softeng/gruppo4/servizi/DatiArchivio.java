package it.unisa.diem.softeng.gruppo4.servizi;

import it.unisa.diem.softeng.gruppo4.modello.Aula;
import it.unisa.diem.softeng.gruppo4.modello.Docente;
import it.unisa.diem.softeng.gruppo4.modello.Prenotazione;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @brief Contenuto completo dell'archivio: aule, docenti e prenotazioni.
 *
 * È l'unico dato scambiato tra Segreteria e Archivio, nei due sensi. È
 * immutabile: le liste vengono copiate alla creazione e restituite non
 * modificabili.
 *
 * @invariant Le tre liste non sono nulle e non cambiano dopo la creazione.
 */
public final class DatiArchivio {

    private final List<Aula> aule;
    private final List<Docente> docenti;
    private final List<Prenotazione> prenotazioni;

    /**
     * @brief Crea il contenitore copiando le tre liste.
     * @param[in] aule Aule dell'archivio.
     * @param[in] docenti Docenti dell'archivio.
     * @param[in] prenotazioni Prenotazioni dell'archivio, che fanno riferimento
     *            ad aule e docenti delle liste precedenti.
     * @pre Le tre liste non sono null.
     * @post Le modifiche successive alle liste passate non cambiano il contenitore.
     */
    public DatiArchivio(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) {
        // copie difensive: chi ha passato le liste non può più cambiare il contenitore
        this.aule = Collections.unmodifiableList(new ArrayList<>(aule));
        this.docenti = Collections.unmodifiableList(new ArrayList<>(docenti));
        this.prenotazioni = Collections.unmodifiableList(new ArrayList<>(prenotazioni));
    }

    /**
     * @brief Restituisce le aule.
     * @return Elenco non modificabile delle aule.
     */
    public List<Aula> getAule() {
        return aule;
    }

    /**
     * @brief Restituisce i docenti.
     * @return Elenco non modificabile dei docenti.
     */
    public List<Docente> getDocenti() {
        return docenti;
    }

    /**
     * @brief Restituisce le prenotazioni.
     * @return Elenco non modificabile delle prenotazioni.
     */
    public List<Prenotazione> getPrenotazioni() {
        return prenotazioni;
    }

    /**
     * @brief Crea un archivio senza dati, usato al primo avvio (FI4.3).
     * @return Un contenitore con tre liste vuote.
     */
    public static DatiArchivio vuoto() {
        return new DatiArchivio(Collections.<Aula>emptyList(), Collections.<Docente>emptyList(),
                Collections.<Prenotazione>emptyList());
    }
}
