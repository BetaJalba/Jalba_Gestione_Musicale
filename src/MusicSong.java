public class MusicSong {
    private final int id; // optional, useful for database/API
    private final String titolo;
    private final int durata;
    private final int annoPubblicazione;

    public MusicSong(int id, String titolo, int durata, int annoPubblicazione) {
        this.id = id;
        this.titolo = titolo;
        this.durata = durata;
        this.annoPubblicazione = annoPubblicazione;
    }

    public int getId() { return id; }
    public String getTitolo() { return titolo; }
    public int getDurata() { return durata; }
    public int getAnnoPubblicazione() { return annoPubblicazione; }

    @Override
    public String toString() {
        return String.format("ID: %d, Title: %s, Duration: %d, Year: %d", id, titolo, durata, annoPubblicazione);
    }
}