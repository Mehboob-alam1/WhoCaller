/*
 * Company : AndroPlaza
 * Detailed : Software Development Company in Sri Lanka
 * Developer : Buddhika
 * Contact : mallikadias16@gmail.com
 * Whatsapp : +94764269207
 */

package com.naliya.whocaller.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.naliya.whocaller.R;
import com.naliya.whocaller.database.prefs.ProfilePrefHelper;
import com.naliya.whocaller.database.prefs.SettingsPrefHelper;
import com.naliya.whocaller.databinding.ActivitySplashBinding;
import com.naliya.whocaller.modal.UserProfile;
import com.naliya.whocaller.utils.Permission;
import com.naliya.whocaller.utils.PhoneNumberUtils;
import com.naliya.whocaller.utils.Utils;


@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    SettingsPrefHelper sharedPref;
    ProfilePrefHelper profilePrefHelper;
    private boolean isDataProcessVisible = true;
    private boolean isDataUseVisible = true;
    private boolean isEmpowerVisible = true;
    private boolean isPermissionVisible = true;


    ActivitySplashBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();
        setContentView(view);

        mAuth = FirebaseAuth.getInstance();
        sharedPref = new SettingsPrefHelper(this);
        profilePrefHelper = new ProfilePrefHelper(this);
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);


        if (sharedPref.getApp_permission()) {
            binding.permissions.setVisibility(View.GONE);
            checklogin();
        } else {
            binding.permissions.setVisibility(View.VISIBLE);
            window.setStatusBarColor(getResources().getColor(R.color.white, null));
            binding.btnAgree.setOnClickListener(v -> {
                binding.btnAgreeTxt.setVisibility(View.INVISIBLE);
                binding.btnAgreeProg.setVisibility(View.VISIBLE);
                permission();
            });
        }

        binding.togglePermission.setOnClickListener(v -> {
            if (isPermissionVisible) {
                binding.contentPermission.setVisibility(View.GONE);
            } else {
                binding.contentPermission.setVisibility(View.VISIBLE);
            }
            isPermissionVisible = !isPermissionVisible;
        });

        binding.toggleDataProcess.setOnClickListener(v -> {
            if (isDataProcessVisible) {
                binding.contentDataProcess.setVisibility(View.GONE);
            } else {
                binding.contentDataProcess.setVisibility(View.VISIBLE);
            }
            isDataProcessVisible = !isDataProcessVisible;
        });

        binding.toggleDataUse.setOnClickListener(v -> {
            if (isDataUseVisible) {
                binding.contentDataUse.setVisibility(View.GONE);
            } else {
                binding.contentDataUse.setVisibility(View.VISIBLE);
            }
            isDataUseVisible = !isDataUseVisible;
        });

        binding.toggleEmpower.setOnClickListener(v -> {
            if (isEmpowerVisible) {
                binding.contentEmpower.setVisibility(View.GONE);
            } else {
                binding.contentEmpower.setVisibility(View.VISIBLE);
            }
            isEmpowerVisible = !isEmpowerVisible;
        });

        binding.privacyLink.setOnClickListener(v -> {
            Intent intent = new Intent("android.intent.action.VIEW");
            intent.setData(Uri.parse(getResources().getString(R.string.privacy_policy_link)));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        });

        binding.termsLink.setOnClickListener(v -> {
            Intent intent = new Intent("android.intent.action.VIEW");
            intent.setData(Uri.parse(getResources().getString(R.string.terms_conditions_link)));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        });

    }

    private void permission() {
        Permission.requestPermissions(SplashActivity.this);
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        Permission.handlePermissionResult(requestCode, permissions, grantResults, new Permission.PermissionResultCallback() {
            @Override
            public void onPermissionsGranted() {
                sharedPref.setApp_permission(true);
                checklogin();
            }

            @Override
            public void onPermissionsDenied() {
                Toast.makeText(SplashActivity.this, "Permissions are required for this app to function properly", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void checklogin() {
        if (mAuth.getCurrentUser() != null) {

            String email = mAuth.getCurrentUser().getEmail();
            String phone = mAuth.getCurrentUser().getPhoneNumber();

            String nationalFormat = PhoneNumberUtils.toNationalFormat(phone, "US");
            if (nationalFormat != null) {
                phone = nationalFormat.replace(" ", "");

            }

            if (Utils.isNetworkAvailable(this)) {
                Utils.getSettingsData(this);
                UserProfile userProfile = new UserProfile(null, null, email, phone, null, null);
                Utils.getProfileData(SplashActivity.this, userProfile);
            } else {
                if (sharedPref.getApp_status() && profilePrefHelper.getStatus()) {
                    Utils.reDirectMainActivity(this);
                } else {
                    binding.btnAgreeTxt.setVisibility(View.VISIBLE);
                    binding.btnAgreeProg.setVisibility(View.GONE);
                    Utils.showToast(this, getString(R.string.check_internet));
                }

            }


        } else {
            if (Utils.isNetworkAvailable(this)) {
                Utils.getSettingsData(this);
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            } else {
                if (sharedPref.getApp_status() && profilePrefHelper.getStatus()) {
                    Utils.reDirectMainActivity(this);
                } else {
                    finish();
                    Utils.showToast(this, getString(R.string.check_internet));
                }

            }

        }

    }


}
