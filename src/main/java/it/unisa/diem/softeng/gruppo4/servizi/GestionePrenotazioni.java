package it.unisa.diem.softeng.gruppo4.servizi;

import it.unisa.diem.softeng.gruppo4.modello.Aula;
import it.unisa.diem.softeng.gruppo4.modello.DatiNonValidiException;
import it.unisa.diem.softeng.gruppo4.modello.Docente;
import it.unisa.diem.softeng.gruppo4.modello.FasciaOraria;
import it.unisa.diem.softeng.gruppo4.modello.Prenotazione;
import it.unisa.diem.softeng.gruppo4.modello.TipoAttivita;
import java.time.LocalDate;
import java.util.List;

/**
 * @brief Operazioni sulle prenotazioni offerte all'interfaccia grafica (FI3).
 *
 * È una delle tre interfacce per ruolo implementate da Segreteria. Le nozioni
 * di prenotazione futura, passata o in corso fanno riferimento all'orologio
 * della segreteria. Ogni operazione che modifica i dati salva subito
 * l'archivio (FI4.1, A16).
 */
public interface GestionePrenotazioni {

    /**
     * @brief Cerca le aule libere in una fascia oraria (FI3.1).
     * @param[in] fascia Data e orario richiesti.
     * @param[in] capienzaMinima Capienza minima; 0 per non filtrare.
     * @return Le aule con capienza almeno capienzaMinima e senza prenotazioni
     *         sovrapposte alla fascia, ordinate per codice.
     * @pre fascia non è null.
     */
    List<Aula> cercaAuleDisponibili(FasciaOraria fascia, int capienzaMinima);

    /**
     * @brief Inserisce una prenotazione singola (FI3.2, FI3.4, FI3.5, FI3.7, FI3.8).
     * @param[in] aula Aula da prenotare, scelta tra quelle in elenco (IU6).
     * @param[in] docente Docente responsabile, scelto tra quelli in elenco (IU6).
     * @param[in] tipo Tipo di attività.
     * @param[in] denominazione Denominazione dell'attività.
     * @param[in] fascia Data e orario.
     * @return La prenotazione inserita.
     * @throws DatiNonValidiException Se un dato manca o non è valido, oppure se
     *         l'inizio non è successivo all'istante attuale (campo "Data", A10).
     * @throws SovrapposizioneException Se la prenotazione si sovrappone a una
     *         prenotazione esistente della stessa aula o dello stesso docente.
     * @throws ArchivioException Se la prenotazione è stata inserita ma il salvataggio
     *         non è riuscito.
     * @post Se viene lanciata DatiNonValidiException o SovrapposizioneException
     *       l'elenco delle prenotazioni non è modificato.
     */
    Prenotazione inserisciPrenotazione(Aula aula, Docente docente, TipoAttivita tipo,
            String denominazione, FasciaOraria fascia)
            throws SovrapposizioneException, ArchivioException;

    /**
     * @brief Inserisce una prenotazione ricorrente settimanale (FI3.3, FI3.6, FI3.9).
     *
     * Crea un'occorrenza per ogni settimana, nello stesso giorno e con lo stesso
     * orario, dalla prima occorrenza fino a fineSerie compresa (A5). Se fineSerie
     * coincide con la data della prima occorrenza la serie ha una sola occorrenza.
     *
     * @param[in] aula Aula da prenotare.
     * @param[in] docente Docente responsabile.
     * @param[in] tipo Tipo di attività.
     * @param[in] denominazione Denominazione dell'attività.
     * @param[in] primaOccorrenza Data e orario della prima occorrenza.
     * @param[in] fineSerie Data di termine della serie, compresa.
     * @return Le occorrenze inserite, ordinate per data.
     * @throws DatiNonValidiException Se un dato manca o non è valido, se l'inizio
     *         della prima occorrenza non è successivo all'istante attuale (campo
     *         "Data", A10), se fineSerie è null o precede
     *         la data della prima occorrenza (campo "Ripeti fino al").
     * @throws SovrapposizioneException Se almeno un'occorrenza si sovrappone a una
     *         prenotazione esistente; l'eccezione contiene tutti i conflitti.
     * @throws ArchivioException Se la serie è stata inserita ma il salvataggio non è riuscito.
     * @post Se viene lanciata DatiNonValidiException o SovrapposizioneException non
     *       viene inserita nessuna occorrenza (FI3.9).
     */
    List<Prenotazione> inserisciPrenotazioneRicorrente(Aula aula, Docente docente,
            TipoAttivita tipo, String denominazione, FasciaOraria primaOccorrenza,
            LocalDate fineSerie) throws SovrapposizioneException, ArchivioException;

    /**
     * @brief Restituisce tutte le prenotazioni (FI3.10).
     * @return Le prenotazioni ordinate per data e ora di inizio.
     */
    List<Prenotazione> getPrenotazioni();

    /**
     * @brief Restituisce le prenotazioni di un'aula (FI3.11).
     * @param[in] aula L'aula scelta.
     * @return Le prenotazioni dell'aula, ordinate per data e ora di inizio.
     */
    List<Prenotazione> getPrenotazioniAula(Aula aula);

    /**
     * @brief Restituisce le prenotazioni di un docente (FI3.12).
     * @param[in] docente Il docente scelto.
     * @return Le prenotazioni del docente, ordinate per data e ora di inizio.
     */
    List<Prenotazione> getPrenotazioniDocente(Docente docente);

    /**
     * @brief Restituisce le prenotazioni di un'aula in un giorno, per la vista giornaliera (IU12).
     * @param[in] aula L'aula scelta.
     * @param[in] giorno Il giorno da mostrare.
     * @return Le prenotazioni dell'aula in quel giorno, ordinate per ora di inizio.
     */
    List<Prenotazione> getPrenotazioniAulaNelGiorno(Aula aula, LocalDate giorno);

    /**
     * @brief Restituisce le prenotazioni non ancora concluse di un docente (IU13).
     *
     * Sono mostrate nel dettaglio del docente come "Prenotazioni da svolgere".
     *
     * @param[in] docente Il docente scelto.
     * @return Le prenotazioni del docente non concluse rispetto all'orologio,
     *         ordinate per data e ora di inizio.
     */
    List<Prenotazione> getPrenotazioniDaSvolgere(Docente docente);

    /**
     * @brief Dice se un'aula è occupata in questo momento (IU11).
     * @param[in] aula L'aula da controllare.
     * @return true se una prenotazione dell'aula contiene l'istante attuale, false altrimenti.
     */
    boolean isAulaOccupataOra(Aula aula);

    /**
     * @brief Cancella una singola prenotazione, anche se fa parte di una serie (FI3.13).
     * @param[in] prenotazione La prenotazione da cancellare.
     * @throws ArchivioException Se la prenotazione è stata cancellata ma il salvataggio
     *         non è riuscito.
     * @post La prenotazione non è più presente; le altre occorrenze della serie restano.
     */
    void eliminaPrenotazione(Prenotazione prenotazione) throws ArchivioException;

    /**
     * @brief Restituisce le occorrenze future della serie di una prenotazione (UC18, A9).
     *
     * La richiesta di conferma ne mostra il numero e le date della prima e
     * dell'ultima (IU5); se la lista è vuota l'interfaccia segnala che la serie
     * non ha occorrenze future.
     *
     * @param[in] occorrenza Un'occorrenza qualsiasi della serie.
     * @return Le occorrenze della serie che iniziano dopo l'istante attuale, ordinate
     *         per data; lista vuota se non ce ne sono o se occorrenza non è ricorrente.
     */
    List<Prenotazione> getOccorrenzeFuture(Prenotazione occorrenza);

    /**
     * @brief Restituisce le prenotazioni future di un'aula (FI1.6, UC3 passo 2).
     *
     * L'interfaccia la chiama prima di chiedere conferma della cancellazione:
     * se la lista non è vuota indica quante sono le prenotazioni e non cancella.
     *
     * @param[in] aula L'aula da controllare.
     * @return Le prenotazioni dell'aula che iniziano dopo l'istante attuale,
     *         ordinate per data e ora di inizio; lista vuota se non ce ne sono.
     */
    List<Prenotazione> getPrenotazioniFutureAula(Aula aula);

    /**
     * @brief Restituisce le prenotazioni future di un docente (FI2.6, UC8 passo 2).
     *
     * L'interfaccia la chiama prima di chiedere conferma della cancellazione:
     * se la lista non è vuota indica quante sono le prenotazioni e non cancella.
     *
     * @param[in] docente Il docente da controllare.
     * @return Le prenotazioni del docente che iniziano dopo l'istante attuale,
     *         ordinate per data e ora di inizio; lista vuota se non ce ne sono.
     */
    List<Prenotazione> getPrenotazioniFutureDocente(Docente docente);

    /**
     * @brief Cancella tutte le occorrenze future di una serie (FI3.14, A9).
     * @param[in] occorrenza Un'occorrenza qualsiasi della serie.
     * @throws ArchivioException Se le occorrenze sono state cancellate ma il salvataggio
     *         non è riuscito.
     * @pre occorrenza.isRicorrente()
     * @post Non restano occorrenze della serie che iniziano dopo l'istante attuale;
     *       quelle già iniziate o concluse restano in archivio.
     */
    void eliminaOccorrenzeFuture(Prenotazione occorrenza) throws ArchivioException;
}
