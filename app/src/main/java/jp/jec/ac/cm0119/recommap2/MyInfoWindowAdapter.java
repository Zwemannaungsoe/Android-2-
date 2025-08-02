package jp.jec.ac.cm0119.recommap2;

import android.view.LayoutInflater;
import android.view.View;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.Marker;

final class MyInfoWindowAdapter implements GoogleMap.InfoWindowAdapter {
    @Nullable
    private final LayoutInflater layoutInflater;

    MyInfoWindowAdapter(@NonNull LayoutInflater layoutInflater){
        this.layoutInflater = layoutInflater;
    }

    @NonNull
    @Override
    public View getInfoContents(@NonNull Marker marker) {
        return null;
    }

    @Nullable
    @Override
    public View getInfoWindow(@NonNull Marker marker) {
        var view = layoutInflater.inflate(R.layout.my_info_window,null);
        render(marker, view);
        return view;
    }

    private void render(@NonNull final Marker marker,@NonNull final View view){
        ((TextView) view.findViewById(R.id.txt_name)).setText(marker.getTitle());

        if (marker.getSnippet() != null){
            var data = marker.getSnippet().split("\n");
            var comment = data[0];
            var rating = Float.parseFloat(data[1]);
            ((TextView) view.findViewById(R.id.txt_coment)).setText(comment);
            ((RatingBar) view.findViewById(R.id.rating_bar)).setRating(rating);
        }
    }
}
