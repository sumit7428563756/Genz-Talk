package com.genz.genztalks.activities.creator;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.media.Image;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.genz.genztalks.R;
import com.genz.genztalks.activities.authentication.ForgotActivity;
import com.genz.genztalks.activities.authentication.LoginActivity;
import com.genz.genztalks.activities.edit.editActivity;
import com.genz.genztalks.adapter.CreatorFormAdapter;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.model.data.FeeData;
import com.genz.genztalks.model.data.profileData;
import com.genz.genztalks.model.data.requirementsData;
import com.genz.genztalks.model.data.userLoginData;
import com.genz.genztalks.model.response.ProfileResponse;
import com.genz.genztalks.model.response.favResponse;
import com.genz.genztalks.network.ApiConstants;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.utils.SharedPref;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;


@AndroidEntryPoint
public class creatorActivity extends BaseActivity {


    private ImageView back;

    private ProgressBar progressBar;

    private RecyclerView recyclerView;
    private View loadingOverlay;

    private MainViewModel viewModel;

    private ImageView selectedImageView;

    private TextView load;
    private TextView loadSubTxt;
    private ImageView successIcon;
    private String submissionFeeText = "";


    private ActivityResultLauncher<String[]> permissionLauncher;

    private CreatorFormAdapter adapter;

    private enum DocumentType {
        FRONT,
        BACK,
        SELFIE
    }

    private DocumentType currentDocumentType = null;

    private Uri cameraImageUri;
    private Bitmap frontBitmap, backBitmap;
    private Uri selfieVideoUri;

    private String edName = "";
    private String edBio = "";
    private List<String> questionList = new ArrayList<>();

    private boolean isImageChanged = false;


    private final ActivityResultLauncher<Intent> videoLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            selfieVideoUri = result.getData().getData();

                            if (adapter != null) {
                                adapter.setSelfieVideo(selfieVideoUri);
                            }
                        }
                    });
    private final ActivityResultLauncher<Intent> cropLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {

                            Uri croppedUri = UCrop.getOutput(result.getData());
                            if (croppedUri == null) return;

                            try {
                                Bitmap bitmap = MediaStore.Images.Media
                                        .getBitmap(getContentResolver(), croppedUri);

                                if (currentDocumentType == DocumentType.FRONT) {
                                    frontBitmap = bitmap;
                                    adapter.setFrontImage(croppedUri);
                                }

                                if (currentDocumentType == DocumentType.BACK) {
                                    backBitmap = bitmap;
                                    adapter.setBackImage(croppedUri);
                                }

                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }
                    });


    //Gallery Launcher
    private final ActivityResultLauncher<Intent> galleryLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            Uri imageUri = result.getData().getData();
                            if (imageUri != null) {
                                startCrop(imageUri);
                            }
                        }
                    });

    // Camera launcher
    private final ActivityResultLauncher<Intent> cameraLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && cameraImageUri != null) {
                            startCrop(cameraImageUri);
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        setContentView(R.layout.activity_creator);
        setStatusBar(Color.TRANSPARENT);
//        getWindow().setStatusBarColor(android.graphics.Color.BLACK);
        getWindow().setNavigationBarColor(getResources().getColor(R.color.wallet_page_bg));
//        WindowInsetsControllerCompat controller =
//                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
//        if (controller != null) {
//            controller.setAppearanceLightStatusBars(false);
//            controller.setAppearanceLightNavigationBars(false);
//        }
        progressBar = findViewById(R.id.progressBar4);
        recyclerView = findViewById(R.id.formRecycler);
        back = findViewById(R.id.back2);
        load = findViewById(R.id.loadTxt);
        loadSubTxt = findViewById(R.id.loadSubTxt);
        loadingOverlay = findViewById(R.id.loadingOverlay);
        successIcon = findViewById(R.id.successIcon);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                result -> {

                    Boolean cameraGranted =
                            result.getOrDefault(Manifest.permission.CAMERA, false);

                    Boolean audioGranted =
                            result.getOrDefault(Manifest.permission.RECORD_AUDIO, false);

                    if (cameraGranted != null && cameraGranted &&
                            audioGranted != null && audioGranted) {

                        openVideoCamera();

                    } else {

                        Toast.makeText(this,
                                "Camera & Audio permission required",
                                Toast.LENGTH_LONG).show();
                    }
                }
        );


        getProfile();
        getFavRequirements();

    }


    private void getProfile() {
        userLoginData user = SharedPref.getInstance(this).getUser();
        int userId = user.getId();
        viewModel.getProfile(userId).observe(this, profileResponseResource -> {
            if (profileResponseResource == null) return;

            switch (profileResponseResource.status) {

                case LOADING:
                    // keep initial form loading lightweight
                    break;

                case SUCCESS:
                    ProfileResponse response = profileResponseResource.data;

                    if (response != null && response.getUserProfile() != null) {

                        profileData data = response.getUserProfile();

                        edName = data.getFullName();
                        edBio = data.getBio();

                        setupAdapter();
                    }
                    break;


                case ERROR:
                    Toast.makeText(this, profileResponseResource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }

    private void getFavRequirements() {

        viewModel.favRequirements().observe(this, response -> {

            if (response == null) return;

            switch (response.status) {

                case LOADING:
                    // keep initial form loading lightweight
                    break;

                case SUCCESS:
                    favResponse data = response.data;

                    if (data != null &&
                            data.getRequirementsData() != null &&
                            data.getRequirementsData().getFavQuestions() != null) {

                        questionList = data.getRequirementsData().getFavQuestions();

                        requirementsData req = data.getRequirementsData();

                        questionList = req.getFavQuestions();

                        FeeData fee = req.getFeeData();

                        if (fee != null) {
                            submissionFeeText = "Application Fee: "
                                    + fee.getAmount() + " "
                                    + fee.getCurrency();
                        }


                        setupAdapter();
                    }
                    break;

                case ERROR:
                    Toast.makeText(this, response.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


    private void startCrop(Uri sourceUri) {

        Uri destinationUri = Uri.fromFile(
                new File(getCacheDir(), "cropped_" + System.currentTimeMillis() + ".jpg")
        );

        UCrop.Options options = new UCrop.Options();
        options.setCompressionQuality(90);
        options.setFreeStyleCropEnabled(false);

        if (currentDocumentType == DocumentType.FRONT ||
                currentDocumentType == DocumentType.BACK) {

            options.withAspectRatio(4, 3); // ID card style
        }

        Intent cropIntent = UCrop.of(sourceUri, destinationUri)
                .withOptions(options)
                .getIntent(this);

        cropLauncher.launch(cropIntent);
    }

    private void setupAdapter() {

        if (edName.isEmpty() || questionList.isEmpty()) return;

        adapter = new CreatorFormAdapter(
                this,
                questionList,
                edName,
                edBio,
                submissionFeeText,
                new CreatorFormAdapter.OnHeaderActionListener() {
                    @Override
                    public void onFrontClick() {
                        currentDocumentType = DocumentType.FRONT;
                        openImagePicker();
                    }

                    @Override
                    public void onBackClick() {
                        currentDocumentType = DocumentType.BACK;
                        openImagePicker();
                    }

                    @Override
                    public void onSelfieClick() {
                        currentDocumentType = DocumentType.SELFIE;
                        openVideoCamera();
                    }
                },
                () -> submitApplication()
        );

        recyclerView.setAdapter(adapter);
    }


    private void submitApplication() {

        edName = adapter.getName();
        edBio = adapter.getBio();

        if (edName == null || edName.trim().isEmpty()) {
            Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show();
            return;
        }

        if (edBio == null || edBio.trim().isEmpty()) {
            Toast.makeText(this, "Please enter your bio", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> answers = adapter.getAnswers();

        for (String ans : answers) {
            if (ans == null || ans.trim().isEmpty()) {
                Toast.makeText(this, "Please fill all answers", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        if (adapter.getFrontImageUri() == null ||
                adapter.getBackImageUri() == null ||
                adapter.getSelfieVideoUri() == null) {

            Toast.makeText(this, "Upload all required documents", Toast.LENGTH_SHORT).show();
            return;
        }

        File frontFile = uriToFile(adapter.getFrontImageUri());
        File backFile = uriToFile(adapter.getBackImageUri());
        File videoFile = uriToFile(adapter.getSelfieVideoUri());

        viewModel.favApply(
                edName,
                edBio,
                answers,
                frontFile,
                backFile,
                videoFile
        ).observe(this, resource -> {

            switch (resource.status) {

                case LOADING:
                    showSubmittingOverlay();
                    break;

                case SUCCESS:
                    showSuccessOverlay();
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        Intent intent = new Intent(this, creatorStatus.class);
                        startActivity(intent);
                        finish();
                    }, 750);
                    break;

                case ERROR:
                    hideOverlay();
                    String message = resource.message == null || resource.message.trim().isEmpty()
                            ? "Submission failed. Please try again."
                            : resource.message;
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                    break;
            }
        });
    }

    private void showSubmittingOverlay() {
        if (adapter != null) {
            adapter.setSubmitting(true);
        }
        loadingOverlay.setAlpha(0f);
        loadingOverlay.setVisibility(View.VISIBLE);
        loadingOverlay.animate().alpha(1f).setDuration(180).start();
        successIcon.setVisibility(View.GONE);
        progressBar.setVisibility(View.VISIBLE);
        load.setText("Submitting your application...");
        loadSubTxt.setVisibility(View.VISIBLE);
        loadSubTxt.setText("Please wait, this may take a few seconds");
    }

    private void showSuccessOverlay() {
        progressBar.setVisibility(View.GONE);
        successIcon.setVisibility(View.VISIBLE);
        load.setText("Application submitted successfully");
        loadSubTxt.setVisibility(View.VISIBLE);
        loadSubTxt.setText("Taking you to the status screen...");
    }

    private void hideOverlay() {
        if (adapter != null) {
            adapter.setSubmitting(false);
        }
        loadingOverlay.animate()
                .alpha(0f)
                .setDuration(150)
                .withEndAction(() -> {
                    loadingOverlay.setVisibility(View.GONE);
                    loadingOverlay.setAlpha(1f);
                    successIcon.setVisibility(View.GONE);
                    progressBar.setVisibility(View.GONE);
                })
                .start();
    }

    private void openVideoCamera() {

        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED
                ||
                ContextCompat.checkSelfPermission(this,
                        Manifest.permission.RECORD_AUDIO)
                        != PackageManager.PERMISSION_GRANTED) {

            permissionLauncher.launch(new String[]{
                    Manifest.permission.CAMERA,
                    Manifest.permission.RECORD_AUDIO
            });

            return;
        }

        Intent intent = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_DURATION_LIMIT, 15);
        videoLauncher.launch(intent);
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    private File uriToFile(Uri uri) {

        File file = new File(getCacheDir(),
                "upload_" + System.currentTimeMillis());

        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            FileOutputStream outputStream = new FileOutputStream(file);

            byte[] buf = new byte[1024];
            int len;

            while ((len = inputStream.read(buf)) > 0) {
                outputStream.write(buf, 0, len);
            }

            outputStream.close();
            inputStream.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return file;
    }


}
