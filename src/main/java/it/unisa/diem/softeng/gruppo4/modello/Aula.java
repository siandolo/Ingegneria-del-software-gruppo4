package it.unisa.diem.softeng.gruppo4.modello;

/**
 * @brief Aula del dipartimento che può essere prenotata.
 *
 * Conserva i dati dell'aula (ED1) e ne controlla la validità. Le prenotazioni
 * tengono un riferimento a questo stesso oggetto, quindi una modifica dei dati
 * vale subito per tutte le prenotazioni dell'aula (FI1.12). L'unicità del
 * codice è garantita da RegistroAule, per questo equals e hashCode non sono
 * ridefiniti.
 *
 * @invariant codice, nome ed edificio non sono nulli né vuoti e non hanno spazi
 *            iniziali o finali.
 * @invariant capienza > 0.
 * @invariant Il codice non cambia mai (A7).
 */
public class Aula {

    private final String codice;
    private String nome;
    private String edificio;
    /**
     * @brief Piano dell'aula: 0 è il piano terra, i valori negativi sono piani interrati (A12).
     */
    private int piano;
    private int capienza;

    /**
     * @brief Crea un'aula con i dati indicati.
     *
     * I testi vengono salvati senza spazi iniziali e finali.
     *
     * @param[in] codice Codice identificativo dell'aula.
     * @param[in] nome Nome dell'aula.
     * @param[in] edificio Edificio in cui si trova l'aula.
     * @param[in] piano Piano dell'aula (0 piano terra, negativo se interrato).
     * @param[in] capienza Numero di posti, maggiore di zero.
     * @throws DatiNonValidiException Se codice, nome o edificio sono nulli o vuoti
     *         (campi "Codice", "Nome", "Edificio") o se la capienza non è maggiore
     *         di zero (campo "Capienza") (FI1.3).
     * @post L'aula rispetta tutte le invarianti della classe.
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) {
        this.codice = Testi.obbligatorio(codice, "Codice", "Il codice dell'aula non può essere vuoto");
        aggiorna(nome, edificio, piano, capienza);
    }

    /**
     * @brief Restituisce il codice dell'aula.
     * @return Il codice, che non cambia mai.
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * @return Il nome dell'aula.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     * @return Il nome dell'edificio.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Restituisce il piano dell'aula.
     * @return Il piano: 0 piano terra, negativo se interrato.
     */
    public int getPiano() {
        return piano;
    }

    /**
     * @brief Restituisce la capienza dell'aula.
     * @return Il numero di posti, sempre maggiore di zero.
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Aggiorna tutti i dati dell'aula tranne il codice (FI1.4).
     *
     * Tutti i valori vengono verificati prima di modificare l'oggetto: o cambia
     * tutto o non cambia niente.
     *
     * @param[in] nome Nuovo nome.
     * @param[in] edificio Nuovo edificio.
     * @param[in] piano Nuovo piano.
     * @param[in] capienza Nuova capienza, maggiore di zero.
     * @throws DatiNonValidiException Se nome o edificio sono nulli o vuoti o se la
     *         capienza non è maggiore di zero.
     * @post Se non viene lanciata l'eccezione l'aula ha i nuovi dati e lo stesso
     *       codice; altrimenti l'aula non è modificata.
     */
    public void modifica(String nome, String edificio, int piano, int capienza) {
        aggiorna(nome, edificio, piano, capienza);
    }

    /**
     * @brief Dice se l'aula ha il codice indicato (A3, FI1.2).
     *
     * Il confronto ignora gli spazi iniziali e finali di codice e non distingue
     * maiuscole e minuscole.
     *
     * @param[in] codice Codice da confrontare (può essere null).
     * @return true se il codice coincide con quello dell'aula, false altrimenti.
     */
    public boolean haCodice(String codice) {
        return Testi.uguali(this.codice, codice);
    }

    /**
     * @brief Dice se il nome dell'aula contiene il testo indicato, senza distinguere
     *        maiuscole e minuscole (A3).
     * @param[in] testo Testo da cercare nel nome.
     * @return true se il nome contiene il testo, false altrimenti.
     */
    public boolean nomeContiene(String testo) {
        return Testi.contiene(nome, testo);
    }

    /**
     * @brief Restituisce codice e nome dell'aula, usati nelle ComboBox.
     * @return Una stringa nella forma "codice – nome".
     */
    @Override
    public String toString() {
        return codice + " – " + nome;
    }

    // usato dal costruttore e da modifica: prima tutti i controlli, poi le
    // assegnazioni, così o cambia tutto o non cambia niente
    private void aggiorna(String nome, String edificio, int piano, int capienza) {
        String nomeValido = Testi.obbligatorio(nome, "Nome", "Il nome dell'aula non può essere vuoto");
        String edificioValido = Testi.obbligatorio(edificio, "Edificio", "L'edificio non può essere vuoto");
        // il piano può essere qualsiasi intero, la capienza no (A12)
        if (capienza <= 0) {
            throw new DatiNonValidiException("Capienza",
                    "La capienza deve essere un numero intero maggiore di zero");
        }
        this.nome = nomeValido;
        this.edificio = edificioValido;
        this.piano = piano;
        this.capienza = capienza;
    }
}

