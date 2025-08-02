package jp.jec.ac.cm0119.recommap2;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;


@Entity
final class Item {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @NonNull
    private String name;
    @NonNull
    private String comment;

    private float rating;

    private double latitude;

    private double longitude;

    @NonNull
    private ItemCategory category;

    Item(@NonNull String name,@NonNull String comment,float rating,double latitude,
         double longitude,@NonNull ItemCategory category){
        this.name = name;
        this.comment = comment;
        this.rating = rating;
        this.latitude = latitude;
        this.longitude = longitude;
        this.category = category;
    }
    int getId(){
        return id;
    }
    void setId(int id){
        this.id = id;
    }

    @NonNull
    String getName(){
        return name;
    }
    void setName(@NonNull String name){
        this.name = name;
    }

    @NonNull
    String getComment(){
        return comment;
    }
    void setComment(@NonNull String comment){
        this.comment = comment;
    }
    float getRating(){
        return rating;
    }
    void setRating(float rating){
        this.rating = rating;
    }
    double getLongitude(){
        return longitude;
    }
    void setLatitude(double latitude){
        this.latitude = latitude;
    }
    @NonNull
    ItemCategory getCategory(){
        return category;
    }
    void setCategory(@NonNull ItemCategory category){
        this.category = category;
    }

    double getLatitude() {
        return latitude;
    }
}
