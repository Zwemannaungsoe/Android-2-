package jp.jec.ac.cm0119.recommap2;


import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

@Database(entities = {Item.class}, version = 1, exportSchema = false)
@TypeConverters({Converters.class})
abstract class AppDatabase extends RoomDatabase{
    private static  volatile AppDatabase instance;

    abstract  ItemDao itemDao();

    @NonNull
    static  AppDatabase getInstance(@NonNull final Context context){
        if (instance != null){
            return instance;
        }else{
            synchronized (AppDatabase.class){
                if (instance == null){
                    instance = Room.databaseBuilder(context, AppDatabase.class,"app.db").build();
                }
                return instance;
            }
        }
    }
}
