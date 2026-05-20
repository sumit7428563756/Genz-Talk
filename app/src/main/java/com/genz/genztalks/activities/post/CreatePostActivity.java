package com.genz.genztalks.activities.post;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.genz.genztalks.R;
import com.genz.genztalks.adapter.MediaAdapter;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.utils.MediaItem;

import java.util.ArrayList;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class CreatePostActivity extends BaseActivity {

    private static final int PICK_MEDIA = 101;
    private static final int MAX_MEDIA = 5;

    private TextView next,upload;

    private ImageView back;
    private RecyclerView recyclerView;
    private MediaAdapter adapter;
    private ArrayList<MediaItem> mediaList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        setContentView(R.layout.activity_create_post);
        setStatusBar(Color.BLACK);
//        getWindow().setStatusBarColor(android.graphics.Color.BLACK);
        getWindow().setNavigationBarColor(android.graphics.Color.BLACK);
//        WindowInsetsControllerCompat controller =
//                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
//        if (controller != null) {
//            controller.setAppearanceLightStatusBars(false);
//            controller.setAppearanceLightNavigationBars(false);
//        }
        recyclerView = findViewById(R.id.mediaRecycler);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new MediaAdapter(this, mediaList);
        recyclerView.setAdapter(adapter);
        next = findViewById(R.id.next);
        back = findViewById(R.id.back8);


        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        openMediaPicker();

        findViewById(R.id.btnSelectMedia).setOnClickListener(v -> openMediaPicker());

        next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mediaList.size() < 1) {
                    Toast.makeText(CreatePostActivity.this, "Select at least 1 media", Toast.LENGTH_SHORT).show();
                } else {
                    Intent intent = new Intent(CreatePostActivity.this, NewPostActivity.class);
                    intent.putParcelableArrayListExtra("mediaList", (ArrayList<? extends Parcelable>) mediaList);
                    startActivity(intent);
                    finish();
                }
            }
        });

    }

    private void openMediaPicker() {
        if (mediaList.size() >= MAX_MEDIA) {
            Toast.makeText(this, "You can select  max " + MAX_MEDIA + " items", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                "image/*",
                "video/*",
                "image/gif"
        });
        startActivityForResult(intent, PICK_MEDIA);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_MEDIA && resultCode == RESULT_OK && data != null) {

            int currentCount = mediaList.size();

            // 🔹 MULTIPLE MEDIA
            if (data.getClipData() != null) {

                int count = data.getClipData().getItemCount();

                if (currentCount + count > MAX_MEDIA) {
                    Toast.makeText(this, "You can select max " + MAX_MEDIA + " items", Toast.LENGTH_SHORT).show();
                    count = MAX_MEDIA - currentCount;
                }

                for (int i = 0; i < count; i++) {
                    Uri uri = data.getClipData().getItemAt(i).getUri();
                    String type = getContentResolver().getType(uri);

                    Log.d("CreatePost", "Multi URI = " + uri);
                    Log.d("CreatePost", "Multi TYPE = " + type);

                    if (type != null && (type.startsWith("image") || type.startsWith("video"))) {
                        mediaList.add(new MediaItem(uri.toString(), type));
                    }
                }

            }
            // 🔹 SINGLE MEDIA
            else if (data.getData() != null) {

                if (currentCount < MAX_MEDIA) {

                    Uri uri = data.getData();
                    String type = getContentResolver().getType(uri);

                    Log.d("CreatePost", "Single URI = " + uri);
                    Log.d("CreatePost", "Single TYPE = " + type);

                    if (type != null && (type.startsWith("image") || type.startsWith("video"))) {
                        mediaList.add(new MediaItem(uri.toString(), type));

                        try {
                            getContentResolver().takePersistableUriPermission(
                                    uri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            );
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                } else {
                    Toast.makeText(this, "You can select max " + MAX_MEDIA + " items", Toast.LENGTH_SHORT).show();
                }
            }

            adapter.notifyDataSetChanged();
        }
    }

}
