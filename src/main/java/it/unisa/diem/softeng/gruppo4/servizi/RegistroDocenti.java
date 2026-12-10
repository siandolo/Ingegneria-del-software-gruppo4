package it.unisa.diem.softeng.gruppo4.servizi;

import it.unisa.diem.softeng.gruppo4.modello.DatiNonValidiException;
import it.unisa.diem.softeng.gruppo4.modello.Docente;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @brief Elenco in memoria dei docenti.
 *
 * Garantisce l'unicità dell'e-mail e offre le ricerche per cognome e per
 * e-mail e l'elenco in ordine alfabetico. Non conosce le prenotazioni né l'archivio.
 *
 * @invariant Non ci sono due docenti con la stessa e-mail, senza distinguere
 *            maiuscole e minuscole (FI2.2).
 */
public class RegistroDocenti {

    private final List<Docente> docenti = new ArrayList<>();

    /**
     * @brief Aggiunge un docente all'elenco.
     *
     * L'unicità si controlla sull'e-mail già ripulita dagli spazi dal costruttore di Docente.
     *
     * @param[in] docente Il docente da aggiungere.
     * @throws DatiNonValidiException Se l'e-mail è già usata da un altro docente
     *         (campo "E-mail") (FI2.2).
     * @pre docente non è null.
     * @post Se l'eccezione viene lanciata l'elenco non è modificato.
     */
    public void aggiungi(Docente docente) {
        verificaEmailDisponibile(docente.getEmail(), null);
        docenti.add(docente);
    }

    /**
     * @brief Rimuove un docente dall'elenco.
     * @param[in] docente Il docente da rimuovere.
     * @post Il docente non è più presente nell'elenco; se non c'era, l'elenco non cambia.
     */
    public void rimuovi(Docente docente) {
        docenti.remove(docente);
    }

    /**
     * @brief Cerca un docente per e-mail (FI2.10, A2, A3).
     *
     * Il confronto ignora gli spazi iniziali e finali e non distingue maiuscole
     * e minuscole (Docente.haEmail).
     *
     * @param[in] email L'e-mail completa da cercare.
     * @return Il docente con quell'e-mail, oppure un Optional vuoto se non c'è.
     */
    public Optional<Docente> cercaPerEmail(String email) {
        return docenti.stream().filter(d -> d.haEmail(email)).findFirst();
    }

    /**
     * @brief Verifica che un'e-mail non sia usata da un docente diverso da quello indicato.
     *
     * Si usa nella modifica di un docente, dove il docente stesso deve poter
     * conservare la propria e-mail (FI2.2). Il confronto ignora gli spazi
     * iniziali e finali e non distingue maiuscole e minuscole.
     *
     * @param[in] email L'e-mail da verificare.
     * @param[in] escluso Il docente da non considerare (può essere null).
     * @throws DatiNonValidiException Se un docente diverso da escluso ha già quell'e-mail
     *         (campo "E-mail").
     * @post L'elenco non è modificato.
     */
    public void verificaEmailDisponibile(String email, Docente escluso) {
        Optional<Docente> proprietario = cercaPerEmail(email);
        // il docente in modifica può tenere la propria e-mail
        if (proprietario.isPresent() && proprietario.get() != escluso) {
            throw new DatiNonValidiException("E-mail",
                    "L'e-mail " + email.trim() + " è già usata da un altro docente");
        }
    }

    /**
     * @brief Cerca i docenti il cui cognome contiene un testo, senza distinguere
     *        maiuscole e minuscole (FI2.9, A3).
     * @param[in] testo Testo da cercare nel cognome.
     * @return I docenti trovati, ordinati con Docente.ORDINE_ALFABETICO; lista vuota se non ce ne sono.
     */
    public List<Docente> cercaPerCognome(String testo) {
        return docenti.stream()
                .filter(d -> d.cognomeContiene(testo))
                .sorted(Docente.ORDINE_ALFABETICO)
                .collect(Collectors.toList());
    }

    /**
     * @brief Restituisce tutti i docenti (FI2.8).
     * @return Una nuova lista con tutti i docenti, in ordine alfabetico per cognome e nome.
     */
    public List<Docente> getDocenti() {
        List<Docente> elenco = new ArrayList<>(docenti);
        elenco.sort(Docente.ORDINE_ALFABETICO);
        return elenco;
    }

    /**
     * @brief Sostituisce il contenuto dell'elenco, usato al caricamento dell'archivio.
     * @param[in] docenti I docenti letti dall'archivio.
     * @pre docenti non è null e non contiene e-mail ripetute.
     * @post L'elenco contiene esattamente i docenti indicati.
     */
    public void ripristina(List<Docente> docenti) {
        this.docenti.clear();
        this.docenti.addAll(docenti);
    }
}
