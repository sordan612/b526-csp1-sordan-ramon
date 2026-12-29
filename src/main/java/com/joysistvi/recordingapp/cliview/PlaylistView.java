package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.service.PlaylistService;
import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.service.SongService;

import java.util.List;
import java.util.Scanner;

public class PlaylistView {
    private final PlaylistService playlistService;
    private final SongService songService;
    private final Scanner scanner;

    public PlaylistView(PlaylistService playlistService, SongService songService, Scanner scanner) {
        this.playlistService = playlistService;
        this.songService = songService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            System.out.println("\n=== PLAYLIST MANAGEMENT ===");
            System.out.println("1. View Active Playlists");
            System.out.println("2. Create Playlist");
            System.out.println("3. Update Playlist");
            System.out.println("4. Search Playlists");
            System.out.println("5. Archive Playlist");
            System.out.println("6. Restore Playlist");
            System.out.println("7. Permanently Delete Playlist");
            System.out.println("0. Back");

            int choice = promptForInt("Choose an option: ");
            switch (choice) {
                case 1 -> {
                    displayPlaylists("----- Active Playlists -----", playlistService.getAllActivePlaylists());
                    pressEnterToContinue();
                }
                case 2 -> {
                    promptCreatePlaylist();
                    pressEnterToContinue();
                }
                case 3 -> {
                    promptUpdatePlaylist();
                    pressEnterToContinue();
                }
                case 4 -> {
                    promptSearchPlaylists();
                    pressEnterToContinue();
                }
                case 5 -> {
                    promptArchivePlaylist();
                    pressEnterToContinue();
                }
                case 6 -> {
                    if (promptRestorePlaylist()) {
                        pressEnterToContinue();
                    }
                }
                case 7 -> {
                    promptDeletePlaylist();
                    pressEnterToContinue();
                }
                case 0 -> {
                    return;
                }
                default -> {
                    System.out.println("Invalid option. Please try again.");
                    pressEnterToContinue();
                }
            }
        }
    }

    public void handleManageSongsInPlaylist(int userId) {

        while (true) {
            System.out.println("\n=== MANAGE SONGS IN PLAYLIST ===");
            System.out.println("1. Add Song to Playlist");
            System.out.println("2. Remove Song from Playlist");
            System.out.println("0. Back");

            int choice = promptForInt("Choose an option: ");

            switch (choice) {
                case 1 -> {
                    promptAddSongToPlaylist(userId);
                    pressEnterToContinue();
                }
                case 2 -> {
                    promptRemoveSongFromPlaylist(userId);
                    pressEnterToContinue();
                }
                case 0 -> {
                    return;
                }
                default -> {
                    System.out.println("Invalid option. Please try again.");
                    pressEnterToContinue();
                }
            }
        }
    }

    private void promptAddSongToPlaylist(int userId) {

        System.out.println("\n=== ADD SONG TO PLAYLIST ===");

        List<Playlist> playlists = playlistService.getPlaylistsByUserId(userId);

        if (playlists.isEmpty()) {
            System.out.println("You don't have any active playlists.");
            return;
        }

        displayPlaylists("----- Your Playlists -----", playlists);

        int playlistId = promptForInt("Enter playlist ID: ");

        boolean playlistExists = false;

        for (Playlist playlist : playlists) {
            if (playlist.getId() == playlistId) {
                playlistExists = true;
                break;
            }
        }

        if (!playlistExists) {
            System.out.println("Playlist not found or does not belong to you.");
            return;
        }

        List<Song> songs = songService.getAllActiveSongs();

        if (songs == null || songs.isEmpty()) {
            System.out.println("No active songs available.");
            return;
        }

        displaySongs("----- Available Songs -----", songs);

        int songId = promptForInt("Enter song ID to add: ");

        boolean success = playlistService.addSongToPlaylist(
                playlistId, songId, userId
        );

        if (success) {
            System.out.println("Song added to playlist successfully.");
        } else {
            System.out.println("Failed to add song. Check the song ID or whether it is already in the playlist.");
        }
    }

    private void promptRemoveSongFromPlaylist(int userId) {

        System.out.println("\n=== REMOVE SONG FROM PLAYLIST ===");

        List<Playlist> playlists = playlistService.getPlaylistsByUserId(userId);

        if (playlists.isEmpty()) {
            System.out.println("You don't have any active playlists.");
            return;
        }

        displayPlaylists("----- Your Playlists -----", playlists);

        int playlistId = promptForInt("Enter playlist ID: ");

        boolean playlistExists = false;

        for (Playlist playlist : playlists) {
            if (playlist.getId() == playlistId) {
                playlistExists = true;
                break;
            }
        }

        if (!playlistExists) {
            System.out.println("Playlist not found or does not belong to you.");
            return;
        }

        List<Song> songs = playlistService.getSongsInPlaylist(
                playlistId, userId
        );

        if (songs.isEmpty()) {
            System.out.println("This playlist has no active songs.");
            return;
        }

        displaySongs("----- Songs in Your Playlist -----", songs);

        int songId = promptForInt("Enter song ID to remove: ");

        boolean success = playlistService.removeSongFromPlaylist(
                playlistId, songId, userId
        );

        if (success) {
            System.out.println("Song removed from playlist successfully.");
        } else {
            System.out.println("Failed to remove song. Please check the song ID.");
        }
    }

    private void displaySongs(String header, List<Song> songs) {

        String border = "+------+------------------------------+----------------+----------+";

        System.out.println("\n" + header);
        System.out.println(border);

        System.out.printf("| %-4s | %-28s | %-14s | %-8s |%n",
                "ID", "Song Title", "Genre", "Duration");

        System.out.println(border);

        for (Song song : songs) {
            System.out.printf("| %-4d | %-28s | %-14s | %-8s |%n",
                    song.getId(),
                    truncate(song.getTitle(), 28),
                    truncate(song.getGenre(), 14),
                    song.getLength());
        }

        System.out.println(border);
    }

    private void promptCreatePlaylist() {
        System.out.println("\n=== CREATE PLAYLIST ===");
        System.out.print("Enter playlist name: ");
        String name = scanner.nextLine();
        int userId = promptForInt("Enter owner user ID: ");

        if (playlistService.createPlaylist(name, userId)) {
            System.out.println("Playlist created successfully.");
        } else {
            System.out.println("Failed to create playlist.");
        }
    }

    private void promptUpdatePlaylist() {
        System.out.println("\n=== UPDATE PLAYLIST ===");
        displayPlaylists("----- Active Playlists -----", playlistService.getAllActivePlaylists());
        int id = promptForInt("Enter playlist ID to update: ");
        Playlist playlist = playlistService.findById(id);

        if (playlist == null) {
            System.out.println("Active playlist with ID " + id + " not found.");
            return;
        }

        String name = promptOptionalString("Playlist Name", playlist.getName());
        int userId = promptOptionalInt("Owner User ID", playlist.getUserId());
        if (playlistService.updatePlaylist(id, name, userId)) {
            System.out.println("Playlist updated successfully.");
        } else {
            System.out.println("Playlist update failed.");
        }
    }

    private void promptSearchPlaylists() {
        System.out.println("\n=== SEARCH PLAYLISTS ===");
        System.out.print("Enter playlist name keyword: ");
        String keyword = scanner.nextLine();
        displayPlaylists("----- Search Results -----", playlistService.searchPlaylists(keyword));
    }

    private void promptArchivePlaylist() {
        System.out.println("\n=== ARCHIVE PLAYLIST ===");
        displayPlaylists("----- Active Playlists -----", playlistService.getAllActivePlaylists());
        int id = promptForInt("Enter playlist ID to archive: ");
        if (playlistService.archivePlaylist(id)) {
            System.out.println("Playlist archived successfully.");
        } else {
            System.out.println("Playlist was not archived; check the ID.");
        }
    }

    private boolean promptRestorePlaylist() {
        System.out.println("\n=== RESTORE PLAYLIST ===");
        List<Playlist> archivedPlaylists = playlistService.getAllArchivedPlaylists();
        displayPlaylists("----- Archived Playlists -----", archivedPlaylists);
        if (archivedPlaylists.isEmpty()) {
            System.out.println("There are no archived playlists to restore.");
            return false;
        }

        int id = promptForInt("Enter playlist ID to restore: ");
        if (playlistService.restorePlaylist(id)) {
            System.out.println("Playlist restored successfully.");
        } else {
            System.out.println("Playlist was not restored; check the ID.");
        }
        return true;
    }


    private void promptDeletePlaylist() {
        System.out.println("\n=== DELETE PLAYLIST ===");

        displayPlaylists(
                "----- Active Playlists -----",
                playlistService.getAllActivePlaylists()
        );

        displayPlaylists(
                "----- Archived Playlists -----",
                playlistService.getAllArchivedPlaylists()
        );

        int id = promptForInt("Enter playlist ID to permanently delete: ");

        Playlist playlist = playlistService.findById(id);

        // findById only returns active playlists.
        // Archived playlists can still be permanently deleted by ID.
        if (playlist == null) {
            System.out.println("Active playlist not found. Checking archived playlists...");

            boolean archivedPlaylistExists = false;

            for (Playlist archived : playlistService.getAllArchivedPlaylists()) {
                if (archived.getId() == id) {
                    archivedPlaylistExists = true;
                    break;
                }
            }

            if (!archivedPlaylistExists) {
                System.out.println("Playlist not found.");
                return;
            }
        }

        System.out.print("Are you sure you want to permanently delete this playlist? (Y/N): ");
        String confirmation = scanner.nextLine().trim();

        if (confirmation.equalsIgnoreCase("Y")) {
            if (playlistService.deletePlaylist(id)) {
                System.out.println("Playlist permanently deleted.");
            } else {
                System.out.println("Playlist was not deleted; check the ID.");
            }
        } else {
            System.out.println("Deletion cancelled.");
        }
    }


    private void displayPlaylists(String header, List<Playlist> playlists) {
        String border = "+------+--------------------------------+---------+";
        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-30s | %-7s |%n", "ID", "Playlist Name", "User ID");
        System.out.println(border);

        if (playlists == null || playlists.isEmpty()) {
            System.out.printf("| %-47s |%n", "No playlists found.");
        } else {
            for (Playlist playlist : playlists) {
                System.out.printf("| %-4d | %-30s | %-7d |%n",
                        playlist.getId(), truncate(playlist.getName(), 30), playlist.getUserId());
            }
        }
        System.out.println(border);
    }


    public void handleUserMenu(int userId) {

        while (true) {
            System.out.println("\n=== MY PLAYLISTS ===");
            System.out.println("1. View My Playlists");
            System.out.println("2. Create Playlist");
            System.out.println("0. Back");

            int choice = promptForInt("Choose an option: ");

            switch (choice) {
                case 1 -> {
                    List<Playlist> playlists =
                            playlistService.getPlaylistsByUserId(userId);

                    displayPlaylists("----- Your Active Playlists -----", playlists);

                    pressEnterToContinue();
                }

                case 2 -> {
                    promptCreateUserPlaylist(userId);
                    pressEnterToContinue();
                }

                case 0 -> {
                    return;
                }

                default -> {
                    System.out.println("Invalid option. Please try again.");
                    pressEnterToContinue();
                }
            }
        }
    }


    private void promptCreateUserPlaylist(int userId) {

        System.out.println("\n=== CREATE MY PLAYLIST ===");

        System.out.print("Enter playlist name: ");
        String name = scanner.nextLine();

        if (playlistService.createPlaylist(name, userId)) {
            System.out.println("Playlist created successfully.");
        } else {
            System.out.println("Failed to create playlist.");
        }
    }


    private String promptOptionalString(String label, String currentValue) {
        System.out.print(label + " [" + currentValue + "] (Enter to keep): ");
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? currentValue : input;
    }

    private int promptOptionalInt(String label, int currentValue) {
        while (true) {
            System.out.print(label + " [" + currentValue + "] (Enter to keep): ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return currentValue;
            }
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Enter a valid number or press Enter to keep [" + currentValue + "].");
            }
        }
    }

    private int promptForInt(String promptMessage) {
        while (true) {
            System.out.print(promptMessage);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }

    private String truncate(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxLength) {
            return text;
        }
        if (maxLength <= 3) {
            return text.substring(0, maxLength);
        }
        return text.substring(0, maxLength - 3) + "...";
    }

    private void pressEnterToContinue() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }
}
