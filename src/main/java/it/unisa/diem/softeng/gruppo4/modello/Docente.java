package it.unisa.diem.softeng.gruppo4.modello;

import java.util.Comparator;

/**
 * @brief Docente che può essere responsabile di una prenotazione.
 *
 * Conserva i dati del docente (ED2) e ne controlla la validità. Tutti i dati,
 * compresa l'e-mail, sono modificabili (A7), quindi l'identità è quella
 * dell'oggetto e equals e hashCode non sono ridefiniti; l'unicità dell'e-mail è
 * garantita da RegistroDocenti.
 *
 * @invariant nome e cognome non sono nulli né vuoti e non hanno spazi iniziali o finali.
 * @invariant L'e-mail ha un formato valido secondo isEmailValida (A13).
 */
public class Docente {

    /**
     * @brief Ordina i docenti per cognome e, a parità di cognome, per nome,
     *        senza distinguere maiuscole e minuscole (FI2.8).
     */
    public static final Comparator<Docente> ORDINE_ALFABETICO =
            Comparator.comparing(Docente::getCognome, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(Docente::getNome, String.CASE_INSENSITIVE_ORDER);

    // e-mail istituzionale, usata anche per cercare il docente (A2)
    private String email;
    private String nome;
    private String cognome;

    /**
     * @brief Crea un docente con i dati indicati.
     *
     * I testi vengono salvati senza spazi iniziali e finali.
     *
     * @param[in] email E-mail istituzionale del docente.
     * @param[in] nome Nome del docente.
     * @param[in] cognome Cognome del docente.
     * @throws DatiNonValidiException Se l'e-mail non ha un formato valido (campo
     *         "E-mail") o se nome o cognome sono nulli o vuoti (campi "Nome",
     *         "Cognome") (FI2.3).
     * @post Il docente rispetta tutte le invarianti della classe.
     */
    public Docente(String email, String nome, String cognome) {
        aggiorna(email, nome, cognome);
    }

    /**
     * @brief Restituisce l'e-mail istituzionale del docente.
     * @return L'e-mail del docente.
     */
    public String getEmail() {
        return email;
    }

    /**
     * @brief Restituisce il nome del docente.
     * @return Il nome del docente.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce il cognome del docente.
     * @return Il cognome del docente.
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * @brief Aggiorna tutti i dati del docente (FI2.4).
     *
     * Tutti i valori vengono verificati prima di modificare l'oggetto: o cambia
     * tutto o non cambia niente. L'unicità della nuova e-mail non è controllata
     * qui ma da RegistroDocenti.
     *
     * @param[in] email Nuova e-mail istituzionale.
     * @param[in] nome Nuovo nome.
     * @param[in] cognome Nuovo cognome.
     * @throws DatiNonValidiException Se l'e-mail non ha un formato valido o se nome
     *         o cognome sono nulli o vuoti.
     * @post Se non viene lanciata l'eccezione il docente ha i nuovi dati;
     *       altrimenti non è modificato.
     */
    public void modifica(String email, String nome, String cognome) {
        aggiorna(email, nome, cognome);
    }

    /**
     * @brief Crea una copia dei dati attuali, non collegata all'elenco dei docenti.
     *
     * Serve a conservare nelle prenotazioni passate i dati che il docente aveva
     * quando si sono svolte (A7).
     *
     * @return Un nuovo docente con la stessa e-mail, lo stesso nome e lo stesso cognome.
     * @post Le modifiche successive a questo docente non cambiano la copia.
     */
    public Docente copia() {
        return new Docente(email, nome, cognome);
    }

    /**
     * @brief Dice se il docente ha l'e-mail indicata (A3).
     *
     * Il confronto ignora gli spazi iniziali e finali di email e non distingue
     * maiuscole e minuscole.
     *
     * @param[in] email E-mail da confrontare (può essere null).
     * @return true se l'e-mail coincide con quella del docente, false altrimenti.
     */
    public boolean haEmail(String email) {
        return Testi.uguali(this.email, email);
    }

    /**
     * @brief Dice se il cognome contiene il testo indicato, senza distinguere
     *        maiuscole e minuscole (A3).
     * @param[in] testo Testo da cercare nel cognome.
     * @return true se il cognome contiene il testo, false altrimenti.
     */
    public boolean cognomeContiene(String testo) {
        return Testi.contiene(cognome, testo);
    }

    /**
     * @brief Verifica il formato di un'e-mail istituzionale secondo A13.
     *
     * L'e-mail è valida se non contiene spazi, contiene una sola @ con del testo
     * prima e dopo e la parte dopo la @ contiene almeno un punto. Non si verifica
     * che il dominio esista.
     *
     * @param[in] email E-mail da verificare (può essere null).
     * @return true se il formato è valido, false altrimenti (anche se email è null).
     */
    public static boolean isEmailValida(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        for (char c : email.toCharArray()) {
            if (Character.isWhitespace(c)) {
                return false;
            }
        }
        int chiocciola = email.indexOf('@');
        // una sola @, con del testo prima e dopo
        if (chiocciola <= 0 || chiocciola != email.lastIndexOf('@') || chiocciola == email.length() - 1) {
            return false;
        }
        return email.substring(chiocciola + 1).contains(".");
    }

    /**
     * @brief Restituisce i dati del docente in forma leggibile.
     * @return Una stringa nella forma "Cognome Nome (email)".
     */
    @Override
    public String toString() {
        return cognome + " " + nome + " (" + email + ")";
    }

    // usato dal costruttore e da modifica: prima tutti i controlli, poi le
    // assegnazioni, così o cambia tutto o non cambia niente
    private void aggiorna(String email, String nome, String cognome) {
        String emailPulita = email == null ? null : email.trim();
        if (!isEmailValida(emailPulita)) {
            throw new DatiNonValidiException("E-mail",
                    "L'e-mail deve avere un formato valido, ad esempio m.rossi@unisa.it");
        }
        String nomeValido = Testi.obbligatorio(nome, "Nome", "Il nome del docente non può essere vuoto");
        String cognomeValido = Testi.obbligatorio(cognome, "Cognome",
                "Il cognome del docente non può essere vuoto");
        this.email = emailPulita;
        this.nome = nomeValido;
        this.cognome = cognomeValido;
    }
}
