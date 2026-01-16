package com.example.kalenterivaraus;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface AikavaliDao {

    @Insert
    void insert(Aikavali aikavali);

    @Query("SELECT * FROM aikavali_table ORDER BY alku ASC")
    List<Aikavali> getAaikavalit();

    @Update
    void update(Aikavali aikavali);

    @Delete
    void delete(Aikavali aikavali);

}
