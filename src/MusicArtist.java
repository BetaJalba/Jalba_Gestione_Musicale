import java.util.ArrayList;
import java.util.Arrays;

public class MusicArtist {
    private final String nome;
    private final String paese;
    private final String genere;

    private final ArrayList<MusicSong> canzoni;

    public MusicArtist(String nome, String paese, String genere, MusicSong... canzone) {
        this.nome = nome;
        this.paese = paese;
        this.genere = genere;

        canzoni = new ArrayList<>();
        this.canzoni.addAll(Arrays.asList(canzone));
    }

    public String getNome() { return nome; }
    public String getPaese() { return paese; }
    public String getGenere() { return genere; }

    public ArrayList<MusicSong> getCanzoni() { return canzoni; }
}
