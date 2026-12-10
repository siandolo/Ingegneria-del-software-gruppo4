package it.unisa.diem.softeng.gruppo4.servizi;

import it.unisa.diem.softeng.gruppo4.modello.Aula;
import it.unisa.diem.softeng.gruppo4.modello.DatiNonValidiException;
import it.unisa.diem.softeng.gruppo4.modello.Docente;
import it.unisa.diem.softeng.gruppo4.modello.FasciaOraria;
import it.unisa.diem.softeng.gruppo4.modello.Prenotazione;
import it.unisa.diem.softeng.gruppo4.modello.TipoAttivita;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @brief Facciata della logica applicativa: gestisce aule, docenti e prenotazioni.
 *
 * Tiene i tre registri in memoria e applica le regole che coinvolgono più
 * registri o il tempo (cancellazioni vincolate, dati storici dei docenti,
 * prenotazioni nel passato, serie ricorrenti). Dopo ogni operazione che
 * modifica i dati salva l'archivio (FI4.1, A16). Se il salvataggio non riesce
 * la modifica resta in memoria e la segreteria ricorda che ci sono modifiche
 * non salvate: ogni salvataggio successivo riscrive l'intero archivio, quindi
 * anche quelle. L'orologio è ricevuto dal costruttore, così le regole su
 * prenotazioni future e passate si possono provare con un orologio fisso.
 *
 * @invariant Ogni prenotazione fa riferimento a un'aula e a un docente presenti nei registri.
 */
public class Segreteria implements GestioneAule, GestioneDocenti, GestionePrenotazioni {

    private final RegistroAule aule;
    private final RegistroDocenti docenti;
    private final RegistroPrenotazioni prenotazioni;
    private final Archivio archivio;
    // fornisce l'istante attuale per le regole sul tempo (A7, A8, A9, A10)
    private final Clock orologio;
    // true dopo un salvataggio fallito, finché un salvataggio non riesce
    private boolean modificheNonSalvate;

    /**
     * @brief Crea una segreteria vuota collegata a un archivio.
     * @param[in] archivio L'archivio da cui caricare e su cui salvare i dati.
     * @param[in] orologio L'orologio da cui leggere l'istante attuale.
     * @pre archivio e orologio non sono null.
     * @post I tre registri sono vuoti; l'archivio non è ancora stato letto.
     */
    public Segreteria(Archivio archivio, Clock orologio) {
        this.archivio = archivio;
        this.orologio = orologio;
        this.aule = new RegistroAule();
        this.docenti = new RegistroDocenti();
        this.prenotazioni = new RegistroPrenotazioni();
    }

    /**
     * @brief Carica l'archivio e riempie i tre registri (FI4.2, FI4.3).
     *
     * I registri vengono riempiti con ripristina: le entità sono già state
     * costruite (e quindi verificate) dall'archivio. Per primo si riempie
     * RegistroPrenotazioni, che controlla che non ci siano prenotazioni
     * sovrapposte; se ce ne sono, la SovrapposizioneException diventa una
     * ArchivioException con il messaggio "L'archivio contiene prenotazioni
     * sovrapposte" (FI4.4) e nessun registro è stato riempito.
     *
     * @throws ArchivioException Se l'archivio esiste ma non si può leggere o
     *         contiene prenotazioni sovrapposte (FI4.4).
     * @post Se non viene lanciata l'eccezione i registri contengono i dati dell'archivio.
     * @post Se viene lanciata l'eccezione la segreteria resta vuota e utilizzabile;
     *       la scelta su come proseguire spetta all'interfaccia.
     */
    public void carica() throws ArchivioException {
        DatiArchivio dati = archivio.carica();
        // per primo il registro che può rifiutare i dati: se fallisce, nessun registro è stato riempito
        try {
            prenotazioni.ripristina(dati.getPrenotazioni());
        } catch (SovrapposizioneException e) {
            throw new ArchivioException("L'archivio contiene prenotazioni sovrapposte", e);
        }
        aule.ripristina(dati.getAule());
        docenti.ripristina(dati.getDocenti());
    }

    /**
     * @brief Inserisce una nuova aula e salva l'archivio (FI1.1–FI1.3).
     *
     * Crea l'aula (validazione e pulizia degli spazi) e poi la passa al registro,
     * che controlla l'unicità del codice ripulito.
     *
     * @param[in] codice Codice identificativo.
     * @param[in] nome Nome dell'aula.
     * @param[in] edificio Edificio.
     * @param[in] piano Piano.
     * @param[in] capienza Capienza, maggiore di zero.
     * @return L'aula inserita.
     * @throws DatiNonValidiException Se un dato non è valido o il codice è già presente.
     * @throws ArchivioException Se il salvataggio non riesce; l'aula resta inserita.
     */
    @Override
    public Aula inserisciAula(String codice, String nome, String edificio, int piano, int capienza)
            throws ArchivioException {
        // il costruttore valida e ripulisce, poi il registro controlla il codice ripulito
        Aula aula = new Aula(codice, nome, edificio, piano, capienza);
        aule.aggiungi(aula);
        salva();
        return aula;
    }

    /**
     * @brief Modifica un'aula e salva l'archivio (FI1.4, FI1.12).
     * @param[in] aula L'aula da modificare.
     * @param[in] nome Nuovo nome.
     * @param[in] edificio Nuovo edificio.
     * @param[in] piano Nuovo piano.
     * @param[in] capienza Nuova capienza.
     * @throws DatiNonValidiException Se un dato non è valido, compresa una capienza
     *         non maggiore di zero; l'aula non cambia.
     * @throws ArchivioException Se il salvataggio non riesce; la modifica resta in memoria.
     */
    @Override
    public void modificaAula(Aula aula, String nome, String edificio, int piano, int capienza)
            throws ArchivioException {
        aula.modifica(nome, edificio, piano, capienza);
        salva();
    }

    /**
     * @brief Cancella un'aula senza prenotazioni future e salva l'archivio (FI1.5–FI1.7, A8).
     *
     * Ricontrolla le prenotazioni future anche se l'interfaccia lo ha già fatto
     * con getPrenotazioniFutureAula (A8). Una prenotazione in corso non è futura
     * (A9) e viene cancellata con le passate. Rimuove prima queste prenotazioni e
     * poi l'aula.
     *
     * @param[in] aula L'aula da cancellare.
     * @throws OperazioneNonConsentitaException Se l'aula ha prenotazioni future;
     *         l'eccezione le contiene e nulla viene cancellato.
     * @throws ArchivioException Se il salvataggio non riesce; la cancellazione resta in memoria.
     */
    @Override
    public void eliminaAula(Aula aula) throws OperazioneNonConsentitaException, ArchivioException {
        List<Prenotazione> dellAula = prenotazioni.perAula(aula);
        List<Prenotazione> future = soloFuture(dellAula);
        if (!future.isEmpty()) {
            throw new OperazioneNonConsentitaException("L'aula " + aula.getCodice()
                    + " ha prenotazioni future e non può essere cancellata", future);
        }
        // le prenotazioni rimaste sono tutte passate o in corso (A8, A9)
        prenotazioni.rimuoviTutte(dellAula);
        aule.rimuovi(aula);
        salva();
    }

    /**
     * @brief Restituisce tutte le aule (FI1.8).
     * @return Le aule ordinate per codice.
     */
    @Override
    public List<Aula> getAule() {
        return aule.getAule();
    }

    /**
     * @brief Cerca le aule il cui nome contiene il testo (FI1.9), con RegistroAule.cercaPerNome.
     * @param[in] testo Testo da cercare nel nome.
     * @return Le aule trovate, ordinate per codice.
     */
    @Override
    public List<Aula> cercaAulePerNome(String testo) {
        return aule.cercaPerNome(testo);
    }

    /**
     * @brief Cerca un'aula per codice (FI1.10), con RegistroAule.cercaPerCodice.
     * @param[in] codice Il codice completo da cercare.
     * @return L'aula trovata, oppure un Optional vuoto.
     */
    @Override
    public Optional<Aula> cercaAulaPerCodice(String codice) {
        return aule.cercaPerCodice(codice);
    }

    /**
     * @brief Cerca le aule con capienza almeno pari al valore (FI1.11).
     *
     * Usa RegistroAule.cercaPerCapienzaMinima.
     *
     * @param[in] capienzaMinima Capienza minima richiesta.
     * @return Le aule trovate, ordinate per codice.
     */
    @Override
    public List<Aula> cercaAulePerCapienza(int capienzaMinima) {
        return aule.cercaPerCapienzaMinima(capienzaMinima);
    }

    /**
     * @brief Inserisce un nuovo docente e salva l'archivio (FI2.1–FI2.3).
     *
     * Crea il docente (validazione e pulizia degli spazi) e poi lo passa al
     * registro, che controlla l'unicità dell'e-mail ripulita.
     *
     * @param[in] email E-mail istituzionale.
     * @param[in] nome Nome.
     * @param[in] cognome Cognome.
     * @return Il docente inserito.
     * @throws DatiNonValidiException Se un dato non è valido o l'e-mail è già usata.
     * @throws ArchivioException Se il salvataggio non riesce; il docente resta inserito.
     */
    @Override
    public Docente inserisciDocente(String email, String nome, String cognome)
            throws ArchivioException {
        Docente docente = new Docente(email, nome, cognome);
        docenti.aggiungi(docente);
        salva();
        return docente;
    }

    /**
     * @brief Modifica un docente conservando i dati storici delle prenotazioni non future (FI2.11, A7).
     *
     * Segue l'ordine di UC7: (a) crea un Docente temporaneo con i nuovi dati, che
     * li valida e toglie gli spazi; (b) verifica con
     * RegistroDocenti.verificaEmailDisponibile che l'e-mail ripulita non sia di
     * un altro docente; (c) chiama congelaDatiDocente sulle prenotazioni non
     * future del docente; (d) chiama docente.modifica, che a questo punto non
     * può più fallire. Se (a) o (b) rifiutano i dati nulla è cambiato.
     *
     * @param[in] docente Il docente da modificare.
     * @param[in] email Nuova e-mail.
     * @param[in] nome Nuovo nome.
     * @param[in] cognome Nuovo cognome.
     * @throws DatiNonValidiException Se un dato non è valido o l'e-mail è già usata.
     * @throws ArchivioException Se il salvataggio non riesce; la modifica resta in memoria.
     */
    @Override
    public void modificaDocente(Docente docente, String email, String nome, String cognome)
            throws ArchivioException {
        // (a) il docente temporaneo valida i nuovi dati e toglie gli spazi
        Docente nuoviDati = new Docente(email, nome, cognome);
        // (b) l'e-mail ripulita non deve essere di un altro docente
        docenti.verificaEmailDisponibile(nuoviDati.getEmail(), docente);
        // (c) solo ora che la modifica è sicura si fissano i dati delle prenotazioni non future
        LocalDateTime adesso = adesso();
        for (Prenotazione p : prenotazioni.perDocente(docente)) {
            if (!p.isFutura(adesso)) {
                p.congelaDatiDocente();
            }
        }
        // (d) dati già verificati: la modifica non può fallire
        docente.modifica(nuoviDati.getEmail(), nuoviDati.getNome(), nuoviDati.getCognome());
        salva();
    }

    /**
     * @brief Cancella un docente senza prenotazioni future e salva l'archivio (FI2.5–FI2.7, A8).
     *
     * Ricontrolla le prenotazioni future anche se l'interfaccia lo ha già fatto
     * con getPrenotazioniFutureDocente (A8). Una prenotazione in corso non è
     * futura (A9) e viene cancellata con le passate. Rimuove prima queste
     * prenotazioni e poi il docente.
     *
     * @param[in] docente Il docente da cancellare.
     * @throws OperazioneNonConsentitaException Se il docente ha prenotazioni future;
     *         l'eccezione le contiene e nulla viene cancellato.
     * @throws ArchivioException Se il salvataggio non riesce; la cancellazione resta in memoria.
     */
    @Override
    public void eliminaDocente(Docente docente)
            throws OperazioneNonConsentitaException, ArchivioException {
        List<Prenotazione> delDocente = prenotazioni.perDocente(docente);
        List<Prenotazione> future = soloFuture(delDocente);
        if (!future.isEmpty()) {
            throw new OperazioneNonConsentitaException("Il docente " + docente.getCognome() + " "
                    + docente.getNome() + " ha prenotazioni future e non può essere cancellato", future);
        }
        prenotazioni.rimuoviTutte(delDocente);
        docenti.rimuovi(docente);
        salva();
    }

    /**
     * @brief Restituisce tutti i docenti (FI2.8).
     * @return I docenti in ordine alfabetico.
     */
    @Override
    public List<Docente> getDocenti() {
        return docenti.getDocenti();
    }

    /**
     * @brief Cerca i docenti il cui cognome contiene il testo (FI2.9).
     *
     * Usa RegistroDocenti.cercaPerCognome.
     *
     * @param[in] testo Testo da cercare nel cognome.
     * @return I docenti trovati, in ordine alfabetico.
     */
    @Override
    public List<Docente> cercaDocentiPerCognome(String testo) {
        return docenti.cercaPerCognome(testo);
    }

    /**
     * @brief Cerca un docente per e-mail (FI2.10), con RegistroDocenti.cercaPerEmail.
     * @param[in] email L'e-mail completa da cercare.
     * @return Il docente trovato, oppure un Optional vuoto.
     */
    @Override
    public Optional<Docente> cercaDocentePerEmail(String email) {
        return docenti.cercaPerEmail(email);
    }

    /**
     * @brief Cerca le aule con capienza sufficiente e libere nella fascia indicata (FI3.1).
     *
     * Prende le aule da RegistroAule.cercaPerCapienzaMinima (0 = tutte) e tiene
     * quelle per cui RegistroPrenotazioni.isAulaLibera è vero.
     *
     * @param[in] fascia Data e orario richiesti.
     * @param[in] capienzaMinima Capienza minima; 0 per non filtrare.
     * @return Le aule disponibili, ordinate per codice.
     */
    @Override
    public List<Aula> cercaAuleDisponibili(FasciaOraria fascia, int capienzaMinima) {
        return aule.cercaPerCapienzaMinima(capienzaMinima).stream()
                .filter(a -> prenotazioni.isAulaLibera(a, fascia))
                .collect(Collectors.toList());
    }

    /**
     * @brief Inserisce una prenotazione singola e salva l'archivio (FI3.2, FI3.5, FI3.7, FI3.8).
     *
     * Rifiuta una prenotazione il cui inizio non è successivo all'istante
     * dell'orologio (un inizio uguale all'istante attuale è rifiutato, A10) e
     * lascia il controllo dei conflitti a RegistroPrenotazioni.
     *
     * @param[in] aula Aula da prenotare.
     * @param[in] docente Docente responsabile.
     * @param[in] tipo Tipo di attività.
     * @param[in] denominazione Denominazione dell'attività.
     * @param[in] fascia Data e orario.
     * @return La prenotazione inserita.
     * @throws DatiNonValidiException Se un dato non è valido o l'inizio non è successivo
     *         all'istante attuale (campo "Data").
     * @throws SovrapposizioneException Se la prenotazione è in conflitto con altre.
     * @throws ArchivioException Se il salvataggio non riesce; la prenotazione resta inserita.
     */
    @Override
    public Prenotazione inserisciPrenotazione(Aula aula, Docente docente, TipoAttivita tipo,
            String denominazione, FasciaOraria fascia)
            throws SovrapposizioneException, ArchivioException {
        Prenotazione nuova = new Prenotazione(aula, docente, tipo, denominazione, fascia);
        verificaInizioFuturo(fascia);
        prenotazioni.aggiungi(Collections.singletonList(nuova));
        salva();
        return nuova;
    }

    /**
     * @brief Inserisce una serie settimanale, tutta o niente, e salva l'archivio (FI3.3, FI3.6, FI3.9).
     *
     * Rifiuta una prima occorrenza il cui inizio non è successivo all'istante
     * dell'orologio (A10) e una fineSerie mancante o precedente alla prima data, genera un
     * identificativo di serie con UUID, crea un'occorrenza per settimana con
     * FasciaOraria.spostaDiSettimane fino a fineSerie compresa e aggiunge tutte
     * le occorrenze in un solo passo. Con fineSerie uguale alla prima data si
     * ottiene una serie di una sola occorrenza.
     *
     * @param[in] aula Aula da prenotare.
     * @param[in] docente Docente responsabile.
     * @param[in] tipo Tipo di attività.
     * @param[in] denominazione Denominazione dell'attività.
     * @param[in] primaOccorrenza Data e orario della prima occorrenza.
     * @param[in] fineSerie Data di termine, compresa.
     * @return Le occorrenze inserite, ordinate per data.
     * @throws DatiNonValidiException Se un dato non è valido, se l'inizio della prima
     *         occorrenza non è successivo all'istante attuale (campo "Data", A10),
     *         se fineSerie è null o precede la prima data (campo "Ripeti fino al", FI3.6).
     * @throws SovrapposizioneException Se almeno un'occorrenza è in conflitto con altre prenotazioni.
     * @throws ArchivioException Se il salvataggio non riesce; la serie resta inserita.
     */
    @Override
    public List<Prenotazione> inserisciPrenotazioneRicorrente(Aula aula, Docente docente,
            TipoAttivita tipo, String denominazione, FasciaOraria primaOccorrenza,
            LocalDate fineSerie) throws SovrapposizioneException, ArchivioException {
        if (primaOccorrenza != null && fineSerie == null) {
            throw new DatiNonValidiException("Ripeti fino al", "Indica la data di termine della serie");
        }
        // la prima occorrenza verifica tutti i dati, compresa la data di termine (FI3.6)
        String idSerie = UUID.randomUUID().toString();
        Prenotazione prima = new Prenotazione(aula, docente, tipo, denominazione, primaOccorrenza,
                idSerie, fineSerie);
        verificaInizioFuturo(primaOccorrenza);
        // un'occorrenza per settimana, fino alla data di termine compresa (A5)
        List<Prenotazione> occorrenze = new ArrayList<>();
        occorrenze.add(prima);
        int settimana = 1;
        FasciaOraria fascia = primaOccorrenza.spostaDiSettimane(settimana);
        while (!fascia.getData().isAfter(fineSerie)) {
            occorrenze.add(new Prenotazione(aula, docente, tipo, denominazione, fascia, idSerie, fineSerie));
            settimana++;
            fascia = primaOccorrenza.spostaDiSettimane(settimana);
        }
        prenotazioni.aggiungi(occorrenze);
        salva();
        return occorrenze;
    }

    /**
     * @brief Restituisce tutte le prenotazioni (FI3.10).
     * @return Le prenotazioni ordinate per data e ora di inizio.
     */
    @Override
    public List<Prenotazione> getPrenotazioni() {
        return prenotazioni.getPrenotazioni();
    }

    /**
     * @brief Restituisce le prenotazioni di un'aula (FI3.11).
     * @param[in] aula L'aula scelta.
     * @return Le prenotazioni dell'aula, ordinate.
     */
    @Override
    public List<Prenotazione> getPrenotazioniAula(Aula aula) {
        return prenotazioni.perAula(aula);
    }

    /**
     * @brief Restituisce le prenotazioni di un docente (FI3.12).
     * @param[in] docente Il docente scelto.
     * @return Le prenotazioni del docente, ordinate.
     */
    @Override
    public List<Prenotazione> getPrenotazioniDocente(Docente docente) {
        return prenotazioni.perDocente(docente);
    }

    /**
     * @brief Restituisce le prenotazioni di un'aula in un giorno (IU12).
     * @param[in] aula L'aula scelta.
     * @param[in] giorno Il giorno da mostrare.
     * @return Le prenotazioni dell'aula in quel giorno, ordinate per ora di inizio.
     */
    @Override
    public List<Prenotazione> getPrenotazioniAulaNelGiorno(Aula aula, LocalDate giorno) {
        return prenotazioni.perAula(aula).stream()
                .filter(p -> p.getFascia().getData().equals(giorno))
                .collect(Collectors.toList());
    }

    /**
     * @brief Restituisce le prenotazioni non concluse di un docente rispetto all'orologio (IU13).
     * @param[in] docente Il docente scelto.
     * @return Le prenotazioni da svolgere, ordinate.
     */
    @Override
    public List<Prenotazione> getPrenotazioniDaSvolgere(Docente docente) {
        LocalDateTime adesso = adesso();
        return prenotazioni.perDocente(docente).stream()
                .filter(p -> !p.isConclusa(adesso))
                .collect(Collectors.toList());
    }

    /**
     * @brief Dice se l'aula ha una prenotazione in corso secondo l'orologio (IU11).
     * @param[in] aula L'aula da controllare.
     * @return true se l'aula è occupata adesso, false altrimenti.
     */
    @Override
    public boolean isAulaOccupataOra(Aula aula) {
        LocalDateTime adesso = adesso();
        return prenotazioni.perAula(aula).stream().anyMatch(p -> p.getFascia().contiene(adesso));
    }

    /**
     * @brief Cancella una singola prenotazione e salva l'archivio (FI3.13).
     * @param[in] prenotazione La prenotazione da cancellare.
     * @throws ArchivioException Se il salvataggio non riesce; la cancellazione resta in memoria.
     */
    @Override
    public void eliminaPrenotazione(Prenotazione prenotazione) throws ArchivioException {
        prenotazioni.rimuovi(prenotazione);
        salva();
    }

    /**
     * @brief Restituisce le occorrenze della serie che iniziano dopo l'istante attuale (UC18, IU5, A9).
     * @param[in] occorrenza Un'occorrenza della serie.
     * @return Le occorrenze future ordinate per data; lista vuota se non ce ne sono
     *         o se occorrenza non è ricorrente.
     */
    @Override
    public List<Prenotazione> getOccorrenzeFuture(Prenotazione occorrenza) {
        if (!occorrenza.isRicorrente()) {
            return new ArrayList<>();
        }
        return soloFuture(prenotazioni.occorrenzeDellaSerie(occorrenza.getIdSerie()));
    }

    /**
     * @brief Restituisce le prenotazioni dell'aula che iniziano dopo l'istante attuale (FI1.6).
     * @param[in] aula L'aula da controllare.
     * @return Le prenotazioni future dell'aula, ordinate; lista vuota se non ce ne sono.
     */
    @Override
    public List<Prenotazione> getPrenotazioniFutureAula(Aula aula) {
        return soloFuture(prenotazioni.perAula(aula));
    }

    /**
     * @brief Restituisce le prenotazioni del docente che iniziano dopo l'istante attuale (FI2.6).
     * @param[in] docente Il docente da controllare.
     * @return Le prenotazioni future del docente, ordinate; lista vuota se non ce ne sono.
     */
    @Override
    public List<Prenotazione> getPrenotazioniFutureDocente(Docente docente) {
        return soloFuture(prenotazioni.perDocente(docente));
    }

    /**
     * @brief Cancella le occorrenze future della serie e salva l'archivio (FI3.14, A9).
     * @param[in] occorrenza Un'occorrenza della serie.
     * @throws ArchivioException Se il salvataggio non riesce; la cancellazione resta in memoria.
     * @pre occorrenza.isRicorrente()
     */
    @Override
    public void eliminaOccorrenzeFuture(Prenotazione occorrenza) throws ArchivioException {
        // la selezione si ripete qui con l'orologio di questo momento (A9)
        prenotazioni.rimuoviTutte(getOccorrenzeFuture(occorrenza));
        salva();
    }

    // tiene solo le prenotazioni future rispetto all'orologio (A9); la usano le
    // cancellazioni di aule e docenti e le letture che precedono la conferma
    private List<Prenotazione> soloFuture(List<Prenotazione> elenco) {
        LocalDateTime adesso = adesso();
        return elenco.stream().filter(p -> p.isFutura(adesso)).collect(Collectors.toList());
    }

    /**
     * @brief Dice se l'ultimo salvataggio è fallito e ci sono modifiche solo in memoria.
     *
     * Non fa parte delle interfacce per ruolo: la usa solo App alla chiusura
     * della finestra.
     *
     * @return true se ci sono modifiche non ancora salvate, false altrimenti.
     */
    public boolean haModificheNonSalvate() {
        return modificheNonSalvate;
    }

    /**
     * @brief Salva l'intero archivio con il contenuto attuale dei tre registri (FI4.1).
     *
     * È chiamato al termine di ogni operazione che modifica i dati e da App alla
     * chiusura, se ci sono modifiche non salvate. Crea un DatiArchivio con i tre
     * registri e lo passa ad Archivio.salva.
     *
     * @throws ArchivioException Se il salvataggio non riesce (FI4.5); i dati in
     *         memoria non cambiano.
     * @post Se non viene lanciata l'eccezione haModificheNonSalvate() restituisce
     *       false; altrimenti restituisce true.
     */
    public void salva() throws ArchivioException {
        DatiArchivio dati = new DatiArchivio(aule.getAule(), docenti.getDocenti(),
                prenotazioni.getPrenotazioni());
        try {
            archivio.salva(dati);
            modificheNonSalvate = false;
        } catch (ArchivioException e) {
            // la modifica resta in memoria: la riscriverà il prossimo salvataggio (FI4.5)
            modificheNonSalvate = true;
            throw e;
        }
    }

    // istante attuale secondo l'orologio ricevuto nel costruttore
    private LocalDateTime adesso() {
        return LocalDateTime.now(orologio);
    }

    // rifiuta un inizio che non è successivo all'istante attuale (A10)
    private void verificaInizioFuturo(FasciaOraria fascia) {
        if (!fascia.getInizioCompleto().isAfter(adesso())) {
            throw new DatiNonValidiException("Data",
                    "La data e l'ora di inizio devono essere successive al momento attuale");
        }
    }
}
