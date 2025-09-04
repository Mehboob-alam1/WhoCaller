/*
 * Company : AndroPlaza
 * Detailed : Software Development Company in Sri Lanka
 * Developer : Buddhika
 * Contact : mallikadias16@gmail.com
 * Whatsapp : +94764269207
 */

package com.naliya.whocaller.activities;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import com.naliya.whocaller.BuildConfig;
import com.naliya.whocaller.R;
import com.naliya.whocaller.ads.Ads;
import com.naliya.whocaller.databinding.ActivityAboutBinding;
import com.naliya.whocaller.utils.Utils;


public class AboutActivity extends AppCompatActivity {
    ActivityAboutBinding binding;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAboutBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();
        setContentView(view);
        binding.version.setText(getString(R.string.version) + " " + BuildConfig.VERSION_CODE + " (" + BuildConfig.VERSION_NAME + ")");
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);

        binding.backBtn.setOnClickListener(v -> callback.handleOnBackPressed());


        if (Utils.isNetworkAvailable(this)) {
            Ads ads = new Ads();
            ads.loadingNativeAdSmall(this);
        }
    }

}