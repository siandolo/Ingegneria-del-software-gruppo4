package it.unisa.diem.softeng.gruppo4.modello;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * @brief Intervallo di tempo all'interno di un giorno, occupato da una prenotazione.
 *
 * È un valore immutabile: comprende l'ora di inizio ed esclude l'ora di fine
 * (A4). Racchiude in un solo punto la regola della sovrapposizione, usata sia
 * nella ricerca delle aule disponibili sia nel controllo delle prenotazioni.
 * Le fasce si ordinano per data, poi per ora di inizio, poi per ora di fine.
 *
 * @invariant data, inizio e fine non sono nulli.
 * @invariant fine è successiva a inizio, nello stesso giorno (A4).
 */
public final class FasciaOraria implements Comparable<FasciaOraria> {

    private final LocalDate data;
    private final LocalTime inizio;
    private final LocalTime fine;

    /**
     * @brief Crea una fascia oraria nel giorno indicato.
     * @param[in] data Giorno della fascia.
     * @param[in] inizio Ora di inizio (compresa).
     * @param[in] fine Ora di fine (esclusa), successiva all'ora di inizio.
     * @throws DatiNonValidiException Se data è null (campo "Data"), se inizio è null
     *         (campo "Ora di inizio"), se fine è null o non è successiva a inizio
     *         (campo "Ora di fine") (FI3.4).
     * @post La fascia rispetta tutte le invarianti della classe.
     */
    public FasciaOraria(LocalDate data, LocalTime inizio, LocalTime fine) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il giorno della fascia.
     * @return La data della fascia.
     */
    public LocalDate getData() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'ora di inizio.
     * @return L'ora di inizio, compresa nella fascia.
     */
    public LocalTime getInizio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'ora di fine.
     * @return L'ora di fine, esclusa dalla fascia.
     */
    public LocalTime getFine() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce data e ora di inizio insieme.
     * @return L'istante di inizio della fascia.
     */
    public LocalDateTime getInizioCompleto() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce data e ora di fine insieme.
     * @return L'istante di fine della fascia.
     */
    public LocalDateTime getFineCompleta() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Dice se questa fascia si sovrappone a un'altra (A4).
     *
     * Due fasce si sovrappongono se hanno la stessa data e
     * inizio < altra.fine e altra.inizio < fine: una fascia che finisce alle
     * 11:00 non si sovrappone a una che inizia alle 11:00.
     *
     * @param[in] altra La fascia da confrontare.
     * @return true se le due fasce hanno almeno un istante in comune, false altrimenti.
     * @pre altra non è null.
     */
    public boolean siSovrapponeA(FasciaOraria altra) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Dice se un istante cade nella fascia (usato per lo stato "occupata adesso").
     * @param[in] istante L'istante da controllare.
     * @return true se inizio <= istante < fine nel giorno della fascia, false altrimenti.
     * @pre istante non è null.
     */
    public boolean contiene(LocalDateTime istante) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la stessa fascia spostata di un certo numero di settimane (A5).
     *
     * Serve a generare le occorrenze di una prenotazione ricorrente.
     *
     * @param[in] settimane Numero di settimane di cui spostare la data.
     * @return Una nuova fascia con la data spostata e gli stessi orari.
     * @post Questa fascia non è modificata.
     */
    public FasciaOraria spostaDiSettimane(int settimane) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Confronta due fasce per data, poi per ora di inizio, poi per ora di fine.
     * @param[in] altra La fascia da confrontare.
     * @return Un valore negativo, zero o positivo se questa fascia viene prima,
     *         coincide o viene dopo altra.
     * @pre altra non è null.
     */
    @Override
    public int compareTo(FasciaOraria altra) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Confronta due fasce per valore.
     * @param[in] o L'oggetto da confrontare.
     * @return true se o è una FasciaOraria con stessa data, stesso inizio e stessa fine.
     */
    @Override
    public boolean equals(Object o) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Calcola il codice hash coerente con equals.
     * @return Il codice hash ricavato da data, inizio e fine.
     */
    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la fascia in forma leggibile.
     * @return Una stringa nella forma "gg/mm/aaaa hh:mm–hh:mm".
     */
    @Override
    public String toString() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
