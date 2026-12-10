package it.unisa.diem.softeng.gruppo4.persistenza;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

public class CodificaCsvTest {

    @Test
    public void testRigaSemplice() {
        List<String> campi = Arrays.asList("A101", "Aula 101", "Edificio A", "1", "120");
        assertEquals("A101;Aula 101;Edificio A;1;120", CodificaCsv.componiRiga(campi));
        assertEquals(campi, CodificaCsv.scomponiRiga("A101;Aula 101;Edificio A;1;120"));
    }

    @Test
    public void testCampoConPuntoEVirgola() {
        List<String> campi = Arrays.asList("ESAME", "Fisica II; scritto");
        assertEquals("ESAME;\"Fisica II; scritto\"", CodificaCsv.componiRiga(campi));
        assertEquals(campi, CodificaCsv.scomponiRiga("ESAME;\"Fisica II; scritto\""));
    }

    @Test
    public void testCampoConVirgolette() {
        List<String> campi = Arrays.asList("Seminario \"Sicurezza\"");
        assertEquals("\"Seminario \"\"Sicurezza\"\"\"", CodificaCsv.componiRiga(campi));
        assertEquals(campi, CodificaCsv.scomponiRiga(CodificaCsv.componiRiga(campi)));
    }

    @Test
    public void testCampiVuoti() {
        assertEquals(Arrays.asList("A", "", "B", ""), CodificaCsv.scomponiRiga("A;;B;"));
    }

    @Test
    public void testVirgoletteNonChiuse() {
        assertThrows(IllegalArgumentException.class, () -> CodificaCsv.scomponiRiga("A;\"Fisica II;B"));
    }
}
