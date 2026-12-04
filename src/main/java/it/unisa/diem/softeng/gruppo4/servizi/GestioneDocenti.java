package it.unisa.diem.softeng.gruppo4.servizi;

import it.unisa.diem.softeng.gruppo4.modello.DatiNonValidiException;
import it.unisa.diem.softeng.gruppo4.modello.Docente;
import java.util.List;
import java.util.Optional;

/**
 * @brief Operazioni sui docenti offerte all'interfaccia grafica (FI2).
 *
 * È una delle tre interfacce per ruolo implementate da Segreteria. Ogni
 * operazione che modifica i dati salva subito l'archivio (FI4.1, A16); se il
 * salvataggio non riesce la modifica resta in memoria e viene scritta dal
 * salvataggio successivo.
 */
public interface GestioneDocenti {

    /**
     * @brief Inserisce un nuovo docente (FI2.1–FI2.3).
     *
     * Prima si crea il docente, che valida i dati e toglie gli spazi iniziali e
     * finali, poi si controlla l'unicità dell'e-mail così ripulita.
     *
     * @param[in] email E-mail istituzionale, unica senza distinguere maiuscole e minuscole.
     * @param[in] nome Nome del docente.
     * @param[in] cognome Cognome del docente.
     * @return Il docente inserito.
     * @throws DatiNonValidiException Se un dato non è valido o se l'e-mail è già
     *         usata da un altro docente (campo "E-mail").
     * @throws ArchivioException Se il docente è stato inserito ma il salvataggio non
     *         è riuscito (FI4.5).
     * @post Se viene lanciata DatiNonValidiException l'elenco dei docenti non è modificato.
     */
    Docente inserisciDocente(String email, String nome, String cognome) throws ArchivioException;

    /**
     * @brief Modifica i dati di un docente (FI2.2–FI2.4, FI2.11).
     *
     * Segue l'ordine di UC7: verifica dei nuovi dati, unicità dell'e-mail,
     * conservazione dei dati attuali nelle prenotazioni già iniziate o concluse,
     * modifica. Le prenotazioni future riportano i nuovi dati (A7).
     *
     * @param[in] docente Il docente da modificare.
     * @param[in] email Nuova e-mail istituzionale.
     * @param[in] nome Nuovo nome.
     * @param[in] cognome Nuovo cognome.
     * @throws DatiNonValidiException Se un dato non è valido o se l'e-mail è già usata
     *         da un altro docente.
     * @throws ArchivioException Se il docente è stato modificato ma il salvataggio non è riuscito.
     * @pre docente è presente nell'elenco dei docenti.
     * @post Se viene lanciata DatiNonValidiException i dati mostrati del docente e
     *       delle sue prenotazioni non cambiano.
     */
    void modificaDocente(Docente docente, String email, String nome, String cognome)
            throws ArchivioException;

    /**
     * @brief Cancella un docente insieme alle sue prenotazioni passate (FI2.5–FI2.7, A8).
     *
     * Seguendo UC8, l'interfaccia chiama prima
     * GestionePrenotazioni.getPrenotazioniFutureDocente e chiede conferma solo se
     * il docente non ha prenotazioni future; il controllo resta comunque anche qui.
     *
     * @param[in] docente Il docente da cancellare.
     * @throws OperazioneNonConsentitaException Se il docente ha prenotazioni future;
     *         l'eccezione le contiene tutte (FI2.6).
     * @throws ArchivioException Se il docente è stato cancellato ma il salvataggio non è riuscito.
     * @pre docente è presente nell'elenco dei docenti.
     * @post Se viene lanciata OperazioneNonConsentitaException nulla è modificato;
     *       altrimenti il docente e le sue prenotazioni passate o in corso (non
     *       future, A9) non sono più presenti.
     */
    void eliminaDocente(Docente docente) throws OperazioneNonConsentitaException, ArchivioException;

    /**
     * @brief Restituisce tutti i docenti (FI2.8).
     * @return I docenti in ordine alfabetico per cognome e nome.
     */
    List<Docente> getDocenti();

    /**
     * @brief Cerca i docenti il cui cognome contiene un testo (FI2.9, A3).
     * @param[in] testo Testo da cercare nel cognome, senza distinguere maiuscole e minuscole.
     * @return I docenti trovati, in ordine alfabetico; lista vuota se non ce ne sono.
     * @pre testo non è null né vuoto (l'interfaccia segnala un valore vuoto, UC10 2a).
     */
    List<Docente> cercaDocentiPerCognome(String testo);

    /**
     * @brief Cerca un docente per e-mail istituzionale (FI2.10, A2, A3).
     *
     * Il confronto ignora gli spazi iniziali e finali e non distingue maiuscole
     * e minuscole.
     *
     * @param[in] email L'e-mail completa da cercare.
     * @return Il docente con quell'e-mail, oppure un Optional vuoto se non c'è.
     * @pre email non è null né vuota (UC10 2a).
     */
    Optional<Docente> cercaDocentePerEmail(String email);
}
