package it.unisa.diem.softeng.gruppo4.interfaccia;

import it.unisa.diem.softeng.gruppo4.modello.DatiNonValidiException;
import it.unisa.diem.softeng.gruppo4.modello.Docente;
import it.unisa.diem.softeng.gruppo4.modello.FasciaOraria;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

/**
 * @brief Conversione tra il testo dei campi dell'interfaccia e i valori del modello.
 *
 * Non dipende da JavaFX, quindi si può provare con semplici test. Gli errori
 * di formato vengono segnalati con DatiNonValidiException, come le altre
 * violazioni dei vincoli (IU3).
 */
public final class FormatoCampi {

    // formati di data e ora mostrati all'impiegato; in lettura l'ora accetta anche
    // una sola cifra (9:30), ma sempre con i due punti e i minuti a due cifre
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter LETTURA_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter LETTURA_ORA =
            DateTimeFormatter.ofPattern("H:mm").withResolverStyle(ResolverStyle.STRICT);

    private FormatoCampi() {
        // contiene solo metodi statici
    }

    /**
     * @brief Legge un testo obbligatorio, ad esempio il valore di una ricerca (UC5 2b, UC10 2a).
     * @param[in] testo Il testo inserito dall'impiegato.
     * @param[in] campo Nome del campo come appare nell'interfaccia, ad esempio "Cerca".
     * @return Il testo senza spazi iniziali e finali.
     * @throws DatiNonValidiException Se il testo è null o vuoto dopo aver tolto gli
     *         spazi, con un messaggio come "Il valore da cercare non può essere vuoto".
     */
    public static String leggiTesto(String testo, String campo) {
        if (testo == null || testo.trim().isEmpty()) {
            throw new DatiNonValidiException(campo, "Il valore da cercare non può essere vuoto");
        }
        return testo.trim();
    }

    /**
     * @brief Legge un numero intero da un campo di testo.
     *
     * Si usa per piano e capienza del modulo dell'aula. Gli spazi iniziali e
     * finali vengono ignorati.
     *
     * @param[in] testo Il testo inserito dall'impiegato.
     * @param[in] campo Nome del campo come appare nell'interfaccia, ad esempio "Piano".
     * @return Il numero letto.
     * @throws DatiNonValidiException Se il testo è vuoto o non è un numero intero,
     *         con un messaggio come "Il piano deve essere un numero intero".
     */
    public static int leggiIntero(String testo, String campo) {
        try {
            return Integer.parseInt(testo.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new DatiNonValidiException(campo, soggetto(campo) + " deve essere un numero intero");
        }
    }

    /**
     * @brief Legge un numero intero maggiore di zero da un campo di testo (UC5 2a, UC11 3a).
     *
     * Si usa solo per la capienza minima delle ricerche. La capienza del modulo
     * dell'aula si legge con leggiIntero, perché la regola "maggiore di zero" la
     * verifica Aula. Nella ricerca delle aule disponibili un campo capienza
     * minima vuoto non viene letto e vale 0 (nessun filtro).
     *
     * @param[in] testo Il testo inserito dall'impiegato.
     * @param[in] campo Nome del campo come appare nell'interfaccia, ad esempio "Capienza minima".
     * @return Il numero letto, maggiore di zero.
     * @throws DatiNonValidiException Se il testo è vuoto, non è un numero intero o non è
     *         maggiore di zero, con un messaggio come "La capienza minima deve essere un
     *         numero intero maggiore di zero".
     */
    public static int leggiInteroPositivo(String testo, String campo) {
        String messaggio = soggetto(campo) + " deve essere un numero intero maggiore di zero";
        int valore;
        try {
            valore = Integer.parseInt(testo.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new DatiNonValidiException(campo, messaggio);
        }
        if (valore <= 0) {
            throw new DatiNonValidiException(campo, messaggio);
        }
        return valore;
    }

    /**
     * @brief Legge un orario nel formato hh:mm, 24 ore (IU7).
     * @param[in] testo Il testo inserito dall'impiegato, ad esempio "09:30".
     * @param[in] campo Nome del campo, ad esempio "Ora di inizio".
     * @return L'orario letto.
     * @throws DatiNonValidiException Se il testo è vuoto o non è un orario valido nel
     *         formato hh:mm.
     */
    public static LocalTime leggiOra(String testo, String campo) {
        try {
            return LocalTime.parse(testo.trim(), LETTURA_ORA);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new DatiNonValidiException(campo,
                    soggetto(campo) + " deve essere un orario nel formato hh:mm, ad esempio 09:30");
        }
    }

    /**
     * @brief Scrive una data nel formato gg/mm/aaaa.
     * @param[in] data La data da scrivere.
     * @return La data formattata, ad esempio "07/03/2027".
     * @pre data non è null.
     */
    public static String formattaData(LocalDate data) {
        return data.format(FORMATO_DATA);
    }

    /**
     * @brief Scrive un orario nel formato hh:mm.
     * @param[in] ora L'orario da scrivere.
     * @return L'orario formattato, ad esempio "09:30".
     * @pre ora non è null.
     */
    public static String formattaOra(LocalTime ora) {
        return ora.format(FORMATO_ORA);
    }

    /**
     * @brief Legge una data nel formato gg/mm/aaaa, l'inverso di formattaData.
     *
     * Le date si scelgono con il calendario (IU7); questa lettura serve a
     * ordinare correttamente le colonne delle tabelle che mostrano le date
     * come testo.
     *
     * @param[in] testo Il testo da leggere, ad esempio "07/03/2027".
     * @param[in] campo Nome del campo, ad esempio "Data".
     * @return La data letta.
     * @throws DatiNonValidiException Se il testo è vuoto o non è una data valida nel
     *         formato gg/mm/aaaa.
     */
    public static LocalDate leggiData(String testo, String campo) {
        try {
            return LocalDate.parse(testo.trim(), LETTURA_DATA);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new DatiNonValidiException(campo,
                    soggetto(campo) + " deve essere nel formato gg/mm/aaaa");
        }
    }

    /**
     * @brief Scrive l'orario di una fascia nel formato hh:mm–hh:mm, usato nelle tabelle.
     * @param[in] fascia La fascia oraria.
     * @return L'orario formattato, ad esempio "08:30–10:30".
     * @pre fascia non è null.
     */
    public static String formattaOrario(FasciaOraria fascia) {
        return formattaOra(fascia.getInizio()) + "–" + formattaOra(fascia.getFine());
    }

    /**
     * @brief Scrive cognome e nome di un docente, come compaiono nelle tabelle delle prenotazioni.
     * @param[in] docente Il docente, di solito Prenotazione.getDatiDocente().
     * @return Cognome e nome, ad esempio "Rossi Mario".
     * @pre docente non è null.
     */
    public static String formattaDocente(Docente docente) {
        return docente.getCognome() + " " + docente.getNome();
    }

    // soggetto della frase d'errore a partire dal nome del campo:
    // "Piano" -> "Il piano", "Capienza minima" -> "La capienza minima", "Ora di fine" -> "L'ora di fine"
    private static String soggetto(String campo) {
        String minuscolo = campo.substring(0, 1).toLowerCase(Locale.ITALIAN) + campo.substring(1);
        if ("aeiou".indexOf(minuscolo.charAt(0)) >= 0) {
            return "L'" + minuscolo;
        }
        String primaParola = minuscolo.split(" ")[0];
        return (primaParola.endsWith("a") ? "La " : "Il ") + minuscolo;
    }
}
