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
        this(aula, docente, tipo, denominazione, fascia, null, null);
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
        if (aula == null) {
            throw new DatiNonValidiException("Aula", "Scegli l'aula da prenotare");
        }
        if (docente == null) {
            throw new DatiNonValidiException("Docente", "Scegli il docente responsabile");
        }
        if (tipo == null) {
            throw new DatiNonValidiException("Tipo", "Scegli il tipo di attività");
        }
        String denominazioneValida = Testi.obbligatorio(denominazione, "Denominazione",
                "La denominazione dell'attività non può essere vuota");
        if (fascia == null) {
            throw new DatiNonValidiException("Data", "La data è obbligatoria");
        }
        // identificativo e data di termine vanno sempre insieme (ED4)
        if ((idSerie == null) != (fineSerie == null)) {
            throw new DatiNonValidiException("Ripeti fino al",
                    "Una prenotazione ricorrente deve avere sia la serie sia la data di termine");
        }
        if (fineSerie != null && fineSerie.isBefore(fascia.getData())) {
            throw new DatiNonValidiException("Ripeti fino al",
                    "La data di termine non può precedere la data della prima occorrenza");
        }
        this.aula = aula;
        this.docente = docente;
        this.tipo = tipo;
        this.denominazione = denominazioneValida;
        this.fascia = fascia;
        this.idSerie = idSerie;
        this.fineSerie = fineSerie;
    }

    /**
     * @brief Restituisce l'aula prenotata.
     * @return L'aula, con i suoi dati attuali (FI1.12).
     */
    public Aula getAula() {
        return aula;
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
        return docente;
    }

    /**
     * @brief Restituisce il tipo di attività.
     * @return Il tipo di attività.
     */
    public TipoAttivita getTipo() {
        return tipo;
    }

    /**
     * @brief Restituisce la denominazione dell'attività.
     * @return La denominazione, non vuota.
     */
    public String getDenominazione() {
        return denominazione;
    }

    /**
     * @brief Restituisce la fascia oraria della prenotazione.
     * @return Data, ora di inizio e ora di fine.
     */
    public FasciaOraria getFascia() {
        return fascia;
    }

    /**
     * @brief Restituisce l'identificativo della serie.
     * @return L'identificativo della serie, oppure null per una prenotazione singola.
     */
    public String getIdSerie() {
        return idSerie;
    }

    /**
     * @brief Restituisce la data di termine della serie.
     * @return La data di termine, oppure null per una prenotazione singola.
     */
    public LocalDate getFineSerie() {
        return fineSerie;
    }

    /**
     * @brief Restituisce i dati del docente da mostrare (A7).
     * @return I dati storici, se sono stati conservati, altrimenti il docente
     *         responsabile con i suoi dati attuali.
     */
    public Docente getDatiDocente() {
        return datiDocenteStorici != null ? datiDocenteStorici : docente;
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
        // la prima copia è quella giusta: le successive modifiche non devono cambiarla
        if (datiDocenteStorici == null) {
            datiDocenteStorici = docente.copia();
        }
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
        this.datiDocenteStorici = datiStorici;
    }

    /**
     * @brief Dice se la prenotazione appartiene a una serie ricorrente (IU8).
     * @return true se idSerie non è null, false altrimenti.
     */
    public boolean isRicorrente() {
        return idSerie != null;
    }

    /**
     * @brief Dice se la prenotazione appartiene alla serie indicata.
     * @param[in] idSerie Identificativo della serie.
     * @return true se la prenotazione è un'occorrenza di quella serie, false
     *         altrimenti (anche per le prenotazioni singole).
     */
    public boolean appartieneAllaSerie(String idSerie) {
        return this.idSerie != null && this.idSerie.equals(idSerie);
    }

    /**
     * @brief Dice se la prenotazione è futura, cioè inizia dopo l'istante indicato (A9).
     * @param[in] adesso L'istante di riferimento.
     * @return true se l'inizio della fascia è successivo ad adesso, false altrimenti.
     * @pre adesso non è null.
     */
    public boolean isFutura(LocalDateTime adesso) {
        // una prenotazione che inizia proprio adesso non è futura (A9)
        return fascia.getInizioCompleto().isAfter(adesso);
    }

    /**
     * @brief Dice se la prenotazione è conclusa rispetto all'istante indicato.
     * @param[in] adesso L'istante di riferimento.
     * @return true se la fine della fascia non è successiva ad adesso, false altrimenti.
     * @pre adesso non è null.
     */
    public boolean isConclusa(LocalDateTime adesso) {
        return !fascia.getFineCompleta().isAfter(adesso);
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
        // aula e docente si confrontano per identità: sono gli stessi oggetti dei registri
        boolean stessaRisorsa = aula == altra.aula || docente == altra.docente;
        return stessaRisorsa && fascia.siSovrapponeA(altra.fascia);
    }

    /**
     * @brief Restituisce un riassunto leggibile, usato nei messaggi di conflitto (IU4).
     * @return Una stringa con data, orario, aula, docente e attività, nell'ordine
     *         usato anche da Dialoghi.mostraPrenotazioni.
     */
    @Override
    public String toString() {
        Docente dati = getDatiDocente();
        return fascia + ", " + aula + ", " + dati.getCognome() + " " + dati.getNome() + ", " + denominazione;
    }
}
