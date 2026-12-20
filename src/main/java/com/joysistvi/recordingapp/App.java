package com.joysistvi.recordingapp;

import com.joysistvi.recordingapp.cliview.AlbumView;
import com.joysistvi.recordingapp.cliview.ArtistView;
import com.joysistvi.recordingapp.cliview.SongView;
import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.repository.*;
import com.joysistvi.recordingapp.service.*;

import java.util.Scanner;

// Starting point
public class App {

//    private final Scanner scanner;
//    private final ArtistView artistView;
//    private final AlbumView albumView;
//    private final SongView songView;
//
//    public App(Scanner scanner, ArtistView artistView, AlbumView albumView,
//               SongView songView) {
//        this.scanner = scanner;
//        this.artistView = artistView;
//        this.albumView = albumView;
//        this.songView = songView;
//    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DbConnection db = new DbConnection();

        ArtistRepository artistRepository = new ArtistRepositoryImpl(db);
        ArtistService artistService = new ArtistServiceImpl((artistRepository));
        ArtistView artistView = new ArtistView(artistService, scanner);
        artistView.handleMenu();

        ArtistRepository albumRepository = new ArtistRepositoryImpl(db);
        ArtistService albumService = new ArtistServiceImpl((albumRepository));
        ArtistView albumView = new ArtistView(albumService, scanner);
        albumView.handleMenu();

        ArtistRepository songRepository = new ArtistRepositoryImpl(db);
        ArtistService songService = new ArtistServiceImpl((songRepository));
        ArtistView songView = new ArtistView(songService, scanner);
        songView.handleMenu();


//        // 1. Wire Artist (Repository -> Service -> View)
//        ArtistRepository artistRepository = new ArtistRepositoryImpl(db);
//        ArtistService artistService = new ArtistServiceImpl(artistRepository);
//        ArtistView artistView = new ArtistView(artistService, scanner);
//
//        // 2. Wire Album (Repository -> Service -> View)
//        AlbumRepository albumRepository = new AlbumRepositoryImpl(db);
//        AlbumService albumService = new AlbumServiceImpl(albumRepository);
//        AlbumView albumView = new AlbumView(albumService, scanner);
//
//        // 3. Wire Song (Repository -> Service -> View)
//        SongRepository songRepository = new SongRepositoryImpl(db);
//        SongService songService = new SongServiceImpl(songRepository);
//        SongView songView = new SongView(songService, scanner);
//
//
//        App app = new App(scanner, artistView, albumView, songView);
//        app.run();

        scanner.close();
    }

    }



/*
===============================================================================
                             Build &  Wiring Order (Bottom-Up)
===============================================================================

    Model
    │
    ▼
    Repository
     │
     ▼
    Service
     │
     ▼
    View
     │
     ▼
    Main Application (App)


===============================================================================
                    DATA FLOW (Top-Down)
===============================================================================

REQUEST FLOW (DML: Save / Insert / Update / Delete)

User/App
  ↓
View
  ↓
Service
  ↓
Repository (DAO)
  ↓
Database


RESPONSE FLOW (Retrieve / Search)

Database
  ↓
Repository (DAO)
  ↓
Service
  ↓
View
  ↓
User


 */
