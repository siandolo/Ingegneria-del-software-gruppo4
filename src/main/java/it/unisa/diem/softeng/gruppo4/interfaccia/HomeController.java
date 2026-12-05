package it.unisa.diem.softeng.gruppo4.interfaccia;

import javafx.fxml.FXML;

/**
 * @brief Controller della schermata iniziale (Home.fxml).
 *
 * Mostra il titolo e i tre pulsanti che portano alle sezioni Aule, Docenti e
 * Prenotazioni, ognuna raggiungibile con un solo clic (IU1).
 */
public class HomeController {

    private final Navigatore navigatore;

    /**
     * @brief Crea il controller.
     * @param[in] navigatore Il navigatore usato per cambiare schermata.
     * @pre navigatore non è null.
     */
    public HomeController(Navigatore navigatore) {
        this.navigatore = navigatore;
    }

    /**
     * @brief Apre la scheda delle aule.
     * @post La finestra principale mostra la scheda Aule.
     */
    @FXML
    public void onAule() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Apre la scheda dei docenti.
     * @post La finestra principale mostra la scheda Docenti.
     */
    @FXML
    public void onDocenti() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Apre la scheda delle prenotazioni.
     * @post La finestra principale mostra la scheda Prenotazioni.
     */
    @FXML
    public void onPrenotazioni() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
