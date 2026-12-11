package it.unisa.diem.softeng.gruppo4.servizi;

// archivio in memoria usato nei test della Segreteria al posto dei file CSV
public class ArchivioFinto implements Archivio {

    public DatiArchivio daCaricare = DatiArchivio.vuoto();
    public DatiArchivio ultimoSalvato;
    public int salvataggi = 0;
    // se true il salvataggio fallisce, come con il disco pieno
    public boolean salvataggioFallisce = false;

    @Override
    public DatiArchivio carica() throws ArchivioException {
        return daCaricare;
    }

    @Override
    public void salva(DatiArchivio dati) throws ArchivioException {
        if (salvataggioFallisce) {
            throw new ArchivioException("Disco pieno");
        }
        ultimoSalvato = dati;
        salvataggi++;
    }
}
