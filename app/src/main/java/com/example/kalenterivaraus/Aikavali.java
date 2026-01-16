package com.example.kalenterivaraus;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "aikavali_table")
public class Aikavali {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public long alku; // Aikaleima millisekunteina
    public long loppu; // Aikaleima millisekunteina
    public String nimi; // Lisätään nimi-kenttä

    public Aikavali(long alku, long loppu, String nimi) {
        this.alku = alku;
        this.loppu = loppu;
        this.nimi = nimi;
    }
}
