package it.unisa.diem.softeng.gruppo4.servizi;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.softeng.gruppo4.modello.Aula;
import it.unisa.diem.softeng.gruppo4.modello.DatiNonValidiException;
import java.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class RegistroAuleTest {

    private RegistroAule registro;
    private Aula a101;
    private Aula b001;

    @BeforeEach
    public void setUp() {
        registro = new RegistroAule();
        a101 = new Aula("A101", "Aula 101", "Edificio A", 1, 120);
        b001 = new Aula("B001", "Aula Magna", "Edificio B", 0, 300);
        // inserite non in ordine
        registro.aggiungi(b001);
        registro.aggiungi(a101);
    }

    @Test
    public void testElencoOrdinatoPerCodice() {
        assertEquals(Arrays.asList(a101, b001), registro.getAule());
    }

    @Test
    public void testCodiceDuplicato() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> registro.aggiungi(new Aula("a101", "Altra aula", "Edificio C", 2, 30)));
        assertEquals("Codice", e.getCampo());
        assertEquals(2, registro.getAule().size());
    }

    @Test
    public void testRimuovi() {
        registro.rimuovi(b001);
        assertEquals(Arrays.asList(a101), registro.getAule());
    }

    @Test
    public void testCercaPerNome() {
        assertEquals(Arrays.asList(a101, b001), registro.cercaPerNome("aula"));
        assertEquals(Arrays.asList(b001), registro.cercaPerNome("magna"));
        assertTrue(registro.cercaPerNome("laboratorio").isEmpty());
    }

    @Test
    public void testCercaPerCodice() {
        assertSame(a101, registro.cercaPerCodice("a101").get());
        assertFalse(registro.cercaPerCodice("A10").isPresent());
    }

    @Test
    public void testCercaPerCapienza() {
        assertEquals(Arrays.asList(a101, b001), registro.cercaPerCapienzaMinima(120));
        assertEquals(Arrays.asList(b001), registro.cercaPerCapienzaMinima(121));
    }
}
