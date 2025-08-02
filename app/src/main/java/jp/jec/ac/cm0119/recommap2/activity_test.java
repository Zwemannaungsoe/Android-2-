package jp.jec.ac.cm0119.recommap2;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class activity_test extends AppCompatActivity {
    private static final String TAG = "TestActivity";
    @NonNull
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @NonNull
    private GoogleMap googleMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_test);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        var mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);

        if(mapFragment != null){
            mapFragment.getMapAsync(googleMap -> {
                this.googleMap = googleMap;

                //カメラの設定
                var cameraPosition = new CameraPosition.Builder()
                        .target(TestData.JEC_LATLNG)
                        .zoom(15.5f)
                        .build();
                googleMap.moveCamera(CameraUpdateFactory.newCameraPosition(cameraPosition));
                //googleMap
                registerGoogleMapEvents();

                //googleMap
                addMarkers(Arrays.asList(TestData.TEST_ITEMS));
            });
        }
        findViewById(R.id.btn_add).setOnClickListener(v -> {
            executorService.execute(()->{
                var testItems = TestData.createTestItems(this,10);
                runOnUiThread(() -> addMarkers(testItems));
            });
        });
        findViewById(R.id.btn_delete_all).setOnClickListener(v -> {
            if (googleMap != null){
                googleMap.clear();
            }
        });

        var chipGroup = (ChipGroup) findViewById(R.id.chip_group_item_category);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {

            Log.d(TAG, "checkedIds:"+ checkedIds);

            var isJecChecked = checkedIds.contains(R.id.chip_jec);
            Log.d(TAG, "isChecked:" + isJecChecked);
        });
        //END



        var chipJec = (Chip) findViewById(R.id.chip_jec);
        Log.d(TAG, "isChecked" + chipJec.isChecked());

    }
    @Override
    protected void onDestroy(){
        super.onDestroy();
        executorService.shutdown();
    }
    static void start(Context context){
        var starter = new Intent(context, activity_test.class);
        context.startActivity(starter);
    }

    private void addMarkers(@NonNull final List<TestData.TestItem> items){
        if (googleMap == null)return;

        for (var item: items){
            var options = new MarkerOptions()
                    .title(item.name())
                    .snippet(item.comment())
                    .position(new LatLng(item.latitude(),item.longitude()))
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE))
                    .draggable(true);
            googleMap.addMarker(options);
        }
    }
    private void registerGoogleMapEvents(){
        if (googleMap == null) return;

        googleMap.setOnCameraMoveListener(() -> {
            Log.d(TAG, "CmaeraMoveStarted");
        });
        googleMap.setOnCameraIdleListener(() ->{
            Log.d(TAG,"CameraIdle");
        });
        googleMap.setOnInfoWindowClickListener(marker -> {
            Log.d(TAG, "InfoWindowClick");
        });
        googleMap.setOnInfoWindowLongClickListener(marker -> {
            Log.d(TAG, "InfoWindowLongClick");
        });
        googleMap.setOnMarkerClickListener(marker -> {
            Log.d(TAG,"MarkerClick");
            return false;
        });
        googleMap.setOnMarkerDragListener(new GoogleMap.OnMarkerDragListener() {
            @Override
            public void onMarkerDrag(@NonNull Marker marker) {
                Log.d(TAG, "onMarkerDrag");
            }

            @Override
            public void onMarkerDragEnd(@NonNull Marker marker) {
                Log.d(TAG, "onMarkerDragEnd");

            }

            @Override
            public void onMarkerDragStart(@NonNull Marker marker) {
                Log.d(TAG, "onMarkerDragStart");
            }
        });
    }
    public static final LatLng JEC_LATLNG = new LatLng(35.698528899254484,139.69809016114817);
}