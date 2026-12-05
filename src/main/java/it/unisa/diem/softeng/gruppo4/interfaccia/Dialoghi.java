package it.unisa.diem.softeng.gruppo4.interfaccia;

import it.unisa.diem.softeng.gruppo4.modello.DatiNonValidiException;
import it.unisa.diem.softeng.gruppo4.modello.Prenotazione;
import java.util.List;

/**
 * @brief Finestre di avviso e di conferma usate da tutte le schermate.
 *
 * Raccoglie in un solo punto la creazione degli Alert di JavaFX, così i
 * messaggi hanno lo stesso aspetto ovunque.
 */
public final class Dialoghi {

    private Dialoghi() {
        // contiene solo metodi statici
    }

    /**
     * @brief Mostra un messaggio di errore e attende che l'impiegato lo chiuda.
     * @param[in] titolo Titolo della finestra.
     * @param[in] messaggio Testo dell'errore, ad esempio il messaggio di una ArchivioException.
     */
    public static void mostraErrore(String titolo, String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra quale campo è errato e quale vincolo deve rispettare (IU3).
     * @param[in] e L'eccezione con il nome del campo e il vincolo.
     */
    public static void mostraDatiNonValidi(DatiNonValidiException e) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Chiede conferma prima di un'operazione, ad esempio una cancellazione (IU5).
     * @param[in] titolo Titolo della finestra.
     * @param[in] messaggio Descrizione di cosa verrà fatto.
     * @return true se l'impiegato conferma, false se annulla o chiude la finestra.
     */
    public static boolean chiediConferma(String titolo, String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra un messaggio seguito da un elenco di prenotazioni.
     *
     * Si usa per i conflitti di un inserimento (IU4) e per le prenotazioni future
     * che impediscono la cancellazione di un'aula o di un docente (A8). Ogni
     * prenotazione è mostrata nelle colonne data, orario, aula, docente e attività.
     *
     * @param[in] titolo Titolo della finestra.
     * @param[in] messaggio Spiegazione mostrata sopra l'elenco.
     * @param[in] prenotazioni Le prenotazioni da elencare.
     */
    public static void mostraPrenotazioni(String titolo, String messaggio,
            List<Prenotazione> prenotazioni) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Chiede all'impiegato di scegliere una tra più opzioni.
     *
     * Si usa in UC17 per scegliere se cancellare solo l'occorrenza selezionata
     * o tutte le occorrenze future della serie.
     *
     * @param[in] titolo Titolo della finestra.
     * @param[in] messaggio Domanda mostrata sopra le opzioni.
     * @param[in] opzioni Testi dei pulsanti, nell'ordine in cui compaiono.
     * @return L'indice dell'opzione scelta in opzioni; -1 se l'impiegato annulla o
     *         chiude la finestra.
     * @pre opzioni non è null né vuota.
     */
    public static int chiediScelta(String titolo, String messaggio, List<String> opzioni) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra un messaggio informativo e attende che l'impiegato lo chiuda.
     *
     * Si usa per gli esiti positivi, ad esempio "Inserite 14 prenotazioni", e per
     * gli avvisi che non sono errori, ad esempio "La serie non ha occorrenze future".
     *
     * @param[in] titolo Titolo della finestra.
     * @param[in] messaggio Testo del messaggio.
     */
    public static void mostraInformazione(String titolo, String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
