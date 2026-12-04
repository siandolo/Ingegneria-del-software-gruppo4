package it.unisa.diem.softeng.gruppo4.modello;

/**
 * @brief Tipi di attività che si possono svolgere in un'aula prenotata.
 *
 * La lista è fissa (ED5, A11): i casi non previsti rientrano in ALTRO e sono
 * descritti dalla denominazione dell'attività.
 */
public enum TipoAttivita {

    /**
     * @brief Lezione di un insegnamento.
     */
    LEZIONE("Lezione"),

    /**
     * @brief Esame scritto o orale.
     */
    ESAME("Esame"),

    /**
     * @brief Seminario o incontro aperto.
     */
    SEMINARIO("Seminario"),

    /**
     * @brief Qualsiasi altra attività, descritta dalla denominazione.
     */
    ALTRO("Altro");

    // testo mostrato all'impiegato
    private final String etichetta;

    /**
     * @brief Associa a ogni tipo il testo da mostrare.
     * @param[in] etichetta Testo mostrato nell'interfaccia.
     */
    private TipoAttivita(String etichetta) {
        this.etichetta = etichetta;
    }

    /**
     * @brief Restituisce il testo con cui il tipo compare nell'interfaccia.
     * @return L'etichetta del tipo, ad esempio "Lezione".
     */
    public String getEtichetta() {
        return etichetta;
    }

    /**
     * @brief Restituisce l'etichetta, così le ComboBox mostrano direttamente il testo corretto.
     * @return L'etichetta del tipo.
     */
    @Override
    public String toString() {
        return etichetta;
    }
}
