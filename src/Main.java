import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        ApiClient apiClient;
        MusicDatabase database;

        try {
            apiClient = new ApiClient();
            database = MusicDatabase.getInstance();
        } catch (Exception e) {
            System.err.println("Failed to initialize API or database: " + e.getMessage());
            return;
        }

        boolean running = true;

        while (running) {
            System.out.println("\n==== Music Catalog Menu ====");
            System.out.println("1. Explore all songs (API)");
            System.out.println("2. Search song by ID (API)");
            System.out.println("3. List all artists (API)");
            System.out.println("4. View artist details (API) and save to local DB");
            System.out.println("5. Add new artist to local DB");
            System.out.println("6. Update existing artist in local DB");
            System.out.println("7. Delete artist from local DB");
            System.out.println("8. View local collection (DB)");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> {
                    String songsJson = apiClient.getSongs();
                    List<MusicSong> songs = parseSongs(songsJson);
                    songs.forEach(System.out::println);
                }

                case "2" -> {
                    System.out.print("Enter song ID: ");
                    int songId = Integer.parseInt(scanner.nextLine());
                    String songJson = apiClient.getSong(songId);
                    List<MusicSong> songs = parseSongs(songJson);
                    songs.forEach(System.out::println);
                }

                case "3" -> {
                    String artistsJson = apiClient.getArtists();
                    List<MusicArtist> artists = parseArtists(artistsJson);
                    artists.forEach(a -> System.out.println(a.toString()));
                }

                case "4" -> {
                    System.out.print("Enter artist ID: ");
                    int artistId = Integer.parseInt(scanner.nextLine());
                    String artistJson = apiClient.getArtist(artistId);

                    MusicArtist artist = parseArtist(artistJson);

                    System.out.println("Artist details:");
                    System.out.println(artist);

                    System.out.print("Save this artist to local DB? (y/n): ");
                    String save = scanner.nextLine();
                    if (save.equalsIgnoreCase("y")) {
                        // First, insert the artist
                        int result = database.createArtist(artist);
                        if (result > 0) {
                            System.out.println("Artist saved successfully!");

                            // Then insert each song of this artist
                            for (MusicSong song : artist.getCanzoni()) {
                                int songResult = database.createSong(song, result); // pass the DB artist ID
                                if (songResult > 0) {
                                    System.out.println("  Song '" + song.getTitolo() + "' saved successfully!");
                                } else {
                                    System.out.println("  Failed to save song '" + song.getTitolo() + "'.");
                                }
                            }
                        } else {
                            System.out.println("Failed to save artist.");
                        }
                    }
                }

                case "5" -> {
                    System.out.print("Enter artist name: ");
                    String name = scanner.nextLine();
                    System.out.print("Enter country: ");
                    String country = scanner.nextLine();
                    System.out.print("Enter genre: ");
                    String genre = scanner.nextLine();

                    MusicArtist artist = new MusicArtist(0, name, country, genre);
                    int result = database.createArtist(artist);
                    if (result > 0) System.out.println("Artist added to local DB successfully!");
                    else System.out.println("Failed to add artist.");
                }

                case "6" -> {
                    System.out.print("Enter artist ID to update: ");
                    int id = Integer.parseInt(scanner.nextLine());
                    System.out.print("Enter new name: ");
                    String name = scanner.nextLine();
                    System.out.print("Enter new country: ");
                    String country = scanner.nextLine();
                    System.out.print("Enter new genre: ");
                    String genre = scanner.nextLine();

                    MusicArtist artist = new MusicArtist(id, name, country, genre);
                    int result = database.updateArtist(id, artist);
                    if (result > 0) System.out.println("Artist updated successfully!");
                    else System.out.println("Failed to update artist.");
                }

                case "7" -> {
                    System.out.print("Enter artist ID to delete: ");
                    int id = Integer.parseInt(scanner.nextLine());
                    int result = database.deleteArtist(id);
                    if (result > 0) System.out.println("Artist deleted successfully!");
                    else System.out.println("Failed to delete artist.");
                }

                case "8" -> {
                    System.out.println("\n--- Artists in local DB ---");
                    System.out.println(database.selectArtists());

                    System.out.println("\n--- Songs in local DB ---");
                    System.out.println(database.selectSongs());
                }

                case "0" -> {
                    System.out.println("Exiting program...");
                    running = false;
                }

                default -> System.out.println("Invalid option. Try again.");
            }
        }

        scanner.close();
    }

    // -------- JSON Parsing Methods --------
    private static List<MusicArtist> parseArtists(String json) {
        List<MusicArtist> list = new ArrayList<>();
        try {
            JsonNode root = mapper.readTree(json);
            if (root.isArray()) {
                for (JsonNode node : root) {
                    list.add(parseArtistNode(node));
                }
            } else {
                list.add(parseArtistNode(root));
            }
        } catch (Exception e) {
            System.err.println("Failed to parse artists JSON: " + e.getMessage());
        }
        return list;
    }

    private static MusicArtist parseArtist(String json) {
        try {
            JsonNode node = mapper.readTree(json);
            return parseArtistNode(node);
        } catch (Exception e) {
            System.err.println("Failed to parse artist JSON: " + e.getMessage());
            return null;
        }
    }

    private static MusicArtist parseArtistNode(JsonNode node) {
        int id = node.path("id").asInt(0);
        String nome = node.path("nome").asText("");
        String paese = node.path("paese").asText("");
        String genere = node.path("genere").asText("");
        List<MusicSong> songs = new ArrayList<>();
        JsonNode songsNode = node.path("canzoni");
        if (songsNode.isArray()) {
            for (JsonNode s : songsNode) {
                songs.add(new MusicSong(
                        s.path("id").asInt(0),
                        s.path("titolo").asText(""),
                        s.path("durata").asInt(0),
                        s.path("annoPubblicazione").asInt(0)
                ));
            }
        }
        return new MusicArtist(id, nome, paese, genere, songs.toArray(new MusicSong[0]));
    }

    private static List<MusicSong> parseSongs(String json) {
        List<MusicSong> list = new ArrayList<>();
        try {
            JsonNode root = mapper.readTree(json);
            if (root.isArray()) {
                for (JsonNode node : root) {
                    list.add(new MusicSong(
                            node.path("id").asInt(0),
                            node.path("titolo").asText(""),
                            node.path("durata").asInt(0),
                            node.path("annoPubblicazione").asInt(0)
                    ));
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to parse songs JSON: " + e.getMessage());
        }
        return list;
    }
}