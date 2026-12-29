
package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.model.Song;

import java.util.List;

public interface PlaylistService {

    // Playlist retrieval
    List<Playlist> getAllActivePlaylists();
    List<Playlist> getAllArchivedPlaylists();
    List<Playlist> getPlaylistsByUserId(int userId);
    Playlist findById(int id);

    // Playlist management
    boolean createPlaylist(String name, int userId);
    boolean updatePlaylist(int id, String name, int userId);
    boolean deletePlaylist(int id);
    boolean archivePlaylist(int id);
    boolean restorePlaylist(int id);
    List<Playlist> searchPlaylists(String keyword);

    // Playlist song management
    List<Song> getSongsInPlaylist(int playlistId, int userId);
    boolean addSongToPlaylist(int playlistId, int songId, int userId);
    boolean removeSongFromPlaylist(int playlistId, int songId, int userId);
}
