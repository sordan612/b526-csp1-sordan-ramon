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


    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DbConnection db = new DbConnection();

        ArtistRepository artistRepository = new ArtistRepositoryImpl(db);
        ArtistService artistService = new ArtistServiceImpl((artistRepository));
        ArtistView artistView = new ArtistView(artistService, scanner);
        artistView.handleMenu();

        AlbumRepository albumRepository = new AlbumRepositoryImpl(db);
        AlbumService albumService = new AlbumServiceImpl((albumRepository));
        AlbumView albumView = new AlbumView(albumService, scanner);
        albumView.handleMenu();

        SongRepository songRepository = new SongRepositoryImpl(db);
        SongService songService = new SongServiceImpl((songRepository));
        SongView songView = new SongView(songService, scanner);
        songView.handleMenu();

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
