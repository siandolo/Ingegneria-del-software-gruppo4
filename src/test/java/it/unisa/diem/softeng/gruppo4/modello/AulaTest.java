package it.unisa.diem.softeng.gruppo4.modello;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class AulaTest {

    private Aula aula;

    @BeforeEach
    public void setUp(){aula=new Aula("A101", "Aula 101", "Edificio A", 1, 120);}

    @Test
    public void testCreazione(){
        assertEquals("A101", aula.getCodice());
        assertEquals("Aula 101", aula.getNome());
        assertEquals("Edificio A", aula.getEdificio());
        assertEquals(1, aula.getPiano());
        assertEquals(120, aula.getCapienza());
    }

    @Test
    public void testSpaziTolti(){
        Aula a=new Aula(" A102 ", " Aula 102", "Edificio A ", 1, 80);

        assertEquals("A102", a.getCodice());
        assertEquals("Aula 102", a.getNome());
        assertEquals("Edificio A", a.getEdificio());
        assertEquals(1, a.getPiano());
        assertEquals(80, a.getCapienza());
    }

    @Test
    public void testCampiobbligatori(){
        DatiNonValidiException e=assertThrows(DatiNonValidiException.class,
                ()->new Aula("", "Aula", "Edificio", 0, 10));
        assertEquals("Codice", e.getCampo());
        e= assertThrows(DatiNonValidiException.class, ()->new Aula("A1", " ", "Edificio", 0, 10));
        assertEquals("Nome", e.getCampo());
        e=assertThrows(DatiNonValidiException.class, ()->new Aula("A1", "Aula", null, 0, 10));
        assertEquals("Edificio", e.getCampo());
    }

    @Test
    public void testCapienza(){
        DatiNonValidiException e=assertThrows(DatiNonValidiException.class,
                ()->new Aula("A1", "Aula", "Edificio", 0, 0));
        assertEquals("Capienza", e.getCampo());
        assertThrows(DatiNonValidiException.class, ()->new Aula("A1", "Aula", "Edificio", 0, -5));
        assertEquals(1, new Aula("A1", "Aula", "Edificio", 0, 1).getCapienza());
    }

    @Test
    public void testPianoNegativo(){
        assertEquals(-1, new Aula("LAB2", "Laboratorio", "Edificio C", -1, 60).getPiano());
    }

    @Test
    public void testModifica(){
        aula.modifica("Aula Magna", "Edificio B", 0, 300);
        assertEquals("A101", aula.getCodice());
        assertEquals("Aula Magna", aula.getNome());
        assertEquals(300, aula.getCapienza());
    }

    @Test
    public void testModificaNonValida() {
        assertThrows(DatiNonValidiException.class, () -> aula.modifica("Nuovo nome", "Edificio B", 2, 0));
        // non cambia niente
        assertEquals("Aula 101", aula.getNome());
        assertEquals(120, aula.getCapienza());
    }

    @Test
    public void testHaCodice() {
        assertTrue(aula.haCodice("A101"));
        assertTrue(aula.haCodice(" a101 "));
        assertFalse(aula.haCodice("A10"));
    }

    @Test
    public void testNomeContiene() {
        assertTrue(aula.nomeContiene("aula"));
        assertTrue(aula.nomeContiene("10"));
        assertFalse(aula.nomeContiene("laboratorio"));
    }

    @Test
    public void testToString() {
        assertEquals("A101 – Aula 101", aula.toString());
    }


}
