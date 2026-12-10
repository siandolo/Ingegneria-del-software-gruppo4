package it.unisa.diem.softeng.gruppo4.servizi;

import it.unisa.diem.softeng.gruppo4.modello.Aula;
import it.unisa.diem.softeng.gruppo4.modello.DatiNonValidiException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @brief Elenco in memoria delle aule.
 *
 * Garantisce l'unicità del codice e offre le ricerche per nome, per codice e
 * per capienza minima e l'elenco ordinato per codice. Non conosce le prenotazioni né l'archivio.
 *
 * @invariant Non ci sono due aule con lo stesso codice, senza distinguere
 *            maiuscole e minuscole (FI1.2).
 */
public class RegistroAule {

    private final List<Aula> aule = new ArrayList<>();

    // i codici sono unici senza distinguere maiuscole e minuscole, quindi l'ordine
    // li confronta allo stesso modo (A15)
    private static final Comparator<Aula> PER_CODICE =
            Comparator.comparing(Aula::getCodice, String.CASE_INSENSITIVE_ORDER);

    /**
     * @brief Aggiunge un'aula all'elenco.
     *
     * L'unicità si controlla sul codice già ripulito dagli spazi dal costruttore di Aula.
     *
     * @param[in] aula L'aula da aggiungere.
     * @throws DatiNonValidiException Se un'aula con lo stesso codice è già presente
     *         (campo "Codice") (FI1.2).
     * @pre aula non è null.
     * @post Se l'eccezione viene lanciata l'elenco non è modificato.
     */
    public void aggiungi(Aula aula) {
        if (cercaPerCodice(aula.getCodice()).isPresent()) {
            throw new DatiNonValidiException("Codice",
                    "Esiste già un'aula con il codice " + aula.getCodice());
        }
        aule.add(aula);
    }

    /**
     * @brief Rimuove un'aula dall'elenco.
     * @param[in] aula L'aula da rimuovere.
     * @post L'aula non è più presente nell'elenco; se non c'era, l'elenco non cambia.
     */
    public void rimuovi(Aula aula) {
        aule.remove(aula);
    }

    /**
     * @brief Cerca le aule il cui nome contiene un testo, senza distinguere
     *        maiuscole e minuscole (FI1.9, A3).
     * @param[in] testo Testo da cercare nel nome.
     * @return Le aule trovate, ordinate per codice; lista vuota se non ce ne sono.
     */
    public List<Aula> cercaPerNome(String testo) {
        return aule.stream()
                .filter(a -> a.nomeContiene(testo))
                .sorted(PER_CODICE)
                .collect(Collectors.toList());
    }

    /**
     * @brief Cerca un'aula per codice (FI1.10, A3).
     *
     * Il confronto ignora gli spazi iniziali e finali e non distingue maiuscole
     * e minuscole (Aula.haCodice).
     *
     * @param[in] codice Il codice completo da cercare.
     * @return L'aula con quel codice, oppure un Optional vuoto se non c'è.
     */
    public Optional<Aula> cercaPerCodice(String codice) {
        return aule.stream().filter(a -> a.haCodice(codice)).findFirst();
    }

    /**
     * @brief Cerca le aule con capienza maggiore o uguale a un valore (FI1.11).
     *
     * Con capienzaMinima uguale a 0 restituisce tutte le aule: così la usa anche
     * la ricerca delle aule disponibili quando la capienza minima non è indicata.
     *
     * @param[in] capienzaMinima Capienza minima richiesta, maggiore o uguale a 0.
     * @return Le aule trovate, ordinate per codice; lista vuota se non ce ne sono.
     */
    public List<Aula> cercaPerCapienzaMinima(int capienzaMinima) {
        return aule.stream()
                .filter(a -> a.getCapienza() >= capienzaMinima)
                .sorted(PER_CODICE)
                .collect(Collectors.toList());
    }

    /**
     * @brief Restituisce tutte le aule (FI1.8).
     * @return Una nuova lista con tutte le aule, ordinate per codice (A15).
     */
    public List<Aula> getAule() {
        List<Aula> elenco = new ArrayList<>(aule);
        elenco.sort(PER_CODICE);
        return elenco;
    }

    /**
     * @brief Sostituisce il contenuto dell'elenco, usato al caricamento dell'archivio.
     * @param[in] aule Le aule lette dall'archivio.
     * @pre aule non è null e non contiene codici ripetuti.
     * @post L'elenco contiene esattamente le aule indicate.
     */
    public void ripristina(List<Aula> aule) {
        this.aule.clear();
        this.aule.addAll(aule);
    }
}
