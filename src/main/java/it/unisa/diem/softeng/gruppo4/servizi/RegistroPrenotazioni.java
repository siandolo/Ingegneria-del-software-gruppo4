package it.unisa.diem.softeng.gruppo4.servizi;

import it.unisa.diem.softeng.gruppo4.modello.Aula;
import it.unisa.diem.softeng.gruppo4.modello.Docente;
import it.unisa.diem.softeng.gruppo4.modello.FasciaOraria;
import it.unisa.diem.softeng.gruppo4.modello.Prenotazione;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @brief Elenco in memoria delle prenotazioni.
 *
 * Controlla che le nuove prenotazioni non si sovrappongano a quelle esistenti
 * per la stessa aula o per lo stesso docente e offre gli elenchi ordinati per
 * data e ora. Non conosce l'orologio: le regole sul tempo stanno in Segreteria.
 *
 * @invariant Nessuna coppia di prenotazioni dell'elenco è in conflitto
 *            secondo Prenotazione.confliggeCon (FI3.7, FI3.8).
 */
public class RegistroPrenotazioni {

    private final List<Prenotazione> prenotazioni = new ArrayList<>();

    /**
     * @brief Aggiunge un insieme di prenotazioni, tutte o nessuna (FI3.9, A5).
     *
     * Per una prenotazione singola la lista contiene un solo elemento, per una
     * serie tutte le occorrenze.
     *
     * @param[in] nuove Le prenotazioni da aggiungere.
     * @throws SovrapposizioneException Se anche una sola prenotazione confligge con
     *         una prenotazione esistente; l'eccezione contiene tutti i conflitti trovati.
     * @pre nuove non è null e le sue prenotazioni non sono in conflitto tra loro.
     * @post Se l'eccezione viene lanciata l'elenco non è modificato; altrimenti
     *       contiene tutte le nuove prenotazioni.
     */
    public void aggiungi(List<Prenotazione> nuove) throws SovrapposizioneException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Trova le prenotazioni esistenti in conflitto con una nuova (FI3.7, FI3.8).
     * @param[in] nuova La prenotazione da controllare.
     * @return Le prenotazioni in conflitto, ordinate per fascia; lista vuota se non ce ne sono.
     * @pre nuova non è null.
     */
    public List<Prenotazione> trovaConflitti(Prenotazione nuova) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Dice se un'aula non ha prenotazioni sovrapposte a una fascia (FI3.1).
     * @param[in] aula L'aula da controllare.
     * @param[in] fascia La fascia oraria richiesta.
     * @return true se nessuna prenotazione dell'aula si sovrappone alla fascia, false altrimenti.
     * @pre aula e fascia non sono null.
     */
    public boolean isAulaLibera(Aula aula, FasciaOraria fascia) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rimuove una prenotazione.
     * @param[in] p La prenotazione da rimuovere.
     * @post p non è più presente nell'elenco; le altre occorrenze della sua serie restano (FI3.13).
     */
    public void rimuovi(Prenotazione p) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rimuove più prenotazioni in un colpo solo.
     * @param[in] prenotazioni Le prenotazioni da rimuovere.
     * @post Nessuna delle prenotazioni indicate è più presente nell'elenco.
     */
    public void rimuoviTutte(Collection<Prenotazione> prenotazioni) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce tutte le prenotazioni (FI3.10).
     * @return Una nuova lista con tutte le prenotazioni, ordinate per data e ora di inizio.
     */
    public List<Prenotazione> getPrenotazioni() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce le prenotazioni di un'aula (FI3.11).
     * @param[in] aula L'aula scelta.
     * @return Le prenotazioni dell'aula, ordinate per data e ora di inizio.
     */
    public List<Prenotazione> perAula(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce le prenotazioni di cui un docente è responsabile (FI3.12).
     * @param[in] docente Il docente scelto.
     * @return Le prenotazioni del docente, ordinate per data e ora di inizio.
     */
    public List<Prenotazione> perDocente(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce tutte le occorrenze di una serie ricorrente.
     * @param[in] idSerie Identificativo della serie.
     * @return Le occorrenze presenti, ordinate per data; lista vuota se non ce ne sono.
     */
    public List<Prenotazione> occorrenzeDellaSerie(String idSerie) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Sostituisce il contenuto dell'elenco al caricamento dell'archivio.
     *
     * Le prenotazioni arrivano già costruite, quindi le loro invarianti sono state
     * verificate. Qui si controlla che non ci siano conflitti tra loro: si
     * ordinano per aula e fascia e poi per docente e fascia, e si confrontano solo
     * prenotazioni vicine nell'ordine, quindi il costo è O(n log n) anche con le
     * dimensioni di A14 (NF2).
     *
     * @param[in] prenotazioni Le prenotazioni lette dall'archivio.
     * @throws SovrapposizioneException Se due prenotazioni sono in conflitto
     *         secondo Prenotazione.confliggeCon; l'eccezione le contiene.
     * @pre prenotazioni non è null.
     * @post Se l'eccezione viene lanciata l'elenco non è modificato; altrimenti
     *       contiene esattamente le prenotazioni indicate.
     */
    public void ripristina(List<Prenotazione> prenotazioni) throws SovrapposizioneException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
