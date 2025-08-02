package jp.jec.ac.cm0119.recommap2;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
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

public class SpotEditActivity  extends AppCompatActivity {
    private static final String KEY_ITEM_ID = "ITEM_ID";
    @NonNull
    private LatLng currentLatLng = TestData.JEC_LATLNG;

    @NonNull
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle saveInstanceState){
        super.onCreate(saveInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_spot_edit);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),(v,insets)->{
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left,systemBars.top,systemBars.right,systemBars.bottom);
            return insets;
        });
        var itemId = getIntent().getIntExtra(KEY_ITEM_ID,-1);
        var db = AppDatabase.getInstance(this);
        var itemDao = db.itemDao();
        var txtID = (TextView) findViewById(R.id.txt_id);
        var edtName = (EditText) findViewById(R.id.edt_name);
        var edtComment = (EditText) findViewById(R.id.edt_comment);
        var ratingBar = (RatingBar) findViewById(R.id.rating_bar);
        var spCategory = (Spinner)  findViewById(R.id.sp_category);
        var btnUpdate = findViewById(R.id.btn_update);
        var btnDelete = findViewById(R.id.btn_delete);

        var items = Arrays.stream(ItemCategory.values())
                .map(ItemCategory::getDisplayName).collect(Collectors.toList());
        spCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items));

        var mapFragment =
                (SupportMapFragment)getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null){
            mapFragment.getMapAsync(googleMap -> {
                executorService.execute(() ->{
                    var item = itemDao.findById(itemId);
                    Log.d("ShopEditActivity", "item" + item);
                    if (item == null){
                        runOnUiThread(() -> {
                            Toast.makeText(this,"編集対象のデータが見つかりません",Toast.LENGTH_LONG).show();
                            finish();
                        });
                        return;
                    }
                    currentLatLng = new LatLng(item.getLatitude(),item.getLongitude());
                    runOnUiThread(()->{
                        txtID.setText("id" + item.getId());
                        edtName.setText(item.getName());
                        edtComment.setText(item.getComment());
                        ratingBar.setRating(item.getRating());
                        spCategory.setSelection(item.getCategory().ordinal());
                        initializeGoogleMap(googleMap, currentLatLng);
                    });
                });
            });
        }
        btnDelete.setOnClickListener(v ->{
            executorService.execute(()-> {
                var item = itemDao.findById(itemId);
                if (item == null){
                    runOnUiThread(()->{
                        Toast.makeText(this,"削除対象のデータが見つかりません",Toast.LENGTH_LONG).show();
                        finish();
                    });
                    return;
                }
                itemDao.delete(item);

                runOnUiThread(() -> {
                    Toast.makeText(this, "削除しました",Toast.LENGTH_SHORT).show();
                    finish();
                });
            });
        });
        btnUpdate.setOnClickListener(v->{
            if (TextUtils.isEmpty(edtName.getText().toString()) ||
                    TextUtils.isEmpty(edtComment.getText().toString())){
                Snackbar.make(edtName, "あります",Snackbar.LENGTH_LONG).show();
                return;
            }
            var itemCategory = ItemCategory.values()[spCategory.getSelectedItemPosition()];

            executorService.execute(()->{
                var item = itemDao.findById(itemId);
                if (item == null) {
                    runOnUiThread(() -> {
                        Toast.makeText(this, "登録しました", Toast.LENGTH_SHORT).show();
                    });
                    return;
                }
                item.setName(edtName.getText().toString());
                item.setComment(edtComment.getText().toString());
                item.setRating(ratingBar.getRating());
                item.setLatitude(currentLatLng.latitude);
                item.setCategory(itemCategory);
                itemDao.upsert(item);

                runOnUiThread(() -> {
                    Toast.makeText(this,"更新しました",Toast.LENGTH_SHORT).show();
                    finish();
                });
            });
        });
    }
    @Override
    protected void  onDestroy(){
        super.onDestroy();
        executorService.shutdown();
    }
    static void start(Context context, int id){
        Intent starter = new Intent(context, SpotEditActivity.class);
        starter.putExtra(KEY_ITEM_ID, id);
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

        googleMap.setOnMarkerDragListener(new GoogleMap.OnMarkerDragListener(){
            @Override
            public void onMarkerDragStart(@NonNull Marker marker){

            }
            @Override
            public void onMarkerDrag(@NonNull Marker marker){

            }
            @Override
            public void onMarkerDragEnd(@NonNull Marker marker){
                currentLatLng = marker.getPosition();
            }
        });
    }

}
