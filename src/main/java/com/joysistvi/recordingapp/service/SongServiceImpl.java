
package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.repository.SongRepository;

import java.util.ArrayList;
import java.util.List;

public class SongServiceImpl implements SongService {

    private final SongRepository songRepository;

    public SongServiceImpl(SongRepository songRepository) {
        this.songRepository = songRepository;
    }

    @Override
    public List<Song> getAllActiveSongs() {
        return songRepository.findAllActive();
    }

    @Override
    public List<Song> getAllArchivedSongs() {
        return songRepository.findAllArchived();
    }

    @Override
    public boolean createSong(String title, String genre, String length, int albumId) {

        if (!isValidSongInput(title, genre, length, albumId)) {
            return false;
        }

        Song song = new Song(
                title.trim(),
                genre.trim(),
                length.trim(),
                albumId,
                null
        );

        return songRepository.save(song);
    }

    @Override
    public boolean updateSong(int id, String title, String genre,
                              String length, int albumId) {

        if (id <= 0) {
            System.out.println("Validation Error: Song ID must be positive.");
            return false;
        }

        if (!isValidSongInput(title, genre, length, albumId)) {
            return false;
        }

        Song song = new Song(
                id,
                title.trim(),
                genre.trim(),
                length.trim(),
                albumId,
                null
        );

        return songRepository.update(song);
    }

    @Override
    public boolean deleteSong(int id) {

        if (id <= 0) {
            System.out.println("Validation Error: Song ID must be positive.");
            return false;
        }

        return songRepository.deleteById(id);
    }

    @Override
    public boolean archiveSong(int id) {

        if (id <= 0) {
            System.out.println("Validation Error: Song ID must be positive.");
            return false;
        }

        return songRepository.archiveById(id);
    }

    @Override
    public boolean restoreSong(int id) {

        if (id <= 0) {
            System.out.println("Validation Error: Song ID must be positive.");
            return false;
        }

        return songRepository.restoreById(id);
    }

    @Override
    public List<Song> searchSongs(String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }

        List<Song> results = songRepository.searchByTitle(keyword.trim());

        return results != null ? results : new ArrayList<>();
    }

    @Override
    public Song findById(int id) {

        if (id <= 0) {
            System.out.println("Validation Error: Song ID must be positive.");
            return null;
        }

        return songRepository.findById(id);
    }

    @Override
    public Song getSongById(int id) {
        return findById(id);
    }

    private boolean isValidSongInput(String title, String genre,
                                     String length, int albumId) {

        if (title == null || title.trim().isEmpty()) {
            System.out.println("Validation Error: Song title cannot be blank.");
            return false;
        }

        if (title.trim().length() > 150) {
            System.out.println("Validation Error: Song title cannot exceed 150 characters.");
            return false;
        }

        if (genre == null || genre.trim().isEmpty()) {
            System.out.println("Validation Error: Genre cannot be blank.");
            return false;
        }

        if (genre.trim().length() > 50) {
            System.out.println("Validation Error: Genre cannot exceed 50 characters.");
            return false;
        }

        if (length == null || !length.trim().matches("\\d{1,7}:[0-5]\\d")) {
            System.out.println(
                    "Validation Error: Song length must use M:SS format " +
                            "(seconds 00-59, maximum 10 characters)."
            );
            return false;
        }

        if (albumId <= 0) {
            System.out.println("Validation Error: Album ID must be positive.");
            return false;
        }

        return true;
    }
}
