import javax.swing.plaf.nimbus.State;
import javax.xml.transform.Result;
import java.sql.*;
import java.util.ArrayList;

// Singleton
public class MusicDatabase {

    private static MusicDatabase instance;
    private final Connection connection;

    private MusicDatabase() throws SQLException {
        String url = "jdbc:sqlite:database/music.db";
        connection = DriverManager.getConnection(url);
        System.out.println("Connected to database");
    }

    public static MusicDatabase getInstance() throws SQLException {
        if (instance == null)
            instance = new MusicDatabase();
        return instance;
    }

    private ResultSet executeQuery(String query, Object... params) {
        try {
            if(connection == null || !connection.isValid(5)){
                System.err.println("Errore di connessione al database");
                return null;
            }
        } catch (SQLException e) {
            System.err.println("Errore di connessione al database");
            return null;
        }

        try {
            PreparedStatement stmt = connection.prepareStatement(query);

            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }

            return stmt.executeQuery();
        } catch (SQLException e) {
            System.err.println("Errore di query: " + e.getMessage());
            return null;
        }
    }

    private int executeUpdate(String update, Object... params) {
        try {
            if(connection == null || !connection.isValid(5)){
                System.err.println("Errore di connessione al database");
                return -1;
            }
        } catch (SQLException e) {
            System.err.println("Errore di connessione al database");
            return -1;
        }

        try {
            PreparedStatement stmt = connection.prepareStatement(update);

            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }

            return stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Errore di query: " + e.getMessage());
            return -1;
        }
    }

    public String selectArtists() {
        String query = "SELECT a.id AS artist_id, a.nome AS artist_name, " +
                "GROUP_CONCAT(s.titolo) AS songs " +
                "FROM artists a " +
                "LEFT JOIN songs s ON s.artista = a.id " +
                "GROUP BY a.id, a.nome " +
                "ORDER BY a.id";

        StringBuilder result = new StringBuilder();

        try (ResultSet res = executeQuery(query)) {
            while (res != null && res.next()) {
                result.append(res.getInt("artist_id")).append("\t")
                        .append(res.getString("artist_name")).append("\t")
                        .append(res.getString("songs")).append("\n");
            }
        } catch (SQLException e) {
            System.err.println("Errore di query: " + e.getMessage());
        }

        return result.toString();
    }

    public String selectArtist(int id) {
        String query = "SELECT a.id AS artist_id, a.nome AS artist_name, " +
                "GROUP_CONCAT(s.titolo) AS songs " +
                "FROM artists a " +
                "LEFT JOIN songs s ON s.artista = a.id " +
                "WHERE a.id = ? " +
                "GROUP BY a.id, a.nome";

        StringBuilder result = new StringBuilder();

        try (ResultSet res = executeQuery(query, id)) {
            while (res != null && res.next()) {
                result.append(res.getInt("artist_id")).append("\t")
                        .append(res.getString("artist_name")).append("\t")
                        .append(res.getString("songs")).append("\n");
            }
        } catch (SQLException e) {
            System.err.println("Errore di query: " + e.getMessage());
        }

        return result.toString();
    }

    public String selectSongs() {
        String query = "SELECT * FROM songs ORDER BY id";

        StringBuilder result = new StringBuilder();

        try (ResultSet res = executeQuery(query)) {
            while(res != null && res.next()) {
                result.append(res.getString("id")).append("\t");
                result.append(res.getString("titolo")).append("\t");
                result.append(res.getString("durata")).append("\t");
                result.append(res.getString("anno_pubblicazione")).append("\t");
                result.append(res.getString("artista")).append("\n");
            }
            return result.toString();
        }
        catch (SQLException e) {
            System.err.println("Errore di query: " + e.getMessage());
        }

        return result.toString();
    }

    public String selectSong(int id) {
        String query = "SELECT * FROM songs WHERE id = ? ORDER BY id";

        StringBuilder result = new StringBuilder();

        try (ResultSet res = executeQuery(query, id)) {
            while(res != null && res.next()) {
                result.append(res.getString("id")).append("\t");
                result.append(res.getString("titolo")).append("\t");
                result.append(res.getString("durata")).append("\t");
                result.append(res.getString("anno_pubblicazione")).append("\t");
                result.append(res.getString("artista")).append("\n");
            }
            return result.toString();
        }
        catch (SQLException e) {
            System.err.println("Errore di query: " + e.getMessage());
        }

        return result.toString();
    }

    public String selectSongsFromArtist(int id){
        String query = "SELECT * FROM songs WHERE artista = ? ORDER BY id";

        StringBuilder result = new StringBuilder();

        try (ResultSet res = executeQuery(query, id)) {
            while(res != null && res.next()) {
                result.append(res.getString("id")).append("\t");
                result.append(res.getString("titolo")).append("\t");
                result.append(res.getString("durata")).append("\t");
                result.append(res.getString("anno_pubblicazione")).append("\t");
                result.append(res.getString("artista")).append("\n");
            }
            return result.toString();
        }
        catch (SQLException e) {
            System.err.println("Errore di query: " + e.getMessage());
        }

        return result.toString();
    }

    public int createArtist(MusicArtist artist) {
        String query = "INSERT INTO artists(nome, paese, genere) VALUES (?, ?, ?)";

        return executeUpdate(query, artist.getNome(), artist.getPaese(), artist.getGenere());
    }

    public int updateArtist(int id, MusicArtist artist) {
        String query = "UPDATE artists SET nome = ?, paese = ?, genere = ? WHERE id = ?";

        return executeUpdate(query, artist.getNome(), artist.getPaese(), artist.getGenere(), id);
    }

    public int deleteArtist(int id) {
        String query = "DELETE FROM artists WHERE id = ?";

        return executeUpdate(query, id);
    }

    public int createSong(MusicSong song, int id) {
        String query = "INSERT INTO songs(titolo, durata, anno_pubblicazione, artista) VALUES (?, ?, ?, ?)";

        return executeUpdate(query, song.getTitolo(), song.getDurata(), song.getAnnoPubblicazione(), id);
    }

    public int updateSong(MusicSong song, int idArtist, int id) {
        String query = "UPDATE songs SET titolo = ?, durata = ?, anno_pubblicazione = ?, artista = ? WHERE id = ?";

        return executeUpdate(query, song.getTitolo(), song.getDurata(), song.getAnnoPubblicazione(), idArtist, id);
    }

    public int deleteSong(int id) {
        String query = "DELETE FROM songs WHERE id = ?";

        return executeUpdate(query, id);
    }
}