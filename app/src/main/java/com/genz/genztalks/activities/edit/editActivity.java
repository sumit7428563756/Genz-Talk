package com.genz.genztalks.activities.edit;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.genz.genztalks.activities.creator.GtCreatorActivity;
import com.genz.genztalks.activities.creator.creatorActivity;
import com.genz.genztalks.activities.creator.creatorSplashActivity;
import com.genz.genztalks.activities.creator.creatorStatus;
import com.genz.genztalks.activities.home.HomeActivity2;
import com.genz.genztalks.activities.withdraw.bankActivity;
import com.genz.genztalks.activities.withdraw.manageBankActivity;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.helper.MyUCropActivity;
import com.genz.genztalks.model.data.profileData;
import com.genz.genztalks.model.data.userLoginData;
import com.genz.genztalks.model.response.ProfileResponse;
import com.genz.genztalks.network.ApiConstants;
import com.genz.genztalks.utils.SharedPref;
import com.google.android.material.switchmaterial.SwitchMaterial;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;
import com.genz.genztalks.R;
import com.genz.genztalks.network.MainViewModel;
import com.google.android.material.button.MaterialButton;
import com.yalantis.ucrop.UCrop;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class editActivity extends BaseActivity {

    private ImageView back2, profileimg2, banner2;
    private MaterialButton editSave, btn,bank;

    private EditText edName, edAge, edBio;

    private MainViewModel viewModel;

    private SwitchMaterial mySwitch;

    private TextView edPrivate;

    private TextView edMobile;

    private ProgressBar progressBar;

    private RadioButton radioMale, radioFemale;

    private ImageView selectedImageView;

    private boolean isImageChanged = false;

    private int isFav = 0;
    private String favStatus = null;

    private Uri cameraImageUri;

    private Bitmap profileBitmap;
    private Bitmap bannerBitmap;


    //CropLauncher
    private final ActivityResultLauncher<Intent> cropLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            Uri croppedUri = UCrop.getOutput(result.getData());
                            if (croppedUri != null && selectedImageView != null) {

                                Glide.with(this)
                                        .load(croppedUri)
                                        .into(selectedImageView);
                                isImageChanged = true;

                                try {
                                    Bitmap bitmap = MediaStore.Images.Media.getBitmap(
                                            getContentResolver(),
                                            croppedUri
                                    );

                                    if (selectedImageView == profileimg2) {
                                        profileBitmap = bitmap;
                                    } else if (selectedImageView == banner2) {
                                        bannerBitmap = bitmap;
                                    }

                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                    }
            );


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


    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_edit);
        setStatusBar(Color.TRANSPARENT);

        getWindow().setNavigationBarColor(getResources().getColor(R.color.wallet_page_bg));

        back2 = findViewById(R.id.back2);
        banner2 = findViewById(R.id.editBanner);
        profileimg2 = findViewById(R.id.profileimg2);
        editSave = findViewById(R.id.editSave);
        edName = findViewById(R.id.edName);
        edAge = findViewById(R.id.edAge);
        edBio = findViewById(R.id.edBio);
        radioFemale = findViewById(R.id.radioFemale2);
        radioMale = findViewById(R.id.radioMale2);
        mySwitch = findViewById(R.id.switchMaterial);
        progressBar = findViewById(R.id.progressBar5);
        btn = findViewById(R.id.genzCard);
        edPrivate = findViewById(R.id.editPrivate);
        edMobile = findViewById(R.id.edMobile);
        bank = findViewById(R.id.bankBtn);

        userLoginData cachedUser = SharedPref.getInstance(this).getUser();
        if (cachedUser != null && cachedUser.getMobile() != null
                && !cachedUser.getMobile().isEmpty()) {
            edMobile.setText(cachedUser.getMobile());
        }

        bank.setOnClickListener(view -> {
            startActivity(new Intent(this, manageBankActivity.class));
        });

        edBio.setSingleLine(false);
        edBio.setMaxLines(6);
        edBio.setVerticalScrollBarEnabled(true);
        edBio.setMovementMethod(new android.text.method.ScrollingMovementMethod());

        btn.setOnClickListener(view -> {

            Intent intent;

            if (isFav == 0 && favStatus == null) {

                intent = new Intent(this, creatorSplashActivity.class);

            } else if (isFav == 0 && "pending".equalsIgnoreCase(favStatus)) {

                intent = new Intent(this, creatorStatus.class);

            } else if (isFav == 1 && "pending".equalsIgnoreCase(favStatus)) {

                intent = new Intent(this, creatorStatus.class);

            } else if (isFav == 1 && "accepted".equalsIgnoreCase(favStatus)) {

                intent = new Intent(this, GtCreatorActivity.class);

            } else if (isFav == 0 && "rejected".equalsIgnoreCase(favStatus)) {

                intent = new Intent(this, creatorStatus.class);

            } else {

                intent = new Intent(this, creatorSplashActivity.class);
            }

            startActivity(intent);
        });

        edBio.setOnTouchListener((v, event) -> {
            v.getParent().requestDisallowInterceptTouchEvent(true);

            if ((event.getAction() & android.view.MotionEvent.ACTION_MASK)
                    == android.view.MotionEvent.ACTION_UP) {
                v.getParent().requestDisallowInterceptTouchEvent(false);
            }
            return false;
        });


        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        back2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        radioMale.setOnClickListener(view -> {
            radioMale.setChecked(true);
            radioFemale.setChecked(false);
        });

        radioFemale.setOnClickListener(view -> {
            radioFemale.setChecked(true);
            radioMale.setChecked(false);
        });

        mySwitch.setChecked(false);
        edPrivate.setText("Public");

        mySwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {

            if (isFav == 1 && isChecked) {

                // Reset switch back to OFF
                mySwitch.setChecked(false);

                edPrivate.setText("Public");

                Toast.makeText(this,
                        "You are GenZ Creator, you can't make your profile private",
                        Toast.LENGTH_SHORT).show();

                return;
            }

            if (isChecked) {
                edPrivate.setText("Private");
            } else {
                edPrivate.setText("Public");
            }

        });

        profileimg2.setOnClickListener(view -> {
            selectedImageView = profileimg2;
            showPickerDialog();
        });

        banner2.setOnClickListener(view -> {
            selectedImageView = banner2;
            showPickerDialog();
        });

        editSave.setOnClickListener(view -> updateProfile());

        getProfile();
    }

    private void startCrop(Uri sourceUri) {

        Uri destinationUri = Uri.fromFile(
                new File(getCacheDir(), "cropped_" + System.currentTimeMillis() + ".jpg")
        );

        UCrop.Options options = new UCrop.Options();
        options.setCompressionQuality(90);
        options.setFreeStyleCropEnabled(true);

        if (selectedImageView == profileimg2) {
            options.withAspectRatio(1, 1);
        } else {
            options.withAspectRatio(16, 9);
        }

        Intent intent = UCrop.of(sourceUri, destinationUri)
                .withOptions(options)
                .getIntent(this);

        intent.setClass(this, MyUCropActivity.class);

        cropLauncher.launch(intent);
    }


    private void getProfile() {
        userLoginData user = SharedPref.getInstance(editActivity.this).getUser();
        int userId = user.getId();
        viewModel.getProfile(userId).observe(this, profileResponseResource -> {
            if (profileResponseResource == null) return;

            switch (profileResponseResource.status) {

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);
                    ProfileResponse response = profileResponseResource.data;

                    if (response != null && response.getUserProfile() != null) {

                        profileData data = response.getUserProfile();

                        edName.setText(data.getFullName());
                        edAge.setText(String.valueOf(data.getAge()));
                        edBio.setText(data.getBio());

                        if (data.getMobile() != null && !data.getMobile().isEmpty()) {
                            edMobile.setText(data.getMobile());
                        } else if (edMobile.getText() == null
                                || edMobile.getText().toString().trim().isEmpty()
                                || "—".contentEquals(edMobile.getText())) {
                            edMobile.setText("Not available");
                        }

                        String avatarUrl = ApiConstants.IMAGE_BASE_URL + data.getAvatarUrl();
                        String bannerUrl = ApiConstants.IMAGE_BASE_URL + data.getBannerUrl();

                        if (data.getAvatarUrl() != null && !data.getAvatarUrl().isEmpty()) {
                            Glide.with(this)
                                    .load(avatarUrl)
                                    .override(300,300)
                                    .circleCrop()
                                    .placeholder(R.drawable.logo)
                                    .into(profileimg2);
                        }else {
                            Glide.with(this)
                                    .load(R.drawable.logo)
                                    .circleCrop()
                                    .into(profileimg2);
                        }


                        if (data.getBannerUrl() != null && !data.getBannerUrl().isEmpty()) {
                            Glide.with(this)
                                    .load(bannerUrl)
                                    .override(1200, 600)
                                    .centerCrop()
                                    .placeholder(R.drawable.logo)
                                    .into(banner2);
                        } else {

                            Glide.with(this)
                                    .load(R.drawable.logo)
                                    .centerCrop()
                                    .into(banner2);
                        }


                        mySwitch.setChecked(data.getIsPrivate() == 1);

                        if (data.getIsPrivate() == 1) {
                            edPrivate.setText("Private");
                        } else {
                            edPrivate.setText("Public");
                        }

                        if (isFav == 1 && mySwitch.isChecked()) {
                            mySwitch.setChecked(false);
                            edPrivate.setText("Public");
                        }

                        if (data.getGender() != null) {
                            if (data.getGender().equalsIgnoreCase("male")) {
                                radioMale.setChecked(true);
                                radioFemale.setChecked(false);
                            } else if (data.getGender().equalsIgnoreCase("female")) {
                                radioFemale.setChecked(true);
                                radioMale.setChecked(false);
                            }
                        }


                        isFav = data.getIsFav();
                        favStatus = data.getFavStatus();
                    }
                    break;


                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, profileResponseResource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }

    public void updateProfile() {

        String fullName = edName.getText().toString().trim();
        String age = edAge.getText().toString().trim();
        String bio = edBio.getText().toString().trim();
        boolean isPrivate = mySwitch.isChecked();

        String gender = "";
        if (radioMale.isChecked()) gender = "male";
        else if (radioFemale.isChecked()) gender = "female";

        if (fullName.isEmpty()) {
            edName.setError("Enter name");
            edName.requestFocus();
            return;
        }

        if (age.isEmpty()) {
            edAge.setError("Enter age");
            edAge.requestFocus();
            return;
        }

        if (gender.isEmpty()) {
            Toast.makeText(this, "Select Gender", Toast.LENGTH_SHORT).show();
            return;
        }

        editSave.setEnabled(false);
        editSave.setAlpha(0.6f);

        File bannerFile = null;

        File avatarFile = null;


        if (profileBitmap != null) {
            avatarFile = bitmapToFile(profileBitmap, "profile.jpg");
        }

        if (bannerBitmap != null) {
            bannerFile = bitmapToFile(bannerBitmap, "banner.jpg");
        }

        viewModel.updateProfile(fullName, bio, age, gender, isPrivate, avatarFile, bannerFile)
                .observe(this, resource -> {
                    switch (resource.status) {
                        case LOADING:
                            progressBar.setVisibility(View.VISIBLE);
                            break;
                        case SUCCESS:
                            progressBar.setVisibility(View.GONE);

                            editSave.setEnabled(true);
                            editSave.setAlpha(1f);

                            Toast.makeText(this, "Profile Update Successfully", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(editActivity.this, HomeActivity2.class));
                            finish();
                            break;
                        case ERROR:
                            progressBar.setVisibility(View.GONE);

                            editSave.setEnabled(true);
                            editSave.setAlpha(1f);
                            Toast.makeText(this, "failed", Toast.LENGTH_SHORT).show();
                            break;
                    }
                });
    }


    private File bitmapToFile(Bitmap bitmap, String fileName) {
        try {
            File file = new File(getCacheDir(), fileName);
            file.createNewFile();

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, bos);
            byte[] bitmapData = bos.toByteArray();

            FileOutputStream fos = new FileOutputStream(file);
            fos.write(bitmapData);
            fos.flush();
            fos.close();

            return file;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }


    private void showPickerDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.pic_picker);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        dialog.getWindow().setGravity(Gravity.CENTER);

        dialog.findViewById(R.id.picCamera).setOnClickListener(v -> {
            dialog.dismiss();
            openCameraSafe();
        });

        dialog.findViewById(R.id.picGallery).setOnClickListener(v -> {
            dialog.dismiss();
            openGallery();
        });

        dialog.show();
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        galleryLauncher.launch(intent);
    }

    private void openCameraSafe() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA},
                    101
            );
        } else {
            openCamera();
        }
    }


    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "profile_image");
        cameraImageUri = getContentResolver()
                .insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

        intent.putExtra(MediaStore.EXTRA_OUTPUT, cameraImageUri);
        cameraLauncher.launch(intent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 101) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                openCamera();
            } else {
                // Permission denied
                Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        }
    }


}
