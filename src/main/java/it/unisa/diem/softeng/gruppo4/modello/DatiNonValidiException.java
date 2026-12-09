
package it.unisa.diem.softeng.gruppo4.modello;

/**
 * @brief Segnala che un dato inserito non rispetta un vincolo.
 *
 * Porta con sé il nome del campo errato, come appare nell'interfaccia, e il
 * vincolo da rispettare, così l'impiegato sa cosa correggere (IU3).
 * È non controllata perché le entità verificano le proprie invarianti nei
 * costruttori e nei metodi di modifica: una violazione è un errore dei dati in
 * ingresso, non un problema dell'ambiente. L'interfaccia la cattura comunque
 * in modo esplicito per mostrare il messaggio.
 */
public class DatiNonValidiException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * @brief Nome del campo come lo vede l'impiegato, ad esempio "Capienza".
     */
    private final String campo;

    /**
     * @brief Crea l'eccezione per un campo e un vincolo.
     * @param[in] campo Nome del campo errato come appare nell'interfaccia (es. "Capienza").
     * @param[in] messaggio Vincolo da rispettare (es. "La capienza deve essere un
     *            numero intero maggiore di zero").
     * @post getCampo() restituisce campo e getMessage() restituisce messaggio.
     */
    public DatiNonValidiException(String campo, String messaggio) {
        super(messaggio);
        this.campo = campo;
    }

    /**
     * @brief Restituisce il nome del campo che non rispetta il vincolo.
     * @return Il nome del campo, come appare nell'interfaccia.
     */
    public String getCampo() {
        return campo;
    }
}
