package it.unisa.diem.softeng.gruppo4.modello;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @brief Prenotazione di un'aula per un'attività in una fascia oraria.
 *
 * Può essere singola oppure un'occorrenza di una serie settimanale (ED3, ED4,
 * A5). Aula, docente, tipo, denominazione e fascia non si modificano (A6).
 * Se il docente viene modificato, le prenotazioni non future conservano una
 * copia dei suoi dati di allora (datiDocenteStorici, A7).
 *
 * @invariant aula, docente, tipo e fascia non sono nulli; la denominazione non è vuota.
 * @invariant idSerie e fineSerie sono entrambi nulli (prenotazione singola) o
 *            entrambi presenti (occorrenza di una serie).
 * @invariant Se presente, fineSerie non precede la data della fascia.
 */
public class Prenotazione {

    private final Aula aula;
    // docente responsabile, sempre quello presente nell'elenco dei docenti
    private final Docente docente;
    // copia dei dati del docente fatta alla prima modifica del docente dopo
    // l'inizio della prenotazione; null finché non serve (A7)
    private Docente datiDocenteStorici;
    private final TipoAttivita tipo;
    private final String denominazione;
    private final FasciaOraria fascia;
    // null per le prenotazioni singole
    private final String idSerie;
    // null per le prenotazioni singole
    private final LocalDate fineSerie;

    /**
     * @brief Crea una prenotazione singola (FI3.2).
     * @param[in] aula Aula prenotata.
     * @param[in] docente Docente responsabile, preso dall'elenco dei docenti.
     * @param[in] tipo Tipo di attività.
     * @param[in] denominazione Denominazione dell'attività.
     * @param[in] fascia Data e orario della prenotazione.
     * @throws DatiNonValidiException Se aula, docente, tipo o fascia sono nulli
     *         (campi "Aula", "Docente", "Tipo", "Data") o se la denominazione è
     *         nulla o vuota (campo "Denominazione") (FI3.4).
     * @post isRicorrente() restituisce false.
     */
    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipo, String denominazione,
                        FasciaOraria fascia) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Crea un'occorrenza di una prenotazione ricorrente (FI3.3, ED4).
     * @param[in] aula Aula prenotata.
     * @param[in] docente Docente responsabile, preso dall'elenco dei docenti.
     * @param[in] tipo Tipo di attività.
     * @param[in] denominazione Denominazione dell'attività.
     * @param[in] fascia Data e orario di questa occorrenza.
     * @param[in] idSerie Identificativo comune a tutte le occorrenze della serie.
     * @param[in] fineSerie Data di termine della serie, compresa.
     * @throws DatiNonValidiException Se un campo obbligatorio è nullo o vuoto, se
     *         solo uno tra idSerie e fineSerie è presente o se fineSerie precede
     *         la data della fascia (campo "Ripeti fino al").
     * @post isRicorrente() restituisce true se idSerie non è null.
     */
    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipo, String denominazione,
                        FasciaOraria fascia, String idSerie, LocalDate fineSerie) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'aula prenotata.
     * @return L'aula, con i suoi dati attuali (FI1.12).
     */
    public Aula getAula() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il docente responsabile presente nell'elenco dei docenti.
     *
     * Si usa per i filtri e per i controlli di sovrapposizione; per mostrare i
     * dati del docente si usa getDatiDocente().
     *
     * @return Il docente responsabile.
     */
    public Docente getDocente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il tipo di attività.
     * @return Il tipo di attività.
     */
    public TipoAttivita getTipo() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la denominazione dell'attività.
     * @return La denominazione, non vuota.
     */
    public String getDenominazione() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la fascia oraria della prenotazione.
     * @return Data, ora di inizio e ora di fine.
     */
    public FasciaOraria getFascia() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'identificativo della serie.
     * @return L'identificativo della serie, oppure null per una prenotazione singola.
     */
    public String getIdSerie() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la data di termine della serie.
     * @return La data di termine, oppure null per una prenotazione singola.
     */
    public LocalDate getFineSerie() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce i dati del docente da mostrare (A7).
     * @return I dati storici, se sono stati conservati, altrimenti il docente
     *         responsabile con i suoi dati attuali.
     */
    public Docente getDatiDocente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Conserva una copia dei dati attuali del docente come dati storici (A7).
     *
     * Va chiamato sulle prenotazioni non future di un docente prima di
     * modificarne i dati. Se i dati storici ci sono già non fa nulla.
     *
     * @post getDatiDocente() restituisce dati che non cambiano più con le
     *       modifiche successive al docente.
     */
    public void congelaDatiDocente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Imposta i dati storici del docente letti dall'archivio.
     *
     * Si usa solo durante il caricamento dell'archivio.
     *
     * @param[in] datiStorici Copia dei dati del docente da conservare.
     * @pre datiStorici non è null.
     * @post getDatiDocente() restituisce datiStorici.
     */
    public void ripristinaDatiDocenteStorici(Docente datiStorici) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Dice se la prenotazione appartiene a una serie ricorrente (IU8).
     * @return true se idSerie non è null, false altrimenti.
     */
    public boolean isRicorrente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Dice se la prenotazione appartiene alla serie indicata.
     * @param[in] idSerie Identificativo della serie.
     * @return true se la prenotazione è un'occorrenza di quella serie, false
     *         altrimenti (anche per le prenotazioni singole).
     */
    public boolean appartieneAllaSerie(String idSerie) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Dice se la prenotazione è futura, cioè inizia dopo l'istante indicato (A9).
     * @param[in] adesso L'istante di riferimento.
     * @return true se l'inizio della fascia è successivo ad adesso, false altrimenti.
     * @pre adesso non è null.
     */
    public boolean isFutura(LocalDateTime adesso) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Dice se la prenotazione è conclusa rispetto all'istante indicato.
     * @param[in] adesso L'istante di riferimento.
     * @return true se la fine della fascia non è successiva ad adesso, false altrimenti.
     * @pre adesso non è null.
     */
    public boolean isConclusa(LocalDateTime adesso) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Dice se questa prenotazione è in conflitto con un'altra (FI3.7, FI3.8).
     *
     * C'è conflitto se le fasce si sovrappongono e le due prenotazioni hanno la
     * stessa aula oppure lo stesso docente responsabile (confronto per identità
     * degli oggetti).
     *
     * @param[in] altra La prenotazione da confrontare.
     * @return true se le due prenotazioni non possono coesistere, false altrimenti.
     * @pre altra non è null.
     */
    public boolean confliggeCon(Prenotazione altra) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce un riassunto leggibile, usato nei messaggi di conflitto (IU4).
     * @return Una stringa con data, orario, aula, docente e attività, nell'ordine
     *         usato anche da Dialoghi.mostraPrenotazioni.
     */
    @Override
    public String toString() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
