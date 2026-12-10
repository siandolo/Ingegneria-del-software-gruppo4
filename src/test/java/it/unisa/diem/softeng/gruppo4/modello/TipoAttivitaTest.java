package it.unisa.diem.softeng.gruppo4.modello;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class TipoAttivitaTest {

    @Test
    public void testEtichette() {
        assertEquals(4, TipoAttivita.values().length);
        assertEquals("Lezione", TipoAttivita.LEZIONE.getEtichetta());
        assertEquals("Esame", TipoAttivita.ESAME.toString());
        assertEquals("Seminario", TipoAttivita.SEMINARIO.toString());
        assertEquals("Altro", TipoAttivita.ALTRO.toString());
    }

    @Test
    public void testValueOf() {
        // nel file si salva il nome della costante
        assertEquals(TipoAttivita.ESAME, TipoAttivita.valueOf("ESAME"));
        assertThrows(IllegalArgumentException.class, () -> TipoAttivita.valueOf("Esame"));
    }
}
