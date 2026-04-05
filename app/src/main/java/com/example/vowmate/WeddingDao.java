package com.example.vowmate;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

@Dao
public interface WeddingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertWedding(WeddingDetails weddingDetails);

    @Query("SELECT * FROM wedding_details ORDER BY timestamp DESC LIMIT 1")
    WeddingDetails getLatestWedding();
}
