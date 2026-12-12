package it.unisa.diem.softeng.gruppo4.interfaccia;

import it.unisa.diem.softeng.gruppo4.modello.Aula;
import it.unisa.diem.softeng.gruppo4.modello.DatiNonValidiException;
import it.unisa.diem.softeng.gruppo4.modello.Docente;
import it.unisa.diem.softeng.gruppo4.modello.FasciaOraria;
import it.unisa.diem.softeng.gruppo4.modello.TipoAttivita;
import it.unisa.diem.softeng.gruppo4.servizi.ArchivioException;
import it.unisa.diem.softeng.gruppo4.servizi.GestioneAule;
import it.unisa.diem.softeng.gruppo4.servizi.GestioneDocenti;
import it.unisa.diem.softeng.gruppo4.servizi.GestionePrenotazioni;
import it.unisa.diem.softeng.gruppo4.servizi.SovrapposizioneException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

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

    // nomi dei campi nei messaggi d'errore
    private static final String CAMPO_INIZIO = "Ora di inizio";
    private static final String CAMPO_FINE = "Ora di fine";
    // titoli delle finestre
    private static final String TITOLO_INSERITA = "Prenotazione inserita";
    private static final String TITOLO_SOVRAPPOSIZIONI = "Prenotazione non inserita: sovrapposizioni";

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
        sceltaAula.setItems(FXCollections.observableArrayList(aule.getAule()));
        sceltaDocente.setItems(FXCollections.observableArrayList(docenti.getDocenti()));
        sceltaTipo.setItems(FXCollections.observableArrayList(TipoAttivita.values()));
        campoFineSerie.setDisable(true);
        inserita = false;
    }

    /**
     * @brief Compila il modulo con un'aula e una fascia proposte (IU9).
     * @param[in] aula Aula da selezionare, oppure null per lasciare la scelta vuota.
     * @param[in] fascia Data e orari da inserire nei campi, oppure null per lasciarli vuoti.
     * @post I campi corrispondenti ai valori non null sono compilati e restano modificabili.
     */
    public void precompila(Aula aula, FasciaOraria fascia) {
        if (aula != null) {
            sceltaAula.setValue(aula);
        }
        if (fascia != null) {
            campoData.setValue(fascia.getData());
            campoInizio.setText(FormatoCampi.formattaOra(fascia.getInizio()));
            campoFine.setText(FormatoCampi.formattaOra(fascia.getFine()));
        }
    }

    /**
     * @brief Abilita o disabilita "Ripeti fino al" in base alla casella "Ripeti ogni settimana".
     */
    @FXML
    public void onRicorrenteCambiata() {
        campoFineSerie.setDisable(!casellaRicorrente.isSelected());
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
        boolean ricorrente = casellaRicorrente.isSelected();
        try {
            // il costruttore controlla che la fine segua l'inizio (FI3.4)
            FasciaOraria fascia = new FasciaOraria(campoData.getValue(),
                    FormatoCampi.leggiOra(campoInizio.getText(), CAMPO_INIZIO),
                    FormatoCampi.leggiOra(campoFine.getText(), CAMPO_FINE));
            int quante;
            if (ricorrente) {
                // con "Ripeti fino al" vuoto passa null: lo segnala la Segreteria
                quante = prenotazioni.inserisciPrenotazioneRicorrente(sceltaAula.getValue(),
                        sceltaDocente.getValue(), sceltaTipo.getValue(), campoDenominazione.getText(),
                        fascia, campoFineSerie.getValue()).size();
            } else {
                prenotazioni.inserisciPrenotazione(sceltaAula.getValue(), sceltaDocente.getValue(),
                        sceltaTipo.getValue(), campoDenominazione.getText(), fascia);
                quante = 1;
            }
            inserita = true;
            Dialoghi.mostraInformazione(TITOLO_INSERITA,
                    quante == 1 ? "Inserita 1 prenotazione" : "Inserite " + quante + " prenotazioni");
            chiudi();
        } catch (DatiNonValidiException e) {
            Dialoghi.mostraDatiNonValidi(e);
        } catch (SovrapposizioneException e) {
            // la finestra resta aperta: si può cambiare aula, orario o data e riprovare (IU4)
            Dialoghi.mostraPrenotazioni(TITOLO_SOVRAPPOSIZIONI, ricorrente
                    ? "Nessuna occorrenza della serie è stata inserita: le prenotazioni seguenti occupano "
                            + "la stessa aula o lo stesso docente in una delle date."
                    : "La prenotazione non è stata inserita: le prenotazioni seguenti occupano la stessa "
                            + "aula o lo stesso docente nella stessa fascia oraria.", e.getConflitti());
        } catch (ArchivioException e) {
            // le prenotazioni sono in memoria: la finestra si chiude per non inserirle due volte (FI4.5)
            inserita = true;
            Dialoghi.mostraSalvataggioNonRiuscito(e.getMessage());
            chiudi();
        }
    }

    /**
     * @brief Chiude la finestra senza inserire nulla.
     */
    @FXML
    public void onAnnulla() {
        chiudi();
    }

    /**
     * @brief Dice se con questa finestra è stata inserita almeno una prenotazione.
     * @return true se almeno una prenotazione è in memoria, anche se il salvataggio
     *         non è riuscito; false altrimenti.
     */
    public boolean isInserita() {
        return inserita;
    }

    // chiude la finestra modale
    private void chiudi() {
        ((Stage) campoDenominazione.getScene().getWindow()).close();
    }
}
