package it.unisa.diem.softeng.gruppo4.modello;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class DatiNonValidiExceptionTest {

    @Test
    public void testCampoEMessaggio() {
        DatiNonValidiException e = new DatiNonValidiException("Capienza", "La capienza deve essere positiva");
        assertEquals("Capienza", e.getCampo());
        assertEquals("La capienza deve essere positiva", e.getMessage());
    }
}
