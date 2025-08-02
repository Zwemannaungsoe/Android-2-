package jp.jec.ac.cm0119.recommap2;

import androidx.annotation.NonNull;

import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;

enum ItemCategory {
    RAMEN( "ラーメン", BitmapDescriptorFactory.HUE_RED),
    CONVENIENCE_STORE("コンビニエンスストア",BitmapDescriptorFactory.HUE_ORANGE),

    JEC("日本電子 建物",BitmapDescriptorFactory.HUE_GREEN);

    @NonNull
    private final String displayName;
    private final float hue;

    ItemCategory(@NonNull String displayName, float hue) {
        this.displayName = displayName;
        this.hue = hue;
    }
    @NonNull
    String getDisplayName(){
        return displayName;
    }
    float getHue(){
        return hue;
    }
}
