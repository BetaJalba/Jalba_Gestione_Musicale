import java.util.Scanner;

public class Main {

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
                case "1" -> System.out.println(apiClient.getSongs());
                case "2" -> {
                    System.out.print("Enter song ID: ");
                    int songId = Integer.parseInt(scanner.nextLine());
                    System.out.println(apiClient.getSong(songId));
                }
                case "3" -> System.out.println(apiClient.getArtists());
                case "4" -> {
                    System.out.print("Enter artist ID: ");
                    int artistId = Integer.parseInt(scanner.nextLine());
                    String artistData = apiClient.getArtist(artistId);
                    System.out.println(artistData);

                    System.out.print("Save this artist to local DB? (y/n): ");
                    String save = scanner.nextLine();
                    if (save.equalsIgnoreCase("y")) {
                        // Parse artist data minimally
                        System.out.print("Enter artist name: ");
                        String name = scanner.nextLine();
                        System.out.print("Enter country: ");
                        String country = scanner.nextLine();
                        System.out.print("Enter genre: ");
                        String genre = scanner.nextLine();

                        MusicArtist artist = new MusicArtist(name, country, genre);
                        int result = database.createArtist(artist);
                        if (result > 0) System.out.println("Artist saved successfully!");
                        else System.out.println("Failed to save artist.");
                    }
                }
                case "5" -> {
                    System.out.print("Enter artist name: ");
                    String name = scanner.nextLine();
                    System.out.print("Enter country: ");
                    String country = scanner.nextLine();
                    System.out.print("Enter genre: ");
                    String genre = scanner.nextLine();

                    MusicArtist artist = new MusicArtist(name, country, genre);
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

                    MusicArtist artist = new MusicArtist(name, country, genre);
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
}