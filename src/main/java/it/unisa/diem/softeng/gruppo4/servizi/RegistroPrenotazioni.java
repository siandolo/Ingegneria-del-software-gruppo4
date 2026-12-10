package it.unisa.diem.softeng.gruppo4.servizi;

import it.unisa.diem.softeng.gruppo4.modello.Aula;
import it.unisa.diem.softeng.gruppo4.modello.Docente;
import it.unisa.diem.softeng.gruppo4.modello.FasciaOraria;
import it.unisa.diem.softeng.gruppo4.modello.Prenotazione;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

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

    // ordine di tutti gli elenchi: data e ora (FI3.10); a parità di fascia decide
    // il codice dell'aula, così l'ordine non dipende dall'ordine di inserimento
    private static final Comparator<Prenotazione> PER_FASCIA =
            Comparator.comparing(Prenotazione::getFascia)
                    .thenComparing(p -> p.getAula().getCodice(), String.CASE_INSENSITIVE_ORDER);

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
        // prima si cercano tutti i conflitti, poi si aggiunge: tutto o niente (FI3.9)
        Set<Prenotazione> conflitti = new LinkedHashSet<>();
        for (Prenotazione nuova : nuove) {
            conflitti.addAll(trovaConflitti(nuova));
        }
        if (!conflitti.isEmpty()) {
            throw new SovrapposizioneException(ordinate(conflitti));
        }
        prenotazioni.addAll(nuove);
    }

    /**
     * @brief Trova le prenotazioni esistenti in conflitto con una nuova (FI3.7, FI3.8).
     * @param[in] nuova La prenotazione da controllare.
     * @return Le prenotazioni in conflitto, ordinate per fascia; lista vuota se non ce ne sono.
     * @pre nuova non è null.
     */
    public List<Prenotazione> trovaConflitti(Prenotazione nuova) {
        return prenotazioni.stream()
                .filter(p -> p.confliggeCon(nuova))
                .sorted(PER_FASCIA)
                .collect(Collectors.toList());
    }

    /**
     * @brief Dice se un'aula non ha prenotazioni sovrapposte a una fascia (FI3.1).
     * @param[in] aula L'aula da controllare.
     * @param[in] fascia La fascia oraria richiesta.
     * @return true se nessuna prenotazione dell'aula si sovrappone alla fascia, false altrimenti.
     * @pre aula e fascia non sono null.
     */
    public boolean isAulaLibera(Aula aula, FasciaOraria fascia) {
        return prenotazioni.stream()
                .noneMatch(p -> p.getAula() == aula && p.getFascia().siSovrapponeA(fascia));
    }

    /**
     * @brief Rimuove una prenotazione.
     * @param[in] p La prenotazione da rimuovere.
     * @post p non è più presente nell'elenco; le altre occorrenze della sua serie restano (FI3.13).
     */
    public void rimuovi(Prenotazione p) {
        prenotazioni.remove(p);
    }

    /**
     * @brief Rimuove più prenotazioni in un colpo solo.
     * @param[in] prenotazioni Le prenotazioni da rimuovere.
     * @post Nessuna delle prenotazioni indicate è più presente nell'elenco.
     */
    public void rimuoviTutte(Collection<Prenotazione> prenotazioni) {
        // confronto per identità: due prenotazioni diverse possono avere gli stessi dati
        Set<Prenotazione> daRimuovere = Collections.newSetFromMap(new IdentityHashMap<>());
        daRimuovere.addAll(prenotazioni);
        this.prenotazioni.removeIf(daRimuovere::contains);
    }

    /**
     * @brief Restituisce tutte le prenotazioni (FI3.10).
     * @return Una nuova lista con tutte le prenotazioni, ordinate per data e ora di inizio.
     */
    public List<Prenotazione> getPrenotazioni() {
        return ordinate(prenotazioni);
    }

    /**
     * @brief Restituisce le prenotazioni di un'aula (FI3.11).
     * @param[in] aula L'aula scelta.
     * @return Le prenotazioni dell'aula, ordinate per data e ora di inizio.
     */
    public List<Prenotazione> perAula(Aula aula) {
        return prenotazioni.stream()
                .filter(p -> p.getAula() == aula)
                .sorted(PER_FASCIA)
                .collect(Collectors.toList());
    }

    /**
     * @brief Restituisce le prenotazioni di cui un docente è responsabile (FI3.12).
     * @param[in] docente Il docente scelto.
     * @return Le prenotazioni del docente, ordinate per data e ora di inizio.
     */
    public List<Prenotazione> perDocente(Docente docente) {
        return prenotazioni.stream()
                .filter(p -> p.getDocente() == docente)
                .sorted(PER_FASCIA)
                .collect(Collectors.toList());
    }

    /**
     * @brief Restituisce tutte le occorrenze di una serie ricorrente.
     * @param[in] idSerie Identificativo della serie.
     * @return Le occorrenze presenti, ordinate per data; lista vuota se non ce ne sono.
     */
    public List<Prenotazione> occorrenzeDellaSerie(String idSerie) {
        return prenotazioni.stream()
                .filter(p -> p.appartieneAllaSerie(idSerie))
                .sorted(PER_FASCIA)
                .collect(Collectors.toList());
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
        // prima per aula, poi per docente: in ogni ordine due prenotazioni della stessa
        // risorsa nello stesso giorno sono vicine
        List<Prenotazione> perAula = new ArrayList<>(prenotazioni);
        perAula.sort(Comparator.comparing((Prenotazione p) -> p.getAula().getCodice(),
                String.CASE_INSENSITIVE_ORDER).thenComparing(Prenotazione::getFascia));
        verificaOrdinate(perAula, Prenotazione::getAula);

        List<Prenotazione> perDocente = new ArrayList<>(prenotazioni);
        perDocente.sort(Comparator.comparing((Prenotazione p) -> p.getDocente().getEmail(),
                String.CASE_INSENSITIVE_ORDER).thenComparing(Prenotazione::getFascia));
        verificaOrdinate(perDocente, Prenotazione::getDocente);

        this.prenotazioni.clear();
        this.prenotazioni.addAll(prenotazioni);
    }

    // scorre prenotazioni ordinate per risorsa e fascia. Tra le precedenti della
    // stessa risorsa e dello stesso giorno basta ricordare quella che finisce più
    // tardi: se la successiva si sovrappone a una di loro, si sovrappone anche a quella
    private static void verificaOrdinate(List<Prenotazione> ordinate,
            Function<Prenotazione, Object> risorsa) throws SovrapposizioneException {
        Prenotazione piuLunga = null;
        for (Prenotazione p : ordinate) {
            boolean stessoGruppo = piuLunga != null
                    && risorsa.apply(piuLunga) == risorsa.apply(p)
                    && piuLunga.getFascia().getData().equals(p.getFascia().getData());
            if (stessoGruppo && piuLunga.getFascia().siSovrapponeA(p.getFascia())) {
                throw new SovrapposizioneException(ordinate(Arrays.asList(piuLunga, p)));
            }
            if (!stessoGruppo || p.getFascia().getFine().isAfter(piuLunga.getFascia().getFine())) {
                piuLunga = p;
            }
        }
    }

    // copia ordinata per data e ora
    private static List<Prenotazione> ordinate(Collection<Prenotazione> elenco) {
        List<Prenotazione> copia = new ArrayList<>(elenco);
        copia.sort(PER_FASCIA);
        return copia;
    }
}
