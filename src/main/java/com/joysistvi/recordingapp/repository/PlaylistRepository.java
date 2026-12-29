
package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.model.Song;

import java.util.List;

public interface PlaylistRepository {

    // Playlist retrieval
    List<Playlist> findAllActive();

    List<Playlist> findAllArchived();

    List<Playlist> findActiveByUserId(int userId);

    Playlist findById(int id);

    // Playlist management
    boolean save(Playlist playlist);

    boolean update(Playlist playlist);

    boolean deleteById(int id);

    boolean archiveById(int id);

    boolean restoreById(int id);

    List<Playlist> searchByName(String keyword);

    // Playlist song management
    List<Song> findSongsByPlaylistIdAndUserId(int playlistId, int userId);

    boolean addSongToPlaylist(int playlistId, int songId, int userId);

    boolean removeSongFromPlaylist(int playlistId, int songId, int userId);
}
