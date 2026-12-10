package it.unisa.diem.softeng.gruppo4.modello;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PrenotazioneTest {

    private static final LocalDate GIORNO = LocalDate.of(2027, 3, 3);

    private Aula a101;
    private Aula b001;
    private Docente rossi;
    private Docente bianchi;

    @BeforeEach
    public void setUp() {
        a101 = new Aula("A101", "Aula 101", "Edificio A", 1, 120);
        b001 = new Aula("B001", "Aula Magna", "Edificio B", 0, 300);
        rossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        bianchi = new Docente("a.bianchi@unisa.it", "Anna", "Bianchi");
    }

    private Prenotazione lezione(Aula aula, Docente docente, String inizio, String fine) {
        FasciaOraria f = new FasciaOraria(GIORNO, LocalTime.parse(inizio), LocalTime.parse(fine));
        return new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Analisi I", f);
    }

    @Test
    public void testPrenotazioneSingola() {
        Prenotazione p = lezione(a101, rossi, "09:00", "11:00");
        assertSame(a101, p.getAula());
        assertSame(rossi, p.getDocente());
        assertEquals(TipoAttivita.LEZIONE, p.getTipo());
        assertEquals("Analisi I", p.getDenominazione());
        assertFalse(p.isRicorrente());
    }

    @Test
    public void testCampiObbligatori() {
        FasciaOraria f = new FasciaOraria(GIORNO, LocalTime.of(9, 0), LocalTime.of(10, 0));
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> new Prenotazione(null, rossi, TipoAttivita.LEZIONE, "Analisi I", f));
        assertEquals("Aula", e.getCampo());
        e = assertThrows(DatiNonValidiException.class,
                () -> new Prenotazione(a101, rossi, TipoAttivita.LEZIONE, " ", f));
        assertEquals("Denominazione", e.getCampo());
        e = assertThrows(DatiNonValidiException.class,
                () -> new Prenotazione(a101, rossi, null, "Analisi I", f));
        assertEquals("Tipo", e.getCampo());
    }

    @Test
    public void testOccorrenzaDiSerie() {
        FasciaOraria f = new FasciaOraria(GIORNO, LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione p = new Prenotazione(a101, rossi, TipoAttivita.LEZIONE, "Analisi I", f,
                "serie1", LocalDate.of(2027, 5, 26));
        assertTrue(p.isRicorrente());
        assertTrue(p.appartieneAllaSerie("serie1"));
        assertFalse(p.appartieneAllaSerie("serie2"));
    }

    @Test
    public void testDataDiTermineDellaSerie() {
        FasciaOraria f = new FasciaOraria(GIORNO, LocalTime.of(9, 0), LocalTime.of(11, 0));
        // la data di termine non può venire prima della data
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> new Prenotazione(a101, rossi, TipoAttivita.LEZIONE, "Analisi I", f, "serie1",
                        GIORNO.minusDays(1)));
        assertEquals("Ripeti fino al", e.getCampo());
        // manca la data di termine
        assertThrows(DatiNonValidiException.class,
                () -> new Prenotazione(a101, rossi, TipoAttivita.LEZIONE, "Analisi I", f, "serie1", null));
    }

    @Test
    public void testFuturaEConclusa() {
        Prenotazione p = lezione(a101, rossi, "09:00", "10:00");
        assertTrue(p.isFutura(LocalDateTime.of(2027, 3, 3, 8, 59)));
        // se inizia proprio adesso non è futura
        assertFalse(p.isFutura(LocalDateTime.of(2027, 3, 3, 9, 0)));
        assertFalse(p.isConclusa(LocalDateTime.of(2027, 3, 3, 9, 30)));
        assertTrue(p.isConclusa(LocalDateTime.of(2027, 3, 3, 10, 0)));
    }

    @Test
    public void testConflittoStessaAula() {
        Prenotazione p = lezione(a101, rossi, "09:00", "11:00");
        assertTrue(p.confliggeCon(lezione(a101, bianchi, "10:00", "12:00")));
    }

    @Test
    public void testConflittoStessoDocente() {
        Prenotazione p = lezione(a101, rossi, "09:00", "11:00");
        assertTrue(p.confliggeCon(lezione(b001, rossi, "10:00", "12:00")));
    }

    @Test
    public void testNessunConflitto() {
        Prenotazione p = lezione(a101, rossi, "09:00", "11:00");
        assertFalse(p.confliggeCon(lezione(b001, bianchi, "09:00", "11:00")));
        assertFalse(p.confliggeCon(lezione(a101, rossi, "11:00", "13:00")));
    }

    @Test
    public void testDatiDelDocente() {
        Prenotazione passata = lezione(a101, rossi, "09:00", "10:00");
        Prenotazione futura = lezione(a101, rossi, "11:00", "12:00");
        passata.congelaDatiDocente();
        rossi.modifica("mario.rossi@unisa.it", "Mario", "Rossi");
        // la passata tiene l'e-mail di prima, l'altra mostra quella nuova
        assertEquals("m.rossi@unisa.it", passata.getDatiDocente().getEmail());
        assertEquals("mario.rossi@unisa.it", futura.getDatiDocente().getEmail());
    }

    @Test
    public void testRipristinaDatiStorici() {
        Prenotazione p = lezione(a101, rossi, "09:00", "10:00");
        Docente storico = new Docente("vecchia@unisa.it", "Mario", "Rossi");
        p.ripristinaDatiDocenteStorici(storico);
        assertSame(storico, p.getDatiDocente());
    }

    @Test
    public void testToString() {
        assertEquals("03/03/2027 08:30–10:30, A101 – Aula 101, Rossi Mario, Analisi I",
                lezione(a101, rossi, "08:30", "10:30").toString());
    }
}
