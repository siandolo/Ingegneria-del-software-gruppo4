package it.unisa.diem.softeng.gruppo4.interfaccia;

import it.unisa.diem.softeng.gruppo4.modello.Aula;
import it.unisa.diem.softeng.gruppo4.modello.FasciaOraria;
import it.unisa.diem.softeng.gruppo4.servizi.GestioneAule;
import it.unisa.diem.softeng.gruppo4.servizi.GestioneDocenti;
import it.unisa.diem.softeng.gruppo4.servizi.GestionePrenotazioni;
import javafx.stage.Stage;

/**
 * @brief Passa da una schermata all'altra e apre la finestra di nuova prenotazione.
 *
 * Carica i file FXML con un FXMLLoader a cui imposta una controller factory:
 * ogni controller riceve nel costruttore solo le interfacce Gestione… che usa
 * e il navigatore, invece di crearsi da solo le proprie dipendenze. Riceve le
 * tre interfacce per ruolo, non la Segreteria: nessuna classe del package
 * interfaccia dipende da una classe concreta dei servizi.
 */
public class Navigatore {

    // i file FXML stanno in src/main/resources, nello stesso package di questa classe
    private static final String VISTA_HOME = "Home.fxml";
    private static final String VISTA_AULE = "Aule.fxml";
    private static final String VISTA_DOCENTI = "Docenti.fxml";
    private static final String VISTA_PRENOTAZIONI = "Prenotazioni.fxml";
    private static final String VISTA_NUOVA_PRENOTAZIONE = "NuovaPrenotazione.fxml";

    // finestra principale, di cui si sostituisce il contenuto
    private final Stage stage;
    // servizi da passare ai controller, ognuno solo a chi lo usa
    private final GestioneAule aule;
    private final GestioneDocenti docenti;
    private final GestionePrenotazioni prenotazioni;

    /**
     * @brief Crea il navigatore per la finestra principale.
     * @param[in] stage La finestra principale dell'applicazione.
     * @param[in] aule Operazioni sulle aule.
     * @param[in] docenti Operazioni sui docenti.
     * @param[in] prenotazioni Operazioni sulle prenotazioni.
     * @pre Nessun parametro è null.
     */
    public Navigatore(Stage stage, GestioneAule aule, GestioneDocenti docenti,
            GestionePrenotazioni prenotazioni) {
        this.stage = stage;
        this.aule = aule;
        this.docenti = docenti;
        this.prenotazioni = prenotazioni;
    }

    /**
     * @brief Mostra la schermata iniziale con i pulsanti Docenti, Aule e Prenotazioni (IU1).
     * @post La finestra principale mostra Home.fxml.
     */
    public void mostraHome() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra la scheda delle aule.
     * @post La finestra principale mostra Aule.fxml con l'elenco aggiornato.
     */
    public void mostraAule() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra la scheda dei docenti.
     * @post La finestra principale mostra Docenti.fxml con l'elenco aggiornato.
     */
    public void mostraDocenti() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra la scheda delle prenotazioni.
     * @post La finestra principale mostra Prenotazioni.fxml con l'elenco aggiornato.
     */
    public void mostraPrenotazioni() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Apre la finestra modale di nuova prenotazione e attende che venga chiusa.
     *
     * Se aula e fascia sono indicate, il modulo è già compilato con quei dati
     * (IU9); con valori null il modulo è vuoto.
     *
     * @param[in] aulaProposta Aula da proporre, oppure null.
     * @param[in] fasciaProposta Data e orario da proporre, oppure null.
     * @return true se è stata inserita almeno una prenotazione, false se la
     *         finestra è stata chiusa senza inserire nulla.
     */
    public boolean apriNuovaPrenotazione(Aula aulaProposta, FasciaOraria fasciaProposta) {
        throw new UnsupportedOperationException("Da implementare");
    }

    // fabbrica passata a FXMLLoader.setControllerFactory: crea il controller
    // richiesto con le sole interfacce che usa
    private Object creaController(Class<?> tipo) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
