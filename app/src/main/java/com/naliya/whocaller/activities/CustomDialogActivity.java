/*
 * Company : AndroPlaza
 * Detailed : Software Development Company in Sri Lanka
 * Developer : Buddhika
 * Contact : mallikadias16@gmail.com
 * Whatsapp : +94764269207
 */

package com.naliya.whocaller.activities;

import static com.naliya.whocaller.activities.ContactDetailsActivity.executorService;
import static com.naliya.whocaller.activities.ContactDetailsActivity.mainHandler;
import static com.naliya.whocaller.utils.Utils.generateAvatar;
import static com.naliya.whocaller.utils.Utils.getLookupKeyFromPhoneNumber;
import static com.naliya.whocaller.utils.Utils.isPhoneNumberSaved;
import static com.naliya.whocaller.utils.Utils.isValidName;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.naliya.whocaller.R;
import com.naliya.whocaller.adapter.TagAdapter;
import com.naliya.whocaller.database.prefs.SettingsPrefHelper;
import com.naliya.whocaller.database.sqlite.BlockCallerDbHelper;
import com.naliya.whocaller.databinding.ActivityCustomDialogBinding;
import com.naliya.whocaller.modal.Contact;
import com.naliya.whocaller.utils.Utils;

public class CustomDialogActivity extends AppCompatActivity {

    Contact contactModal;
    Intent intent;

    ActivityCustomDialogBinding binding;
    boolean isBlock = false;

    BlockCallerDbHelper blockCallerDbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        intent = getIntent();


        binding = ActivityCustomDialogBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();
        setContentView(view);
        SettingsPrefHelper settingsPrefHelper = new SettingsPrefHelper(this);

        setFinishOnTouchOutside(false);

        Window window = getWindow();
        if (window != null) {
            WindowManager.LayoutParams params = window.getAttributes();

            switch (settingsPrefHelper.getCallerIdPosition()) {
                case "Top":
                    params.gravity = Gravity.TOP;
                    break;
                case "Center":
                    params.gravity = Gravity.CENTER;
                    break;
                case "Bottom":
                    params.gravity = Gravity.BOTTOM;
                    break;
                default:
                    params.gravity = Gravity.CENTER;
                    break;
            }

            params.width = WindowManager.LayoutParams.MATCH_PARENT;
            params.y = 0;
            window.setAttributes(params);
        }

        blockCallerDbHelper = new BlockCallerDbHelper(this);


        binding.closeIcon.setOnClickListener(v -> finish());


        if (intent.getParcelableExtra("modal") != null) {
            contactModal = intent.getParcelableExtra("modal");

            isBlock = blockCallerDbHelper.deleteBlockCallerByPhoneNumber(contactModal.getPhoneNumber());
            dialogAction(contactModal.getPhoneNumber(), contactModal.getName());
            binding.callerName.setText(Utils.toTextCase(contactModal.getName()));
            binding.callerNumber.setText(contactModal.getPhoneNumber());


            String CarrierName = contactModal.getCarrierName();
            String CountryName = contactModal.getCountryName();

            if (contactModal.getCarrierName() != null && !CarrierName.equals("null")) {
                binding.network.setText(contactModal.getCarrierName());
            }

            if (contactModal.getCountryName() != null && !CountryName.equals("null")) {
                binding.country.setText(contactModal.getCountryName());
            }

            if (contactModal.isWho()) {
                binding.whoProfile.setVisibility(View.VISIBLE);
            }
            binding.profilePic.setImageBitmap(generateAvatar(isValidName(contactModal.getName()) ? contactModal.getName() : "U"));

            if (contactModal.isSpam()) {
                binding.profilePic.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.spam_circle));
            }

            if (isBlock) {
                binding.blockTxt.setText(getString(R.string.unblock));
                binding.profilePic.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.block_circle));
            } else {
                binding.blockTxt.setText(getString(R.string.block));
            }

            if (contactModal.getTag() != null && !contactModal.getTag().equals("null") && !contactModal.getTag().isEmpty()) {
                binding.tagLay.setVisibility(View.VISIBLE);
                binding.tagName.setText(contactModal.getTag());
                binding.tagIcon.setImageDrawable(TagAdapter.getIcon(this, contactModal.getTag()));
            }

            binding.btnBlock.setOnClickListener(v -> showConfirmBlockDialog(contactModal.getPhoneNumber(), contactModal.getName()));

            binding.viewProfile.setOnClickListener(v -> {
                Intent contactDetailIntent = new Intent(CustomDialogActivity.this, ContactDetailsActivity.class);
                contactDetailIntent.putExtra("modal", contactModal);
                contactDetailIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(contactDetailIntent);
                finish();
            });

        }


        if (intent.getStringExtra("callerName") != null && intent.getStringExtra("callerNumber") != null) {
            String callerName = intent.getStringExtra("callerName");
            String callerNumber = intent.getStringExtra("callerNumber");

            isBlock = blockCallerDbHelper.deleteBlockCallerByPhoneNumber(callerNumber);
            dialogAction(callerNumber, callerName);
            binding.callerName.setText(Utils.toTextCase(callerName));
            binding.callerNumber.setText(callerNumber);

            if (isBlock) {
                binding.blockTxt.setText(getString(R.string.unblock));
                binding.profilePic.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.block_circle));
            } else {
                binding.blockTxt.setText(getString(R.string.block));
            }

            binding.network.setVisibility(View.GONE);
            binding.country.setVisibility(View.GONE);

            binding.profilePic.setImageBitmap(generateAvatar(isValidName(callerName) ? callerName : "U"));

            binding.btnBlock.setOnClickListener(v -> showConfirmBlockDialog(callerNumber, callerName));

            binding.viewProfile.setOnClickListener(v -> {
                Intent contactDetailIntent = new Intent(CustomDialogActivity.this, ContactDetailsActivity.class);
                contactDetailIntent.putExtra("name", callerName);
                contactDetailIntent.putExtra("phoneNumber", callerNumber);
                contactDetailIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(contactDetailIntent);
                finish();
            });

        }


    }

    public void dialogAction(String number, String name) {

        executorService.execute(() -> mainHandler.post(() -> {
            if (isPhoneNumberSaved(number, this)) {
                binding.btnSave.setVisibility(View.GONE);
                binding.btnEdit.setOnClickListener(v -> executorService.execute(() -> {
                    String lKey = getLookupKeyFromPhoneNumber(number, this);
                    mainHandler.post(() -> {
                        if (lKey != null) {
                            Utils.openContactEditPage(this, lKey);
                        }
                    });
                }));

            } else {
                binding.btnEdit.setVisibility(View.GONE);
                binding.btnSave.setOnClickListener(v -> Utils.openContactCreatePage(CustomDialogActivity.this, number, name));

            }
        }));


        binding.btnCall.setOnClickListener(v -> Utils.makeCall(number, CustomDialogActivity.this));
    }


    private void showConfirmBlockDialog(String number, String name) {

        String message;
        String title;

        if (isBlock) {
            message = "Do you want to Unblock this contact?";
            title = "Confirm Unblock";
        } else {
            message = "Do you want to block this contact?";
            title = "Confirm block";
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(message)
                .setTitle(title)
                .setPositiveButton("Yes", (dialog, id) -> {
                    if (isBlock) {
                        if (blockCallerDbHelper.deleteBlockCallerByPhoneNumber(number)) {
                            isBlock = false;

                        }
                    } else {
                        if (blockCallerDbHelper.addBlockCaller(name, number)) {
                            isBlock = true;

                        }
                    }
                })
                .setNegativeButton("No", (dialog, id) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
    }


}
