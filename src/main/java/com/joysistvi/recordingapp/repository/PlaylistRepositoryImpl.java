package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.model.Song;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PlaylistRepositoryImpl implements PlaylistRepository {

    private final DbConnection dbConnection;

    public PlaylistRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public List<Playlist> findAllActive() {
        return findByArchivedStatus(false);
    }

    @Override
    public List<Playlist> findAllArchived() {
        return findByArchivedStatus(true);
    }

    private List<Playlist> findByArchivedStatus(boolean archived) {
        List<Playlist> playlists = new ArrayList<>();

        String query = "SELECT id, name, user_id, is_archived FROM playlists " +
                "WHERE is_archived = ? ORDER BY id ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setBoolean(1, archived);

            try (ResultSet rs = prep.executeQuery()) {
                while (rs.next()) {
                    playlists.add(mapRow(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Repository Error (findByArchivedStatus): " + e.getMessage());
        }

        return playlists;
    }

    @Override
    public List<Playlist> findActiveByUserId(int userId) {
        List<Playlist> playlists = new ArrayList<>();

        String query = "SELECT id, name, user_id, is_archived FROM playlists " +
                "WHERE user_id = ? AND is_archived = 0 ORDER BY id ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, userId);

            try (ResultSet rs = prep.executeQuery()) {
                while (rs.next()) {
                    playlists.add(mapRow(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Repository Error (findActiveByUserId): " + e.getMessage());
        }

        return playlists;
    }

    @Override
    public Playlist findById(int id) {
        String query = "SELECT id, name, user_id, is_archived FROM playlists " +
                "WHERE id = ? AND is_archived = 0";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, id);

            try (ResultSet rs = prep.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Repository Error (findById): " + e.getMessage());
        }

        return null;
    }

    @Override
    public boolean save(Playlist playlist) {
        String query = "INSERT INTO playlists (name, user_id) VALUES (?, ?)";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setString(1, playlist.getName());
            prep.setInt(2, playlist.getUserId());

            return prep.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Repository Error (save): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Playlist playlist) {
        String query = "UPDATE playlists SET name = ?, user_id = ? " +
                "WHERE id = ? AND is_archived = 0";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setString(1, playlist.getName());
            prep.setInt(2, playlist.getUserId());
            prep.setInt(3, playlist.getId());

            return prep.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Repository Error (update): " + e.getMessage());
            return false;
        }
    }


    @Override
    public boolean deleteById(int id) {

        String deleteSongsQuery =
                "DELETE FROM playlist_songs WHERE playlist_id = ?";

        String deletePlaylistQuery =
                "DELETE FROM playlists WHERE id = ?";

        try (Connection conn = dbConnection.connect()) {

            conn.setAutoCommit(false);

            try (PreparedStatement deleteSongs =
                         conn.prepareStatement(deleteSongsQuery);
                 PreparedStatement deletePlaylist =
                         conn.prepareStatement(deletePlaylistQuery)) {

                deleteSongs.setInt(1, id);
                deleteSongs.executeUpdate();

                deletePlaylist.setInt(1, id);

                int affectedRows = deletePlaylist.executeUpdate();

                if (affectedRows > 0) {
                    conn.commit();
                    return true;
                }

                conn.rollback();
                return false;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Repository Error (deleteById): " + e.getMessage());
            return false;
        }
    }


    @Override
    public boolean archiveById(int id) {
        String query = "UPDATE playlists SET is_archived = 1 " +
                "WHERE id = ? AND is_archived = 0";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, id);

            return prep.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Repository Error (archiveById): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean restoreById(int id) {
        String query = "UPDATE playlists SET is_archived = 0 " +
                "WHERE id = ? AND is_archived = 1";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, id);

            return prep.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Repository Error (restoreById): " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Playlist> searchByName(String keyword) {
        List<Playlist> playlists = new ArrayList<>();

        String query = "SELECT id, name, user_id, is_archived FROM playlists " +
                "WHERE is_archived = 0 AND name LIKE ? ORDER BY id ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setString(1, "%" + keyword + "%");

            try (ResultSet rs = prep.executeQuery()) {
                while (rs.next()) {
                    playlists.add(mapRow(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Repository Error (searchByName): " + e.getMessage());
        }

        return playlists;
    }

    @Override
    public List<Song> findSongsByPlaylistIdAndUserId(int playlistId, int userId) {
        List<Song> songs = new ArrayList<>();

        String query = "SELECT DISTINCT s.id, s.title, s.genre, s.length," +
                "s.album_id, al.name AS album_name " +
                "FROM playlist_songs ps " +
                "JOIN playlists p ON ps.playlist_id = p.id " +
                "JOIN songs s ON ps.song_id = s.id " +
                "JOIN albums al ON s.album_id = al.id " +
                "JOIN artists ar ON al.artist_id = ar.id " +
                "WHERE p.id = ? AND p.user_id = ? AND p.is_archived = 0 " +
                "AND s.is_archived = 0 AND al.is_archived = 0 " +
                "AND ar.is_archived = 0 " +
                "ORDER BY s.id ASC";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, playlistId);
            prep.setInt(2, userId);

            try (ResultSet rs = prep.executeQuery()) {
                while (rs.next()) {
                    songs.add(new Song(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("genre"),
                            rs.getString("length"),
                            rs.getInt("album_id"),
                            rs.getString("album_name")
                    ));
                }
            }

        } catch (SQLException e) {
            System.out.println("Repository Error (findSongsByPlaylistIdAndUserId): "
                    + e.getMessage());
        }

        return songs;
    }

    @Override
    public boolean addSongToPlaylist(int playlistId, int songId, int userId) {

        String query = "INSERT INTO playlist_songs (playlist_id, song_id) " +
                "SELECT p.id, s.id " +
                "FROM playlists p " +
                "JOIN songs s ON s.id = ? " +
                "JOIN albums al ON s.album_id = al.id " +
                "JOIN artists ar ON al.artist_id = ar.id " +
                "WHERE p.id = ? AND p.user_id = ? " +
                "AND p.is_archived = 0 " +
                "AND s.is_archived = 0 " +
                "AND al.is_archived = 0 " +
                "AND ar.is_archived = 0 " +
                "AND NOT EXISTS (" +
                "SELECT 1 FROM playlist_songs ps " +
                "WHERE ps.playlist_id = p.id AND ps.song_id = s.id)";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, songId);
            prep.setInt(2, playlistId);
            prep.setInt(3, userId);

            return prep.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Repository Error (addSongToPlaylist): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean removeSongFromPlaylist(int playlistId, int songId, int userId) {

        String query = "DELETE ps FROM playlist_songs ps " +
                "JOIN playlists p ON ps.playlist_id = p.id " +
                "WHERE ps.playlist_id = ? AND ps.song_id = ? " +
                "AND p.user_id = ? AND p.is_archived = 0";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, playlistId);
            prep.setInt(2, songId);
            prep.setInt(3, userId);

            return prep.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Repository Error (removeSongFromPlaylist): "
                    + e.getMessage());
            return false;
        }
    }

    private Playlist mapRow(ResultSet rs) throws SQLException {
        return new Playlist(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getInt("user_id"),
                rs.getBoolean("is_archived")
        );
    }
}