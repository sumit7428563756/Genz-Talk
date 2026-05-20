package com.genz.genztalks.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.genz.genztalks.R;
import com.genz.genztalks.activities.post.NewPostActivity;
import com.genz.genztalks.adapter.MediaAdapter;
import com.genz.genztalks.utils.MediaItem;

import java.util.ArrayList;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class AddPostFragment extends Fragment {

    private static final int MAX_MEDIA = 5;

    private TextView next;
    private ImageView back;
    private RecyclerView recyclerView;
    private MediaAdapter adapter;

    private ArrayList<MediaItem> mediaList = new ArrayList<>();

    public AddPostFragment() {
        super(R.layout.fragment_add_post);
    }

    private final ActivityResultLauncher<Intent> mediaPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {

                if (result.getResultCode() == requireActivity().RESULT_OK && result.getData() != null) {

                    Intent data = result.getData();
                    int currentCount = mediaList.size();

                    // MULTIPLE
                    if (data.getClipData() != null) {

                        int count = data.getClipData().getItemCount();

                        if (currentCount + count > MAX_MEDIA) {
                            Toast.makeText(getContext(), "You can select max " + MAX_MEDIA + " items", Toast.LENGTH_SHORT).show();
                            count = MAX_MEDIA - currentCount;
                        }

                        for (int i = 0; i < count; i++) {

                            Uri uri = data.getClipData().getItemAt(i).getUri();
                            String type = requireContext().getContentResolver().getType(uri);

                            Log.d("AddPostFragment", "Multi URI = " + uri);
                            Log.d("AddPostFragment", "Multi TYPE = " + type);

                            if (type != null && (type.startsWith("image") || type.startsWith("video"))) {
                                mediaList.add(new MediaItem(uri.toString(), type));
                            }

                            try {
                                requireContext().getContentResolver().takePersistableUriPermission(
                                        uri,
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                                );
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }

                    // SINGLE
                    else if (data.getData() != null) {

                        if (currentCount < MAX_MEDIA) {

                            Uri uri = data.getData();
                            String type = requireContext().getContentResolver().getType(uri);

                            Log.d("AddPostFragment", "Single URI = " + uri);
                            Log.d("AddPostFragment", "Single TYPE = " + type);

                            if (type != null && (type.startsWith("image") || type.startsWith("video"))) {
                                mediaList.add(new MediaItem(uri.toString(), type));
                            }

                            try {
                                requireContext().getContentResolver().takePersistableUriPermission(
                                        uri,
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                                );
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } else {
                            Toast.makeText(getContext(), "You can select max " + MAX_MEDIA + " items", Toast.LENGTH_SHORT).show();
                        }
                    }

                    adapter.notifyDataSetChanged();
                }
            });

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.mediaRecycler);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));

        adapter = new MediaAdapter(getContext(), mediaList);
        recyclerView.setAdapter(adapter);

        next = view.findViewById(R.id.next);
        back = view.findViewById(R.id.back8);

        // hide back button (because bottom nav)
        back.setVisibility(View.GONE);

        // open picker automatically
        openMediaPicker();


        requireActivity().getOnBackPressedDispatcher().addCallback(
                getViewLifecycleOwner(),
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {

                        if (requireActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                            requireActivity().getSupportFragmentManager().popBackStack();
                        } else {
                            requireActivity().finish();
                        }
                    }
                }
        );

        view.findViewById(R.id.btnSelectMedia).setOnClickListener(v -> openMediaPicker());

        next.setOnClickListener(v -> {
            if (mediaList.size() < 1) {
                Toast.makeText(getContext(), "Select at least 1 media", Toast.LENGTH_SHORT).show();
            } else {
                Intent intent = new Intent(getContext(), NewPostActivity.class);
                intent.putParcelableArrayListExtra("mediaList", (ArrayList<? extends Parcelable>) mediaList);
                startActivity(intent);
            }
        });
    }

    private void openMediaPicker() {

        if (mediaList.size() >= MAX_MEDIA) {
            Toast.makeText(getContext(), "You can select max " + MAX_MEDIA + " items", Toast.LENGTH_SHORT).show();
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

        mediaPickerLauncher.launch(intent);
    }
}
