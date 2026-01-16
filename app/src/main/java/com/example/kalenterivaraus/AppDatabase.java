package com.example.kalenterivaraus;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {Aikavali.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {
    public abstract AikavaliDao aikavaliDao();
}
