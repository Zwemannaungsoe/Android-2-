package jp.jec.ac.cm0119.recommap2;


import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Query;
import androidx.room.Upsert;

import java.util.List;

@Dao
interface ItemDao {
    @Query("SELECT * FROM item")
    LiveData<List<Item>> getAllAsLiveData();

    @Query("SELECT * FROM item WHERE category IN (:itemCategories)")
    List<Item> filterByCategory(List<ItemCategory> itemCategories);

    @Nullable
    @Query("SELECT * FROM item WHERE id LIKE :id LIMIT 1")
    Item findById(int id);

    @Upsert
    void upsert(Item... items);

    @Delete
    void delete(Item... items);

    @Query("DELETE FROM item")
    void deleteAll();
}
