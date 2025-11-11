import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class MusicArtist {
    private final int id; // optional, useful for database/API
    private final String nome;
    private final String paese;
    private final String genere;
    private final List<MusicSong> canzoni;

    public MusicArtist(int id, String nome, String paese, String genere, MusicSong... canzoni) {
        this.id = id;
        this.nome = nome;
        this.paese = paese;
        this.genere = genere;

        this.canzoni = new ArrayList<>();
        if (canzoni != null) this.canzoni.addAll(Arrays.asList(canzoni));
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getPaese() { return paese; }
    public String getGenere() { return genere; }
    public List<MusicSong> getCanzoni() { return Collections.unmodifiableList(canzoni); }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ID: ").append(id).append("\n")
                .append("Name: ").append(nome).append("\n")
                .append("Country: ").append(paese).append("\n")
                .append("Genre: ").append(genere).append("\n")
                .append("Songs:\n");
        for (MusicSong s : canzoni) {
            sb.append("  - ").append(s).append("\n");
        }
        return sb.toString();
    }
}