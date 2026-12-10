package it.unisa.diem.softeng.gruppo4.modello;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

public class FasciaOrariaTest {

    private static final LocalDate GIORNO = LocalDate.of(2027, 3, 3);

    private FasciaOraria fascia(String inizio, String fine) {
        return new FasciaOraria(GIORNO, LocalTime.parse(inizio), LocalTime.parse(fine));
    }

    @Test
    public void testCreazione() {
        FasciaOraria f = fascia("08:30", "10:30");
        assertEquals(GIORNO, f.getData());
        assertEquals(LocalDateTime.of(2027, 3, 3, 8, 30), f.getInizioCompleto());
        assertEquals(LocalDateTime.of(2027, 3, 3, 10, 30), f.getFineCompleta());
    }

    @Test
    public void testDatiMancanti() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> new FasciaOraria(null, LocalTime.of(9, 0), LocalTime.of(10, 0)));
        assertEquals("Data", e.getCampo());
        e = assertThrows(DatiNonValidiException.class, () -> new FasciaOraria(GIORNO, LocalTime.of(9, 0), null));
        assertEquals("Ora di fine", e.getCampo());
    }

    @Test
    public void testFineDopoInizio() {
        assertThrows(DatiNonValidiException.class, () -> fascia("10:00", "10:00"));
        assertThrows(DatiNonValidiException.class, () -> fascia("10:00", "09:00"));
        assertEquals(LocalTime.of(10, 1), fascia("10:00", "10:01").getFine());
    }

    @Test
    public void testSovrapposizioni() {
        FasciaOraria f = fascia("09:00", "11:00");
        assertTrue(f.siSovrapponeA(fascia("10:00", "12:00")));
        assertTrue(f.siSovrapponeA(fascia("09:30", "10:00")));
        assertTrue(f.siSovrapponeA(fascia("08:00", "12:00")));
        // 9-11 e 11-13 non si sovrappongono
        assertFalse(f.siSovrapponeA(fascia("11:00", "13:00")));
        assertFalse(fascia("11:00", "13:00").siSovrapponeA(f));
        // stesso orario ma altro giorno
        FasciaOraria domani = new FasciaOraria(GIORNO.plusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0));
        assertFalse(f.siSovrapponeA(domani));
    }

    @Test
    public void testContiene() {
        FasciaOraria f = fascia("09:00", "11:00");
        assertTrue(f.contiene(LocalDateTime.of(2027, 3, 3, 9, 0)));
        assertTrue(f.contiene(LocalDateTime.of(2027, 3, 3, 10, 30)));
        assertFalse(f.contiene(LocalDateTime.of(2027, 3, 3, 11, 0)));
    }

    @Test
    public void testSpostaDiSettimane() {
        FasciaOraria f = fascia("08:30", "10:30");
        assertEquals(LocalDate.of(2027, 3, 10), f.spostaDiSettimane(1).getData());
        assertEquals(LocalTime.of(8, 30), f.spostaDiSettimane(1).getInizio());
        assertEquals(GIORNO, f.getData());
    }

    @Test
    public void testCompareTo() {
        assertTrue(fascia("09:00", "10:00").compareTo(fascia("10:00", "11:00")) < 0);
        assertTrue(fascia("09:00", "10:00").compareTo(fascia("09:00", "11:00")) < 0);
        assertEquals(0, fascia("09:00", "10:00").compareTo(fascia("09:00", "10:00")));
    }

    @Test
    public void testEquals() {
        assertEquals(fascia("09:00", "10:00"), fascia("09:00", "10:00"));
        assertEquals(fascia("09:00", "10:00").hashCode(), fascia("09:00", "10:00").hashCode());
        assertNotEquals(fascia("09:00", "10:00"), fascia("09:00", "11:00"));
    }

    @Test
    public void testToString() {
        assertEquals("03/03/2027 08:30–10:30", fascia("08:30", "10:30").toString());
    }
}
