package it.unisa.diem.softeng.gruppo4.interfaccia;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.softeng.gruppo4.modello.DatiNonValidiException;
import it.unisa.diem.softeng.gruppo4.modello.Docente;
import it.unisa.diem.softeng.gruppo4.modello.FasciaOraria;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

// FormatoCampi non usa JavaFX e si può provare come le altre classi
public class FormatoCampiTest {

    @Test
    public void testLeggiTesto() {
        assertEquals("ross", FormatoCampi.leggiTesto(" ross ", "Cerca"));
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> FormatoCampi.leggiTesto("  ", "Cerca"));
        assertEquals("Il valore da cercare non può essere vuoto", e.getMessage());
    }

    @Test
    public void testLeggiIntero() {
        assertEquals(-1, FormatoCampi.leggiIntero("-1", "Piano"));
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> FormatoCampi.leggiIntero("primo", "Piano"));
        assertEquals("Il piano deve essere un numero intero", e.getMessage());
    }

    @Test
    public void testLeggiInteroPositivo() {
        assertEquals(1, FormatoCampi.leggiInteroPositivo("1", "Capienza minima"));
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> FormatoCampi.leggiInteroPositivo("0", "Capienza minima"));
        assertEquals("La capienza minima deve essere un numero intero maggiore di zero", e.getMessage());
    }

    @Test
    public void testLeggiOra() {
        assertEquals(LocalTime.of(9, 30), FormatoCampi.leggiOra("09:30", "Ora di inizio"));
        assertEquals(LocalTime.of(9, 30), FormatoCampi.leggiOra("9:30", "Ora di inizio"));
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> FormatoCampi.leggiOra("9.30", "Ora di inizio"));
        assertEquals("Ora di inizio", e.getCampo());
        assertThrows(DatiNonValidiException.class, () -> FormatoCampi.leggiOra("25:00", "Ora di fine"));
    }

    @Test
    public void testLeggiData() {
        assertEquals(LocalDate.of(2027, 3, 7), FormatoCampi.leggiData("07/03/2027", "Data"));
        assertThrows(DatiNonValidiException.class, () -> FormatoCampi.leggiData("31/02/2027", "Data"));
    }

    @Test
    public void testFormattazioni() {
        assertEquals("07/03/2027", FormatoCampi.formattaData(LocalDate.of(2027, 3, 7)));
        assertEquals("09:05", FormatoCampi.formattaOra(LocalTime.of(9, 5)));
        assertEquals("08:30–10:30", FormatoCampi.formattaOrario(
                new FasciaOraria(LocalDate.of(2027, 3, 3), LocalTime.of(8, 30), LocalTime.of(10, 30))));
        Docente rossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        assertEquals("Rossi Mario", FormatoCampi.formattaDocente(rossi));
    }
}
