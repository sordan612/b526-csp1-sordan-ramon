
package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.service.SongService;

import java.util.List;
import java.util.Scanner;

public class SongView {

    private final SongService songService;
    private final Scanner scanner;

    public SongView(SongService songService, Scanner scanner) {
        this.songService = songService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            System.out.println("\n=== SONG MANAGEMENT ===");
            System.out.println("1. View All Active Songs");
            System.out.println("2. Create Song");
            System.out.println("3. Update Song");
            System.out.println("4. Search Songs");
            System.out.println("5. Archive Song");
            System.out.println("6. Restore Song");
            System.out.println("7. Delete Song");
            System.out.println("0. Back");

            int choice = promptForInt("Choose an option: ");

            switch (choice) {
                case 1:
                    displayAllSongs();
                    pressEnterToContinue();
                    break;

                case 2:
                    promptCreateSong();
                    pressEnterToContinue();
                    break;

                case 3:
                    promptUpdateSong();
                    pressEnterToContinue();
                    break;

                case 4:
                    promptSearchSongs();
                    pressEnterToContinue();
                    break;

                case 5:
                    promptArchiveSong();
                    pressEnterToContinue();
                    break;

                case 6:
                    promptRestoreSong();
                    pressEnterToContinue();
                    break;

                case 7:
                    promptDeleteSong();
                    pressEnterToContinue();
                    break;

                case 0:
                    return;

                default:
                    System.out.println("Invalid option. Please try again.");
                    pressEnterToContinue();
                    break;
            }
        }
    }

    public void displayAllSongs() {
        printSongListTable(
                "----- Active Songs -----",
                songService.getAllActiveSongs()
        );
    }

    public void displayArchivedSongs() {
        printSongListTable(
                "----- Archived Songs -----",
                songService.getAllArchivedSongs()
        );
    }

    public void promptCreateSong() {
        System.out.println("\n--- CREATE SONG ---");

        System.out.print("Enter song title: ");
        String title = scanner.nextLine();

        System.out.print("Enter genre: ");
        String genre = scanner.nextLine();

        System.out.print("Enter length (e.g. 3:45): ");
        String length = scanner.nextLine();

        int albumId = promptForInt("Enter album ID: ");

        if (songService.createSong(title, genre, length, albumId)) {
            System.out.println("Song created successfully.");
        } else {
            System.out.println("Failed to create song.");
        }
    }

    public void promptUpdateSong() {
        System.out.println("\n=== UPDATE SONG ===");

        displayAllSongs();

        int id = promptForInt("Enter Song ID to update: ");

        Song existingSong = songService.findById(id);

        if (existingSong == null) {
            System.out.println("Song with ID " + id + " not found.");
            return;
        }

        String title = promptOptionalString(
                "Song Title", existingSong.getTitle()
        );

        String genre = promptOptionalString(
                "Genre", existingSong.getGenre()
        );

        String length = promptOptionalString(
                "Length (e.g. 3:45)", existingSong.getLength()
        );

        int albumId = promptOptionalInt(
                "Album ID", existingSong.getAlbumId()
        );

        boolean updated = songService.updateSong(
                id, title, genre, length, albumId
        );

        if (updated) {
            System.out.println("Song updated successfully.");
        } else {
            System.out.println("Song update failed.");
        }
    }

    public void promptSearchSongs() {
        System.out.println("\n--- SEARCH SONGS ---");

        System.out.print("Enter keyword: ");
        String keyword = scanner.nextLine();

        printSongListTable(
                "----- Search Results -----",
                songService.searchSongs(keyword)
        );
    }

    public void promptArchiveSong() {
        System.out.println("\n--- ARCHIVE SONG ---");

        displayAllSongs();

        int id = promptForInt("Enter song ID to archive: ");

        if (songService.archiveSong(id)) {
            System.out.println("Song archived successfully.");
        } else {
            System.out.println("Failed to archive song. Check the ID.");
        }
    }

    public void promptRestoreSong() {
        System.out.println("\n--- RESTORE SONG ---");

        List<Song> archived = songService.getAllArchivedSongs();

        if (archived == null || archived.isEmpty()) {
            System.out.println("No archived songs found.");
            return;
        }

        printSongListTable("----- Archived Songs -----", archived);

        int id = promptForInt("Enter song ID to restore: ");

        if (songService.restoreSong(id)) {
            System.out.println("Song restored successfully.");
        } else {
            System.out.println("Failed to restore song. Check the ID.");
        }
    }

    public void promptDeleteSong() {
        System.out.println("\n--- DELETE SONG ---");

        displayAllSongs();

        int id = promptForInt("Enter song ID to delete permanently: ");

        System.out.print(
                "Are you sure you want to permanently delete Song ID "
                        + id + "? (Y/N): "
        );

        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Song deletion cancelled.");
            return;
        }

        if (songService.deleteSong(id)) {
            System.out.println("Song deleted successfully.");
        } else {
            System.out.println(
                    "Failed to delete song. It may be linked to a playlist."
            );
        }
    }

    private String promptOptionalString(String label, String currentValue) {
        System.out.print(
                label + " [" + currentValue + "] (Enter to keep): "
        );

        String input = scanner.nextLine().trim();

        return input.isEmpty() ? currentValue : input;
    }

    private int promptOptionalInt(String label, int currentValue) {
        while (true) {
            System.out.print(
                    label + " [" + currentValue + "] (Enter to keep): "
            );

            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                return currentValue;
            }

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println(
                        "Invalid input. Enter a valid number or press Enter to keep ["
                                + currentValue + "]."
                );
            }
        }
    }

    private void printSongListTable(String header, List<Song> songs) {
        String border =
                "+-------+------------------------+-----------------+----------+----------------------+";

        System.out.println("\n" + header);
        System.out.println(border);

        System.out.printf(
                "| %-5s | %-22s | %-15s | %-8s | %-20s |%n",
                "ID", "Title", "Genre", "Length", "Album"
        );

        System.out.println(border);

        if (songs == null || songs.isEmpty()) {
            System.out.printf(
                    "| %-84s |%n",
                    truncate("No songs found.", 84)
            );

            System.out.println(border);
            return;
        }

        for (Song song : songs) {
            String title = song.getTitle() != null
                    ? song.getTitle() : "";

            String genre = song.getGenre() != null
                    ? song.getGenre() : "";

            String length = song.getLength() != null
                    ? song.getLength() : "";

            String album = song.getAlbumName() != null
                    ? song.getAlbumName() : "";

            System.out.printf(
                    "| %-5d | %-22s | %-15s | %-8s | %-20s |%n",
                    song.getId(),
                    truncate(title, 22),
                    truncate(genre, 15),
                    truncate(length, 8),
                    truncate(album, 20)
            );
        }

        System.out.println(border);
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

    private int promptForInt(String promptMessage) {
        while (true) {
            System.out.print(promptMessage);

            String input = scanner.nextLine().trim();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println(
                        "Invalid input. Please enter a valid number."
                );
            }
        }
    }
}
