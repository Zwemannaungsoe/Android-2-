package jp.jec.ac.cm0119.recommap2;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.snackbar.Snackbar;

import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class SportAddActivity extends AppCompatActivity {
    @NonNull
    private LatLng currentLatLng = TestData.JEC_LATLNG;
    @NonNull
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_spot_add);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),(v,insets)->{
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left,systemBars.top,systemBars.right,systemBars.bottom);
            return insets;
        });
        var db = AppDatabase.getInstance(this);
        var itemDao = db.itemDao();
        var edtName = (EditText) findViewById(R.id.edt_name);
        var edtComment = (EditText) findViewById(R.id.edt_comment);
        var ratingBar = (RatingBar) findViewById(R.id.rating_bar);
        var spCategory = (Spinner) findViewById(R.id.sp_category);
        var btnAdd = findViewById(R.id.btn_add);

        var items = Arrays.stream(ItemCategory.values())
                .map(ItemCategory::getDisplayName)
                .collect(Collectors.toList());
        spCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1,items));
        var mapFragment = (SupportMapFragment)getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null){
            mapFragment.getMapAsync(googleMap -> {
                currentLatLng = TestData.JEC_LATLNG;
                initializeGoogleMap(googleMap,currentLatLng);
            });
        }
        btnAdd.setOnClickListener(v->{
            if (TextUtils.isEmpty(edtName.getText().toString()) ||
                    TextUtils.isEmpty(edtComment.getText().toString())){
                Snackbar.make(edtName, "あります",Snackbar.LENGTH_LONG).show();
                return;
            }
            var itemCategory = ItemCategory.values()[spCategory.getSelectedItemPosition()];
            var item = new Item(
                    edtName.getText().toString(), edtComment.getText().toString(),ratingBar.getRating(),
                    currentLatLng.latitude,currentLatLng.longitude,itemCategory

            );
            executorService.execute(()->{
                itemDao.upsert(item);
                runOnUiThread(()->{
                    Toast.makeText(this,"登録しました",Toast.LENGTH_SHORT).show();
                    finish();
                });
            });
        });

    }
    @Override
    protected void onDestroy(){
        super.onDestroy();
        executorService.shutdown();
    }
    static void start(Context context){
        Intent starter = new Intent(context, SpotEditActivity.class);
        context.startActivity(starter);
    }
    private void initializeGoogleMap(@NonNull final GoogleMap googleMap, @NonNull final LatLng location){
        var cameraPosition = new CameraPosition.Builder()
                .target(location)
                .zoom(15.5f)
                .build();
        googleMap.moveCamera(CameraUpdateFactory.newCameraPosition(cameraPosition));

        var options = new MarkerOptions()
                .position(location)
                .draggable(true);
        googleMap.addMarker(options);

        googleMap.setOnMarkerDragListener(new GoogleMap.OnMarkerDragListener() {
            @Override
            public void onMarkerDrag(@NonNull Marker marker) {

            }

            @Override
            public void onMarkerDragEnd(@NonNull Marker marker) {

            }

            @Override
            public void onMarkerDragStart(@NonNull Marker marker) {
                currentLatLng = marker.getPosition();

            }
        });



    }

}
