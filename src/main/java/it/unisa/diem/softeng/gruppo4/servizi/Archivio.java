package it.unisa.diem.softeng.gruppo4.servizi;

/**
 * @brief Archivio persistente di aule, docenti e prenotazioni.
 *
 * L'interfaccia è definita qui, nello strato dei servizi, e implementata nello
 * strato di persistenza: così la logica applicativa non dipende dal formato
 * dei file (NF11 resta soddisfatto da qualunque implementazione su file
 * locale) e nei test si può usare un archivio finto in memoria (NF10).
 */
public interface Archivio {

    /**
     * @brief Legge l'intero archivio (FI4.2).
     * @return I dati letti; se l'archivio non esiste ancora, dati vuoti (FI4.3).
     * @throws ArchivioException Se l'archivio esiste ma non è leggibile o è
     *         danneggiato (FI4.4).
     * @post Il contenuto salvato non è modificato: un'implementazione può al più
     *       completare un salvataggio rimasto interrotto, mai riscrivere un
     *       archivio danneggiato.
     */
    DatiArchivio carica() throws ArchivioException;

    /**
     * @brief Salva l'intero archivio, sostituendo quello precedente (FI4.1, NF4).
     * @param[in] dati I dati da salvare.
     * @throws ArchivioException Se il salvataggio non riesce (FI4.5).
     * @pre dati non è null.
     * @post Se non viene lanciata l'eccezione l'archivio è salvato e una
     *       successiva carica() restituisce gli stessi dati.
     */
    void salva(DatiArchivio dati) throws ArchivioException;
}
