package it.unisa.diem.softeng.gruppo4.interfaccia;

import it.unisa.diem.softeng.gruppo4.modello.Aula;
import it.unisa.diem.softeng.gruppo4.modello.Docente;
import it.unisa.diem.softeng.gruppo4.modello.FasciaOraria;
import it.unisa.diem.softeng.gruppo4.modello.TipoAttivita;
import it.unisa.diem.softeng.gruppo4.servizi.GestioneAule;
import it.unisa.diem.softeng.gruppo4.servizi.GestioneDocenti;
import it.unisa.diem.softeng.gruppo4.servizi.GestionePrenotazioni;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;

/**
 * @brief Controller della finestra modale Nuova prenotazione (NuovaPrenotazione.fxml).
 *
 * Raccoglie i dati di una prenotazione singola o ricorrente: aula e docente si
 * scelgono da elenchi (IU6), la data con un calendario e gli orari nel formato
 * hh:mm (IU7). In caso di conflitto mostra le prenotazioni che si
 * sovrappongono (IU4) e lascia la finestra aperta.
 */
public class NuovaPrenotazioneController {

    private final GestionePrenotazioni prenotazioni;
    private final GestioneAule aule;
    private final GestioneDocenti docenti;

    // diventa true quando almeno una prenotazione è stata inserita
    private boolean inserita;

    @FXML
    private ComboBox<Aula> sceltaAula;
    @FXML
    private ComboBox<Docente> sceltaDocente;
    @FXML
    private ComboBox<TipoAttivita> sceltaTipo;
    @FXML
    private TextField campoDenominazione;
    @FXML
    private DatePicker campoData;
    @FXML
    private TextField campoInizio;
    @FXML
    private TextField campoFine;
    @FXML
    private CheckBox casellaRicorrente;
    // abilitato solo quando la casella "Ripeti ogni settimana" è selezionata
    @FXML
    private DatePicker campoFineSerie;

    /**
     * @brief Crea il controller con i servizi che gli servono.
     * @param[in] prenotazioni Operazioni sulle prenotazioni, per l'inserimento.
     * @param[in] aule Operazioni sulle aule, per riempire la scelta dell'aula.
     * @param[in] docenti Operazioni sui docenti, per riempire la scelta del docente.
     * @pre I parametri non sono null.
     */
    public NuovaPrenotazioneController(GestionePrenotazioni prenotazioni, GestioneAule aule,
            GestioneDocenti docenti) {
        this.prenotazioni = prenotazioni;
        this.aule = aule;
        this.docenti = docenti;
    }

    /**
     * @brief Prepara la finestra dopo il caricamento dell'FXML.
     *
     * Riempie le scelte di aula, docente e tipo di attività con i valori in
     * archivio e disabilita "Ripeti fino al".
     *
     * @post Il modulo è vuoto e isInserita() restituisce false.
     */
    public void initialize() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Compila il modulo con un'aula e una fascia proposte (IU9).
     * @param[in] aula Aula da selezionare, oppure null per lasciare la scelta vuota.
     * @param[in] fascia Data e orari da inserire nei campi, oppure null per lasciarli vuoti.
     * @post I campi corrispondenti ai valori non null sono compilati e restano modificabili.
     */
    public void precompila(Aula aula, FasciaOraria fascia) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Abilita o disabilita "Ripeti fino al" in base alla casella "Ripeti ogni settimana".
     */
    @FXML
    public void onRicorrenteCambiata() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Inserisce la prenotazione singola o la serie con i dati del modulo (FI3.2–FI3.9).
     *
     * Con "Ripeti ogni settimana" selezionato chiama
     * inserisciPrenotazioneRicorrente, passando null se "Ripeti fino al" è vuoto
     * (la Segreteria lo segnala sul campo "Ripeti fino al"); altrimenti
     * inserisciPrenotazione. Se un dato non è valido mostra il campo errato e il
     * vincolo (IU3); se c'è un conflitto mostra le prenotazioni in conflitto
     * (IU4); in entrambi i casi la finestra resta aperta. Se l'inserimento riesce
     * mostra l'esito con Dialoghi.mostraInformazione, ad esempio "Inserite 14
     * prenotazioni". Se il salvataggio non riesce le prenotazioni sono già in
     * memoria: imposta inserita a true, mostra l'errore con Dialoghi.mostraErrore
     * e chiude la finestra, così non si possono inserire una seconda volta (FI4.5).
     *
     * @post Se le prenotazioni sono state inserite, anche con salvataggio fallito,
     *       isInserita() restituisce true e la finestra si chiude.
     */
    @FXML
    public void onConferma() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Chiude la finestra senza inserire nulla.
     */
    @FXML
    public void onAnnulla() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Dice se con questa finestra è stata inserita almeno una prenotazione.
     * @return true se almeno una prenotazione è in memoria, anche se il salvataggio
     *         non è riuscito; false altrimenti.
     */
    public boolean isInserita() {
        throw new UnsupportedOperationException("Da implementare");
    }

    // chiude la finestra modale
    private void chiudi() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
