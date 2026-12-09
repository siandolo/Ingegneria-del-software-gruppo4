package it.unisa.diem.softeng.gruppo4.modello;

import java.util.Locale;

// controlli sui testi usati da tutte le entità del package: così la regola
// "campo obbligatorio, senza spazi iniziali e finali" è scritta una volta sola
final class Testi {

    private Testi() {
        // contiene solo metodi statici
    }

    // restituisce il valore senza spazi iniziali e finali, oppure lancia
    // l'eccezione sul campo indicato se il valore è null o vuoto
    static String obbligatorio(String valore, String campo, String messaggio) {
        if (valore == null || valore.trim().isEmpty()) {
            throw new DatiNonValidiException(campo, messaggio);
        }
        return valore.trim();
    }

    // confronto senza maiuscole e minuscole e senza spazi iniziali e finali (A3)
    static boolean uguali(String valore, String cercato) {
        return cercato != null && valore.equalsIgnoreCase(cercato.trim());
    }

    // dice se valore contiene cercato, senza distinguere maiuscole e minuscole (A3)
    static boolean contiene(String valore, String cercato) {
        return cercato != null
                && valore.toLowerCase(Locale.ROOT).contains(cercato.trim().toLowerCase(Locale.ROOT));
    }
}
