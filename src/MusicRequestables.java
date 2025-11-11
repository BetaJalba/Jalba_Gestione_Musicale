public interface MusicRequestables {
    public String getHealth();
    public String getArtists();
    public String getArtist(int id);
    public String getSongs();
    public String getSong(int id);
    public String getSongsFromArtist(int id);
    public String postArtist(MusicArtist artist);
    public String putArtist(MusicArtist newArtist, int id);
    public String deleteArtist(int id);
}
