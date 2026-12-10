package it.unisa.diem.softeng.gruppo4.persistenza;

import java.util.ArrayList;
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

    // delimitano i campi che contengono caratteri speciali
    private static final char VIRGOLETTE = '"';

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
        StringBuilder riga = new StringBuilder();
        for (int i = 0; i < campi.size(); i++) {
            if (i > 0) {
                riga.append(SEPARATORE);
            }
            riga.append(codificaCampo(campi.get(i)));
        }
        return riga.toString();
    }

    /**
     * @brief Scompone una riga CSV nei suoi campi (operazione inversa di componiRiga).
     * @param[in] riga La riga letta dal file.
     * @return I valori dei campi, senza virgolette di delimitazione.
     * @throws IllegalArgumentException Se le virgolette della riga non sono bilanciate.
     * @pre riga non è null.
     */
    public static List<String> scomponiRiga(String riga) {
        List<String> campi = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean traVirgolette = false;
        // true subito dopo le virgolette di chiusura: può seguire solo il separatore
        boolean chiuso = false;
        for (int i = 0; i < riga.length(); i++) {
            char c = riga.charAt(i);
            if (traVirgolette) {
                if (c != VIRGOLETTE) {
                    campo.append(c);
                } else if (i + 1 < riga.length() && riga.charAt(i + 1) == VIRGOLETTE) {
                    // virgolette raddoppiate: sono un carattere del testo
                    campo.append(VIRGOLETTE);
                    i++;
                } else {
                    traVirgolette = false;
                    chiuso = true;
                }
            } else if (c == SEPARATORE) {
                campi.add(campo.toString());
                campo.setLength(0);
                chiuso = false;
            } else if (c == VIRGOLETTE && campo.length() == 0 && !chiuso) {
                traVirgolette = true;
            } else if (c == VIRGOLETTE || chiuso) {
                throw new IllegalArgumentException("virgolette non bilanciate");
            } else {
                campo.append(c);
            }
        }
        if (traVirgolette) {
            throw new IllegalArgumentException("virgolette non bilanciate");
        }
        campi.add(campo.toString());
        return campi;
    }

    // racchiude il campo tra virgolette solo se serve, raddoppiando quelle interne
    private static String codificaCampo(String campo) {
        boolean speciale = campo.indexOf(SEPARATORE) >= 0 || campo.indexOf(VIRGOLETTE) >= 0
                || campo.indexOf('\n') >= 0 || campo.indexOf('\r') >= 0;
        if (!speciale) {
            return campo;
        }
        return VIRGOLETTE + campo.replace("\"", "\"\"") + VIRGOLETTE;
    }
}
