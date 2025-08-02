package jp.jec.ac.cm0119.recommap2;

import androidx.room.TypeConverter;

public class Converters {

    @TypeConverter
    public static String fromItemCategory(ItemCategory category) {
        return category.name();
    }

    @TypeConverter
    public static ItemCategory toItemCategory(String name) {
        return ItemCategory.valueOf(name);
    }
}

