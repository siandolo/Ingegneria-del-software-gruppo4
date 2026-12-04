package it.unisa.diem.softeng.gruppo4.servizi;

import it.unisa.diem.softeng.gruppo4.modello.Aula;
import it.unisa.diem.softeng.gruppo4.modello.DatiNonValidiException;
import java.util.List;
import java.util.Optional;

/**
 * @brief Operazioni sulle aule offerte all'interfaccia grafica (FI1).
 *
 * È una delle tre interfacce per ruolo implementate da Segreteria: chi gestisce
 * le aule dipende solo da queste operazioni. Ogni operazione che modifica i
 * dati salva subito l'archivio (FI4.1, A16); se il salvataggio non riesce la
 * modifica resta in memoria e viene scritta dal salvataggio successivo.
 */
public interface GestioneAule {

    /**
     * @brief Inserisce una nuova aula (FI1.1–FI1.3).
     *
     * Prima si crea l'aula, che valida i dati e toglie gli spazi iniziali e
     * finali, poi si controlla l'unicità del codice così ripulito.
     *
     * @param[in] codice Codice identificativo, unico senza distinguere maiuscole e minuscole.
     * @param[in] nome Nome dell'aula.
     * @param[in] edificio Edificio in cui si trova l'aula.
     * @param[in] piano Piano dell'aula.
     * @param[in] capienza Numero di posti, maggiore di zero.
     * @return L'aula inserita.
     * @throws DatiNonValidiException Se un dato non è valido o se il codice è già
     *         presente (campo "Codice").
     * @throws ArchivioException Se l'aula è stata inserita ma il salvataggio non è
     *         riuscito (FI4.5).
     * @post Se viene lanciata DatiNonValidiException l'elenco delle aule non è modificato.
     * @post Se non viene lanciata DatiNonValidiException l'aula compare nell'elenco,
     *       anche quando il salvataggio fallisce.
     */
    Aula inserisciAula(String codice, String nome, String edificio, int piano, int capienza)
            throws ArchivioException;

    /**
     * @brief Modifica i dati di un'aula tranne il codice (FI1.4, FI1.12).
     *
     * Tutte le prenotazioni dell'aula riportano subito i dati aggiornati.
     *
     * @param[in] aula L'aula da modificare.
     * @param[in] nome Nuovo nome.
     * @param[in] edificio Nuovo edificio.
     * @param[in] piano Nuovo piano.
     * @param[in] capienza Nuova capienza, maggiore di zero.
     * @throws DatiNonValidiException Se un dato non è valido (la capienza la verifica Aula).
     * @throws ArchivioException Se l'aula è stata modificata ma il salvataggio non è riuscito.
     * @pre aula è presente nell'elenco delle aule.
     * @post Se viene lanciata DatiNonValidiException l'aula non è modificata.
     */
    void modificaAula(Aula aula, String nome, String edificio, int piano, int capienza)
            throws ArchivioException;

    /**
     * @brief Cancella un'aula insieme alle sue prenotazioni passate (FI1.5–FI1.7, A8).
     *
     * Seguendo UC3, l'interfaccia chiama prima
     * GestionePrenotazioni.getPrenotazioniFutureAula e chiede conferma solo se
     * l'aula non ha prenotazioni future; il controllo resta comunque anche qui.
     *
     * @param[in] aula L'aula da cancellare.
     * @throws OperazioneNonConsentitaException Se l'aula ha prenotazioni future;
     *         l'eccezione le contiene tutte (FI1.6).
     * @throws ArchivioException Se l'aula è stata cancellata ma il salvataggio non è riuscito.
     * @pre aula è presente nell'elenco delle aule.
     * @post Se viene lanciata OperazioneNonConsentitaException nulla è modificato;
     *       altrimenti l'aula e le sue prenotazioni passate o in corso (non
     *       future, A9) non sono più presenti.
     */
    void eliminaAula(Aula aula) throws OperazioneNonConsentitaException, ArchivioException;

    /**
     * @brief Restituisce tutte le aule (FI1.8).
     * @return Le aule ordinate per codice (A15).
     */
    List<Aula> getAule();

    /**
     * @brief Cerca le aule il cui nome contiene un testo (FI1.9, A3).
     * @param[in] testo Testo da cercare nel nome, senza distinguere maiuscole e minuscole.
     * @return Le aule trovate, ordinate per codice; lista vuota se non ce ne sono.
     * @pre testo non è null né vuoto (l'interfaccia segnala un valore vuoto, UC5 2b).
     */
    List<Aula> cercaAulePerNome(String testo);

    /**
     * @brief Cerca un'aula per codice (FI1.10, A3).
     *
     * Il confronto ignora gli spazi iniziali e finali e non distingue maiuscole
     * e minuscole.
     *
     * @param[in] codice Il codice completo da cercare.
     * @return L'aula con quel codice, oppure un Optional vuoto se non c'è.
     * @pre codice non è null né vuoto (UC5 2b).
     */
    Optional<Aula> cercaAulaPerCodice(String codice);

    /**
     * @brief Cerca le aule con capienza maggiore o uguale a un valore (FI1.11).
     * @param[in] capienzaMinima Capienza minima richiesta.
     * @return Le aule trovate, ordinate per codice; lista vuota se non ce ne sono.
     * @pre capienzaMinima > 0 (l'interfaccia la legge con FormatoCampi.leggiInteroPositivo).
     */
    List<Aula> cercaAulePerCapienza(int capienzaMinima);
}
