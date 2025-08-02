package jp.jec.ac.cm0119.recommap2;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.CheckResult;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class MapsActivity extends AppCompatActivity {
    @NonNull
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    @Nullable
    private GoogleMap googleMap;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_maps);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),(v,insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left,systemBars.top,systemBars.right,systemBars.bottom);
            return insets;
        });
        var appDatabase = AppDatabase.getInstance(this);
        var itemDao = appDatabase.itemDao();
        var mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if(mapFragment != null){
            mapFragment.getMapAsync(googleMap ->{
                this.googleMap = googleMap;
                var cameraPosition = new CameraPosition.Builder()
                .target(TestData.JEC_LATLNG)
                        .zoom(15.5f)
                        .build();
                googleMap.moveCamera(CameraUpdateFactory.newCameraPosition(cameraPosition));
                var myInfoWindowAdapter = new MyInfoWindowAdapter(getLayoutInflater());
                googleMap.setInfoWindowAdapter(myInfoWindowAdapter);

                registerGoogleMapEvents();
            });
        }
        itemDao.getAllAsLiveData().observe(this,items -> {
            var checkedItemCategories = getCheckedItemCategories();
            var filterItems = items.stream()
            .filter(item -> checkedItemCategories.stream().anyMatch(category -> item.getCategory() == category))
                    .collect(Collectors.toList());

            if (googleMap != null){
                googleMap.clear();
                addMarkers(filterItems);
            }
        });
        findViewById(R.id.fab_add).setOnClickListener(v -> {
            SportAddActivity.start(this);
        });
        findViewById(R.id.fab_delete_all).setOnClickListener(v -> {
            executorService.execute(itemDao::deleteAll);
        });
        var chipGroup = (ChipGroup) findViewById(R.id.chip_group_item_category);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            executorService.execute(() -> {
                var filterItems = itemDao.filterByCategory(getCheckedItemCategories());
                runOnUiThread(() -> {
                    if (googleMap != null){
                        googleMap.clear();
                        addMarkers(filterItems);
                    }
                });
            });
        });
    }
    @Override
    protected void onDestroy(){
        super.onDestroy();
        executorService.shutdown();
    }
    @NonNull
    @CheckResult
    private List<ItemCategory> getCheckedItemCategories(){
        var itemCategories = new ArrayList<ItemCategory>();
        var chipCon = (Chip) findViewById(R.id.chip_convenience_store);
        var chipRamen = (Chip) findViewById(R.id.chip_ramen);
        var chipJec = (Chip)findViewById(R.id.chip_jec);
        if (chipCon.isChecked()){
            itemCategories.add(ItemCategory.CONVENIENCE_STORE);
        }
        if (chipRamen.isChecked()){
            itemCategories.add(ItemCategory.RAMEN);
        }
        if (chipJec.isChecked()){
            itemCategories.add(ItemCategory.JEC);
        }
        return itemCategories;
    }
    private  void  addMarkers(@NonNull final List<Item> items){
        if (googleMap == null) return;

        for (var item : items){
            var snippet = item.getComment()+"\n"+item.getRating()+"\n"+item.getId();
            var options = new MarkerOptions()
                    .title(item.getName())
                    .snippet(snippet)
                    .position(new LatLng(item.getLatitude(), item.getLongitude()))
                    .icon(BitmapDescriptorFactory.defaultMarker(item.getCategory().getHue()))
                    .draggable(false);
            googleMap.addMarker(options);
        }
    }
    private  void registerGoogleMapEvents(){
        if (googleMap == null) return;

        googleMap.setOnInfoWindowClickListener(marker -> {
            if (marker.getSnippet() == null) return;
            var data = marker.getSnippet().split("\n");
            var id = Integer.parseInt(data[2]);
            SpotEditActivity.start(this, id);
        });
    }
    static void start(@NonNull final Context context){
        var starter = new Intent(context,MapsActivity.class);
        context.startActivity(starter);
    }
 }
