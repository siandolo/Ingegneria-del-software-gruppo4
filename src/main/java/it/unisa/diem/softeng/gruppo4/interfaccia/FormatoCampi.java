package it.unisa.diem.softeng.gruppo4.interfaccia;

import it.unisa.diem.softeng.gruppo4.modello.DatiNonValidiException;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * @brief Conversione tra il testo dei campi dell'interfaccia e i valori del modello.
 *
 * Non dipende da JavaFX, quindi si può provare con semplici test. Gli errori
 * di formato vengono segnalati con DatiNonValidiException, come le altre
 * violazioni dei vincoli (IU3).
 */
public final class FormatoCampi {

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
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Scrive una data nel formato gg/mm/aaaa.
     * @param[in] data La data da scrivere.
     * @return La data formattata, ad esempio "07/03/2027".
     * @pre data non è null.
     */
    public static String formattaData(LocalDate data) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Scrive un orario nel formato hh:mm.
     * @param[in] ora L'orario da scrivere.
     * @return L'orario formattato, ad esempio "09:30".
     * @pre ora non è null.
     */
    public static String formattaOra(LocalTime ora) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
