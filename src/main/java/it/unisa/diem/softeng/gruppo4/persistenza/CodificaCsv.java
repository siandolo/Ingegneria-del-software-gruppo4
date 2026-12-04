package it.unisa.diem.softeng.gruppo4.persistenza;

import java.util.List;

/**
 * @brief Funzioni per comporre e scomporre le righe dei file CSV dell'archivio.
 *
 * I campi che contengono il separatore, le virgolette o un a capo vengono
 * racchiusi tra virgolette e le virgolette interne vengono raddoppiate, così
 * qualsiasi testo inserito dall'impiegato si rilegge uguale.
 */
public final class CodificaCsv {

    /**
     * @brief Separatore dei campi, lo stesso usato da Excel nelle impostazioni italiane.
     */
    public static final char SEPARATORE = ';';

    private CodificaCsv() {
        // contiene solo metodi statici
    }

    /**
     * @brief Compone una riga CSV a partire dai campi.
     * @param[in] campi I valori dei campi, nell'ordine delle colonne.
     * @return La riga, senza carattere di a capo finale.
     * @pre campi non è null e non contiene valori null.
     * @post scomponiRiga(componiRiga(campi)) restituisce campi uguali a quelli di partenza.
     */
    public static String componiRiga(List<String> campi) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Scompone una riga CSV nei suoi campi (operazione inversa di componiRiga).
     * @param[in] riga La riga letta dal file.
     * @return I valori dei campi, senza virgolette di delimitazione.
     * @throws IllegalArgumentException Se le virgolette della riga non sono bilanciate.
     * @pre riga non è null.
     */
    public static List<String> scomponiRiga(String riga) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
