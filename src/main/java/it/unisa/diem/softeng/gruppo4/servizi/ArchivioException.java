package it.unisa.diem.softeng.gruppo4.servizi;

/**
 * @brief Segnala che l'archivio non si può leggere o salvare (FI4.4, FI4.5).
 *
 * Il messaggio è pensato per essere mostrato all'impiegato e indica, quando
 * possibile, il file e la riga che hanno causato il problema.
 */
public class ArchivioException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * @brief Crea l'eccezione con un messaggio.
     * @param[in] messaggio Descrizione del problema.
     */
    public ArchivioException(String messaggio) {
        super(messaggio);
    }

    /**
     * @brief Crea l'eccezione con un messaggio e l'errore che l'ha causata.
     * @param[in] messaggio Descrizione del problema.
     * @param[in] causa Errore originale, ad esempio una IOException.
     */
    public ArchivioException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
