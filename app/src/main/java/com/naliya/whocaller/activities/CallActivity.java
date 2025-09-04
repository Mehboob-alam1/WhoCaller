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
import static com.naliya.whocaller.helpers.CallManager.hangUpCall;
import static com.naliya.whocaller.helpers.ContactsHelper.getContactNameFromLocal;
import static com.naliya.whocaller.utils.Utils.getContactImage;
import static com.naliya.whocaller.utils.Utils.isContactStarred;
import static com.naliya.whocaller.utils.Utils.isPhoneNumberSaved;
import static com.naliya.whocaller.utils.Utils.isValidName;

import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.telecom.Call;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.naliya.whocaller.R;
import com.naliya.whocaller.database.prefs.SettingsPrefHelper;
import com.naliya.whocaller.database.sqlite.BlockCallerDbHelper;
import com.naliya.whocaller.database.sqlite.ContactsDataDb;
import com.naliya.whocaller.databinding.ActivityCallBinding;
import com.naliya.whocaller.helpers.CallManager;
import com.naliya.whocaller.helpers.NotificationHelper;
import com.naliya.whocaller.modal.Contact;
import com.naliya.whocaller.modal.UserProfile;
import com.naliya.whocaller.utils.Utils;

import java.util.Objects;

public class CallActivity extends AppCompatActivity {

    LinearLayout endCallBtn;

    @SuppressLint("StaticFieldLeak")
    public static Button recordBtn;
    ImageView mergeCallBtn;

    @SuppressLint("StaticFieldLeak")
    public static ImageView muteBtn, speakerBtn, holdBtn, addCallBtn;

    private float dY;
    LinearLayout draggableButton;
    ImageView arrowUp, arrowDown, actionBtn;
    private float topLimit;
    private float bottomLimit;
    private boolean isButtonDragged = false;
    private float initialY;
    ObjectAnimator shinyAnimator;

    Button btn0, btn01, btn02, btn03, btn04, btn05, btn06, btn07, btn08, btn09, btnStar, btnHash;

    BottomSheetDialog keypadDialog;
    String keypadDialogTextViewText = "";

    @SuppressLint("StaticFieldLeak")
    public static TextView callerNameTV, callerPhoneNumberTV, callDurationTV, callingStatusTV;

    @SuppressLint("StaticFieldLeak")
    public static TextView incomingCallerPhoneNumberTV, incomingCallerNameTV, ringingStatusTV;

    RelativeLayout inProgressCallRLView, incomingRLView;

    public static boolean isMuted, isSpeakerOn, isCallOnHold;


    public static String PHONE_NUMBER, CALLER_NAME;

    public static String muteBtnName = "Mute", speakerBtnName = "Speaker On";


    private long startTime;
    private final Handler handler = new Handler();
    private Runnable updateDurationRunnable;
    ContactsDataDb contactsDataDb;
    Window window;
    ActivityCallBinding binding;
    SettingsPrefHelper settingsPrefHelper;
    BlockCallerDbHelper blockCallerDbHelper;


    @SuppressLint({"UseCompatTextViewDrawableApis", "SetTextI18n", "ClickableViewAccessibility", "UnspecifiedRegisterReceiverFlag"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCallBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();
        setContentView(view);

        settingsPrefHelper = new SettingsPrefHelper(this);
        contactsDataDb = new ContactsDataDb(this);

        blockCallerDbHelper = new BlockCallerDbHelper(this);

        window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.setStatusBarColor(getResources().getColor(R.color.colorPrimary, null));


        initializeValues();
        addLockScreenFlags();


        Log.d(MainActivity.TAG, "TOTAL_NUMBER_OF_CALLS: " + CallManager.NUMBER_OF_CALLS);
        Log.d(MainActivity.TAG, "TOTAL_NUMBER_OF_CALL_OBJECT: " + Utils.callList.size());

        setButtonsDisabled();


        Animation fadeOutAnimation = AnimationUtils.loadAnimation(this, R.anim.fade_out);


        fadeOutAnimation = new AlphaAnimation(1.0f, 0.0f);
        fadeOutAnimation.setDuration(300);

        shinyAnimator = ObjectAnimator.ofFloat(arrowUp, "alpha", 0f, 1f);
        shinyAnimator.setDuration(800);
        shinyAnimator.setRepeatMode(ObjectAnimator.REVERSE);
        shinyAnimator.setRepeatCount(ObjectAnimator.INFINITE);


        draggableButton.post(() -> {
            initialY = draggableButton.getY();
            topLimit = 0;
            bottomLimit = initialY + 320;
        });


        BroadcastReceiver broadcastReceiver = new BroadcastReceiver() {

            @SuppressLint({"SetTextI18n", "UseCompatLoadingForDrawables"})
            @Override
            public void onReceive(Context arg0, Intent intent) {

                String action = intent.getAction();
                Log.d("CallActivity", "BroadcastReceiver: Action received: " + action);


                switch (Objects.requireNonNull(action)) {
                    case "call_ended":
                        stopUpdatingDuration();
                        finishAndRemoveTask();

                        String name = "";


                        if (CALLER_NAME.isEmpty()) {
                            name = getContactNameFromLocal(PHONE_NUMBER, CallActivity.this);
                        } else {
                            name = CALLER_NAME;
                        }


                        if (settingsPrefHelper.getShowCallerId()) {
                            Intent contactDetailIntent = new Intent(CallActivity.this, CustomDialogActivity.class);
                            contactDetailIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            ContactsDataDb dbContactsHelper = new ContactsDataDb(CallActivity.this);

                            Contact contactdb = dbContactsHelper.getContactByPhoneNumber(PHONE_NUMBER);
                            if (contactdb != null) {
                                contactDetailIntent.putExtra("modal", contactdb);
                                startActivity(contactDetailIntent);
                            } else {
                                if (Utils.isNetworkAvailable(CallActivity.this)) {
                                    String finalName = name;
                                    Utils.getContactDataDetails(PHONE_NUMBER, new Utils.ContactDataCallback() {
                                        @Override
                                        public void onSuccess(Object data) {
                                            if (data != null) {
                                                if (data instanceof UserProfile) {
                                                    UserProfile profile = (UserProfile) data;
                                                    String displayName = profile.getFirstName() + " " + profile.getLastName();
                                                    dbContactsHelper.addContactOrUpdate(displayName, PHONE_NUMBER, true, false, "", "", null, null, "whocaller");
                                                    contactDetailIntent.putExtra("modal", contactdb);
                                                    startActivity(contactDetailIntent);

                                                } else if (data instanceof Contact) {
                                                    Contact contact = (Contact) data;
                                                    contact.setIsWho(false);
                                                    dbContactsHelper.addContactOrUpdate(contact);

                                                    contactDetailIntent.putExtra("modal", contactdb);
                                                    startActivity(contactDetailIntent);

                                                } else {
                                                    Log.e("ContactDataCallback", "Error: Unknown data type");
                                                    contactDetailIntent.putExtra("callerName", finalName);
                                                    contactDetailIntent.putExtra("callerNumber", PHONE_NUMBER);
                                                    startActivity(contactDetailIntent);

                                                }
                                            } else {
                                                Log.e("ContactDataCallback", "Error: Received null data");
                                                contactDetailIntent.putExtra("callerName", finalName);
                                                contactDetailIntent.putExtra("callerNumber", PHONE_NUMBER);
                                                startActivity(contactDetailIntent);
                                            }
                                        }

                                        @Override
                                        public void onError(String errorMessage) {
                                            Log.e("ContactDataCallback", "Error: " + errorMessage);
                                            contactDetailIntent.putExtra("callerName", finalName);
                                            contactDetailIntent.putExtra("callerNumber", PHONE_NUMBER);
                                            startActivity(contactDetailIntent);
                                        }
                                    });

                                } else {
                                    contactDetailIntent.putExtra("callerName", name);
                                    contactDetailIntent.putExtra("callerNumber", PHONE_NUMBER);
                                    startActivity(contactDetailIntent);
                                }
                            }
                        }


                        break;
                    case "call_answered":
                        inProgressCallRLView.setVisibility(View.VISIBLE);
                        incomingRLView.setVisibility(View.GONE);
                        startTime = System.currentTimeMillis();
                        startUpdatingDuration();
                        callDurationTV.setVisibility(View.VISIBLE);

                        if (Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1).getDetails().hasProperty(Call.Details.PROPERTY_CONFERENCE)) {
                            PHONE_NUMBER = "Conference";
                            CALLER_NAME = "Conference";
                        } else {
                            PHONE_NUMBER = Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1).getDetails().getHandle().getSchemeSpecificPart();

                            CALLER_NAME = getContactNameFromLocal(PHONE_NUMBER, CallActivity.this);
                            Contact contact = contactsDataDb.getContactByPhoneNumber(PHONE_NUMBER);

                            if (contact != null) {
                                CALLER_NAME = contact.getName();
                            } else {
                                if (Utils.isNetworkAvailable(CallActivity.this)) {
                                    getContactData();
                                }

                            }
                            callerNameTV.setText(CALLER_NAME);


                            executorService.execute(() -> mainHandler.post(() -> {
                                if (isContactStarred(PHONE_NUMBER, CallActivity.this)) {
                                    binding.favorite2.setImageResource(R.drawable.favorite_fill);
                                    binding.favorite2.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(CallActivity.this, R.color.white)));
                                }

                                if (isValidName(CALLER_NAME)) {
                                    Bitmap contactImage = getContactImage(CallActivity.this, PHONE_NUMBER);
                                    if (contactImage != null) {
                                        binding.profilePic2.setImageBitmap(contactImage);
                                    } else {
                                        binding.profilePic2.setImageDrawable(getResources().getDrawable(R.drawable.ic_avatar, null));
                                    }
                                } else {
                                    binding.profilePic2.setImageDrawable(getResources().getDrawable(R.drawable.ic_avatar, null));
                                }
                            }));


                            if (contact != null) {
                                if (contact.getCountryName() != null) {
                                    binding.countryName2.setVisibility(View.VISIBLE);
                                    binding.carriorName2.setVisibility(View.VISIBLE);
                                    binding.view2.setVisibility(View.VISIBLE);
                                    binding.countryName2.setText(contact.getCountryName());
                                    if (contact.getCarrierName() != null) {
                                        binding.carriorName2.setText(contact.getCarrierName());
                                    }
                                }

                                if (contact.isWho()) {
                                    binding.whoProfile2.setVisibility(View.VISIBLE);
                                }

                                if (contact.getContactsBy() != null) {
                                    executorService.execute(() -> mainHandler.post(() -> {
                                        if (contact.getContactsBy().equals("whocaller") || !isPhoneNumberSaved(PHONE_NUMBER, CallActivity.this)) {
                                            binding.whoLay2.setVisibility(View.VISIBLE);
                                        }
                                    }));
                                }


                                if (contact.isSpam()) {
                                    window.setStatusBarColor(getResources().getColor(R.color.red, null));
                                    binding.profilePic2.setImageDrawable(getResources().getDrawable(R.drawable.spam_circle, null));
                                    binding.inProgressCallRLView.setBackground(getDrawable(R.drawable.bg_red));
                                }
                                if (blockCallerDbHelper.isPhoneNumberBlocked(PHONE_NUMBER)) {
                                    window.setStatusBarColor(getResources().getColor(R.color.red, null));
                                    binding.profilePic2.setImageDrawable(getResources().getDrawable(R.drawable.block_circle, null));
                                    binding.inProgressCallRLView.setBackground(getDrawable(R.drawable.bg_red));
                                }

                            }


                        }

                        callerPhoneNumberTV.setText(PHONE_NUMBER);


                        if (isMuted) {
                            muteBtnName = "Unmute";
                        } else {
                            muteBtnName = "Mute";
                        }

                        if (isSpeakerOn) {
                            speakerBtnName = "Speaker Off";
                        } else {
                            speakerBtnName = "Speaker On";
                        }

                        if (isSpeakerOn) {
                            binding.speakerBtn.setBackgroundResource(R.drawable.rounded_padding_btn);
                            binding.speakerBtn.setImageTintList(ColorStateList.valueOf(getColor(R.color.white)));
                            NotificationHelper.createIngoingCallNotification(CallActivity.this, Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1), "01:12:00", speakerBtnName, muteBtnName);
                        }


                        if (!isMuted) {
                            binding.muteBtn.setEnabled(true);
                            binding.muteBtn.setClickable(true);
                            binding.muteBtn.setImageTintList(ColorStateList.valueOf(getColor(R.color.white)));
                            binding.muteBtn.setBackgroundResource(R.drawable.rounded_padding_btn);
                            binding.muteBtnTxt.setText(R.string.mute);
                            NotificationHelper.createIngoingCallNotification(CallActivity.this, Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1), "01:12:00", speakerBtnName, muteBtnName);
                        } else {
                            binding.muteBtn.setEnabled(true);
                            binding.muteBtn.setClickable(true);
                            binding.muteBtnTxt.setText(R.string.unmute);
                            binding.muteBtn.setBackgroundResource(R.drawable.rounded_fill_btn);
                            binding.muteBtn.setImageTintList(ColorStateList.valueOf(getColor(R.color.black)));
                            NotificationHelper.createIngoingCallNotification(CallActivity.this, Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1), "01:12:00", speakerBtnName, muteBtnName);
                        }


                        callingStatusTV.setText("Call in progress...");

                        break;
                    case "calling":
                        inProgressCallRLView.setVisibility(View.VISIBLE);
                        incomingRLView.setVisibility(View.GONE);

                        if (Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1).getDetails().hasProperty(Call.Details.PROPERTY_CONFERENCE)) {
                            PHONE_NUMBER = "Conference";
                            CALLER_NAME = "Conference";
                        } else {
                            PHONE_NUMBER = Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1).getDetails().getHandle().getSchemeSpecificPart();

                            CALLER_NAME = getContactNameFromLocal(PHONE_NUMBER, CallActivity.this);

                            Contact contact = contactsDataDb.getContactByPhoneNumber(PHONE_NUMBER);

                            if (contact != null) {
                                CALLER_NAME = contact.getName();
                            } else {
                                if (Utils.isNetworkAvailable(CallActivity.this)) {
                                    getContactData();
                                }
                            }
                            callerNameTV.setText(CALLER_NAME);


                            executorService.execute(() -> mainHandler.post(() -> {
                                if (isContactStarred(PHONE_NUMBER, CallActivity.this)) {
                                    binding.favorite2.setImageResource(R.drawable.favorite_fill);
                                    binding.favorite2.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(CallActivity.this, R.color.white)));
                                }
                                if (isValidName(CALLER_NAME)) {
                                    Bitmap contactImage = getContactImage(CallActivity.this, PHONE_NUMBER);
                                    if (contactImage != null) {
                                        binding.profilePic2.setImageBitmap(contactImage);
                                    } else {
                                        binding.profilePic2.setImageDrawable(getResources().getDrawable(R.drawable.ic_avatar, null));
                                    }
                                } else {
                                    binding.profilePic2.setImageDrawable(getResources().getDrawable(R.drawable.ic_avatar, null));
                                }
                            }));


                            if (contact != null) {
                                if (contact.getCountryName() != null) {
                                    binding.countryName2.setVisibility(View.VISIBLE);
                                    binding.carriorName2.setVisibility(View.VISIBLE);
                                    binding.view2.setVisibility(View.VISIBLE);
                                    binding.countryName2.setText(contact.getCountryName());
                                    if (contact.getCarrierName() != null) {
                                        binding.carriorName2.setText(contact.getCarrierName());
                                    }
                                }

                                if (contact.isWho()) {
                                    binding.whoProfile2.setVisibility(View.VISIBLE);
                                }

                                if (contact.getContactsBy() != null) {
                                    executorService.execute(() -> mainHandler.post(() -> {
                                        if (contact.getContactsBy().equals("whocaller") || !isPhoneNumberSaved(PHONE_NUMBER, CallActivity.this)) {
                                            binding.whoLay2.setVisibility(View.VISIBLE);
                                        }
                                    }));
                                }

                                if (contact.isSpam()) {
                                    window.setStatusBarColor(getResources().getColor(R.color.red, null));
                                    binding.profilePic2.setImageDrawable(getResources().getDrawable(R.drawable.spam_circle, null));
                                    binding.inProgressCallRLView.setBackground(getDrawable(R.drawable.bg_red));
                                }

                                if (blockCallerDbHelper.isPhoneNumberBlocked(PHONE_NUMBER)) {
                                    window.setStatusBarColor(getResources().getColor(R.color.red, null));
                                    binding.profilePic2.setImageDrawable(getResources().getDrawable(R.drawable.block_circle, null));
                                    binding.inProgressCallRLView.setBackground(getDrawable(R.drawable.bg_red));
                                }
                            }
                        }

                        callerPhoneNumberTV.setText(PHONE_NUMBER);


                        if (isMuted) {
                            muteBtnName = "Unmute";
                        } else {
                            muteBtnName = "Mute";
                        }

                        if (isSpeakerOn) {
                            speakerBtnName = "Speaker Off";
                        } else {
                            speakerBtnName = "Speaker On";
                        }

                        if (isSpeakerOn) {

                            binding.speakerBtn.setBackgroundResource(R.drawable.rounded_padding_btn);
                            binding.speakerBtn.setImageTintList(ColorStateList.valueOf(getColor(R.color.white)));
                            NotificationHelper.createIngoingCallNotification(CallActivity.this, Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1), "01:12:00", speakerBtnName, muteBtnName);
                        }


                        if (!isMuted) {
                            binding.muteBtn.setEnabled(true);
                            binding.muteBtn.setClickable(true);
                            binding.muteBtn.setBackgroundResource(R.drawable.rounded_padding_btn);
                            binding.muteBtn.setImageTintList(ColorStateList.valueOf(getColor(R.color.white)));

                            binding.muteBtnTxt.setText(R.string.mute);
                            NotificationHelper.createIngoingCallNotification(CallActivity.this, Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1), "01:12:00", speakerBtnName, muteBtnName);
                        } else {
                            binding.muteBtn.setEnabled(true);
                            binding.muteBtn.setClickable(true);
                            binding.muteBtnTxt.setText(R.string.unmute);
                            binding.muteBtn.setBackgroundResource(R.drawable.rounded_fill_btn);
                            binding.muteBtn.setImageTintList(ColorStateList.valueOf(getColor(R.color.black)));

                            NotificationHelper.createIngoingCallNotification(CallActivity.this, Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1), "01:12:00", speakerBtnName, muteBtnName);
                        }

                        callingStatusTV.setText("Calling...");

                        break;
                }
            }
        };

        IntentFilter filter = new IntentFilter();
        filter.addAction("call_ended");
        filter.addAction("call_answered");
        filter.addAction("calling");

        registerReceiver(broadcastReceiver, filter);


        draggableButton.setOnTouchListener((view1, motionEvent) ->

        {
            switch (motionEvent.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    dY = view1.getY() - motionEvent.getRawY();
                    isButtonDragged = false;
                    return true;

                case MotionEvent.ACTION_MOVE:
                    float newY = motionEvent.getRawY() + dY;

                    newY = Math.max(topLimit, Math.min(bottomLimit, newY));

                    draggableButton.setY(newY);
                    arrowUp.setY(newY - arrowUp.getHeight() - 70);
                    arrowDown.setY(newY + draggableButton.getHeight() + 70);

                    isButtonDragged = true;

                    if (arrowUp.getY() < topLimit) {
                        arrowUp.startAnimation(AnimationUtils.loadAnimation(CallActivity.this, R.anim.fade_out));
                    } else {
                        arrowUp.clearAnimation();
                        arrowUp.setAlpha(1.0f);

                        if (!shinyAnimator.isRunning()) {
                            shinyAnimator.start();
                        }
                    }

                    if (arrowDown.getY() > bottomLimit) {
                        arrowDown.startAnimation(AnimationUtils.loadAnimation(CallActivity.this, R.anim.fade_out));
                    } else {
                        arrowDown.clearAnimation();
                        arrowDown.setAlpha(1.0f);
                    }


                    return true;
                case MotionEvent.ACTION_UP:
                    if (isButtonDragged) {
                        if (draggableButton.getY() <= topLimit) {

                            CallManager.answerCall(Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1));
                            arrowDown.setVisibility(View.VISIBLE);
                            arrowUp.setVisibility(View.GONE);
                        } else if (draggableButton.getY() >= bottomLimit) {
                            hangUpCall(Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1));
                            arrowUp.setVisibility(View.VISIBLE);
                            arrowDown.setVisibility(View.GONE);
                        } else {

                            draggableButton.animate().y(initialY).setDuration(300).start();
                            arrowUp.animate().y(initialY - arrowUp.getHeight() - 70).setDuration(300).start();
                            arrowDown.animate().y(initialY + draggableButton.getHeight() + 70).setDuration(300).start();


                            arrowUp.clearAnimation();
                            arrowUp.setAlpha(1.0f);
                            if (!shinyAnimator.isRunning()) {
                                shinyAnimator.start();
                            }

                            arrowDown.clearAnimation();
                            arrowDown.setAlpha(1.0f);
                        }
                    }


                    if (draggableButton.getY() > 0) {
                        actionBtn.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.black, null)));
                    }
                    return true;
                default:
                    return false;
            }
        });


        endCallBtn.setOnClickListener(v ->

                hangUpCall(Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1)));

        binding.holdBtn.setOnClickListener(v ->

        {
            if (isCallOnHold) {
                CallManager.unholdCall(Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1));
                binding.holdBtn.setBackgroundResource(R.drawable.rounded_padding_btn);
                binding.holdBtn.setImageTintList(ColorStateList.valueOf(getColor(R.color.white)));
                isCallOnHold = false;
            } else {
                CallManager.holdCall(Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1));
                binding.holdBtn.setBackgroundResource(R.drawable.rounded_fill_btn);
                binding.holdBtn.setImageTintList(ColorStateList.valueOf(getColor(R.color.black)));
                isCallOnHold = true;
            }
        });

        binding.muteBtn.setOnClickListener(v ->

        {
            if (isMuted) {
                CallManager.muteCall(false);
                binding.muteBtn.setBackgroundResource(R.drawable.rounded_padding_btn);
                binding.muteBtn.setImageTintList(ColorStateList.valueOf(getColor(R.color.white)));
                binding.muteBtnTxt.setText(R.string.mute);
                isMuted = false;

                NotificationHelper.createIngoingCallNotification(CallActivity.this, Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1), "01:12:00", speakerBtnName, "Mute");
            } else {
                CallManager.muteCall(true);
                binding.muteBtn.setBackgroundResource(R.drawable.rounded_fill_btn);
                binding.muteBtn.setImageTintList(ColorStateList.valueOf(getColor(R.color.black)));
                binding.muteBtnTxt.setText(R.string.unmute);
                isMuted = true;

                NotificationHelper.createIngoingCallNotification(CallActivity.this, Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1), "01:12:00", speakerBtnName, "Unmute");
            }
        });

        binding.speakerBtn.setOnClickListener(v ->

        {
            if (isSpeakerOn) {
                CallManager.speakerCall(false);
                binding.speakerBtn.setBackgroundResource(R.drawable.rounded_padding_btn);
                binding.speakerBtn.setImageTintList(ColorStateList.valueOf(getColor(R.color.white)));
                isSpeakerOn = false;

                NotificationHelper.createIngoingCallNotification(CallActivity.this, Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1), "01:12:00", "Speaker On", muteBtnName);
            } else {
                CallManager.speakerCall(true);

                binding.speakerBtn.setBackgroundResource(R.drawable.rounded_fill_btn);
                binding.speakerBtn.setImageTintList(ColorStateList.valueOf(getColor(R.color.black)));
                isSpeakerOn = true;

                NotificationHelper.createIngoingCallNotification(CallActivity.this, Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1), "01:12:00", "Speaker Off", muteBtnName);
            }
        });

        binding.keyPadBtn.setOnClickListener(v ->

        {

            keypadDialog = new BottomSheetDialog(CallActivity.this);
            keypadDialog.setContentView(R.layout.in_progress_call_dialpad);
            keypadDialog.setCanceledOnTouchOutside(true);
            keypadDialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);

            ImageButton keypadCancelBtn = keypadDialog.findViewById(R.id.keypadCancelBtn);
            assert keypadCancelBtn != null;
            keypadCancelBtn.setOnClickListener(v1 -> keypadDialog.cancel());

            FloatingActionButton endCallBottomSheet = keypadDialog.findViewById(R.id.endCallBtnBottomSheet);
            assert endCallBottomSheet != null;
            endCallBottomSheet.setOnClickListener(v1 -> hangUpCall(Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1)));

            initBottomSheetBtnsAndPlayDTMFtones(Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1), keypadDialog, keypadDialog.findViewById(R.id.keypadDialogTextView));

            keypadDialog.show();
        });

        binding.addCallBtn.setOnClickListener(v ->

                startActivity(new Intent(this, MainActivity.class)));

        mergeCallBtn.setOnClickListener(v ->

        {
            Utils.callList.get(CallManager.NUMBER_OF_CALLS - 2).conference(Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1));
            Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1).mergeConference();
        });

    }

    @SuppressLint({"UseCompatTextViewDrawableApis", "UseCompatLoadingForDrawables"})
    @Override
    protected void onResume() {
        super.onResume();

        Log.d("CallActivity", "onResume");


        if (Utils.callList.size() >= 2) {

            mergeCallBtn.setVisibility(View.VISIBLE);

            binding.holdBtn.setEnabled(false);
            binding.holdBtn.setClickable(false);
            binding.holdBtn.setBackgroundResource(R.drawable.rounded_padding_btn);
            binding.holdBtn.setImageTintList(ColorStateList.valueOf(getColor(R.color.white)));

            binding.addCallBtn.setEnabled(false);
            binding.addCallBtn.setClickable(false);
            binding.addCallBtn.setBackgroundResource(R.drawable.rounded_padding_btn);
            binding.addCallBtn.setImageTintList(ColorStateList.valueOf(getColor(R.color.white)));
        } else {

            binding.holdBtn.setEnabled(true);
            binding.holdBtn.setClickable(true);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1).getDetails().getState() == Call.STATE_HOLDING) {
                    binding.holdBtn.setBackgroundResource(R.drawable.rounded_fill_btn);
                    binding.holdBtn.setImageTintList(ColorStateList.valueOf(getColor(R.color.black)));
                } else {
                    binding.holdBtn.setBackgroundResource(R.drawable.rounded_padding_btn);
                    binding.holdBtn.setImageTintList(ColorStateList.valueOf(getColor(R.color.white)));
                }
            }

            binding.addCallBtn.setEnabled(true);
            binding.addCallBtn.setClickable(true);
            binding.addCallBtn.setBackgroundResource(R.drawable.rounded_padding_btn);
            binding.addCallBtn.setImageTintList(ColorStateList.valueOf(getColor(R.color.white)));
        }


        int call_state = CallManager.HP_CALL_STATE;


        if (call_state == Call.STATE_CONNECTING) {
            Intent broadCastIntent = new Intent("calling");
            sendBroadcast(broadCastIntent);

        } else if (call_state == Call.STATE_DIALING) {
            Intent broadCastIntent = new Intent("calling");
            sendBroadcast(broadCastIntent);

        } else if (call_state == Call.STATE_ACTIVE || call_state == Call.STATE_HOLDING) {
            Intent broadCastIntent = new Intent("call_answered");
            sendBroadcast(broadCastIntent);

        } else if (call_state == Call.STATE_NEW) {
            Intent broadCastIntent = new Intent("calling");
            sendBroadcast(broadCastIntent);
        } else if (call_state == Call.STATE_RINGING) {
            PHONE_NUMBER = Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1).getDetails().getHandle().getSchemeSpecificPart();


            if (blockCallerDbHelper.isPhoneNumberBlocked(PHONE_NUMBER)) {
                hangUpCall(Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1));
            } else {
                shinyAnimator.start();
                inProgressCallRLView.setVisibility(View.GONE);
                incomingRLView.setVisibility(View.VISIBLE);

                if (CallManager.NUMBER_OF_CALLS > 0 && Utils.callList.size() > 0) {

                    PHONE_NUMBER = Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1).getDetails().getHandle().getSchemeSpecificPart();
                    CALLER_NAME = getContactNameFromLocal(PHONE_NUMBER, CallActivity.this);
                    Contact contact = contactsDataDb.getContactByPhoneNumber(PHONE_NUMBER);

                    if (contact != null) {
                        CALLER_NAME = contact.getName();
                        binding.whoLay.setVisibility(View.VISIBLE);
                    } else {
                        if (Utils.isNetworkAvailable(this)) {
                            getContactData();
                        }

                    }
                    incomingCallerNameTV.setText(CALLER_NAME);
                    incomingCallerPhoneNumberTV.setText(PHONE_NUMBER);


                    executorService.execute(() -> mainHandler.post(() -> {
                        if (isContactStarred(PHONE_NUMBER, this)) {
                            binding.favorite.setImageResource(R.drawable.favorite_fill);
                            binding.favorite.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.white)));
                        }

                        if (isValidName(CALLER_NAME)) {
                            Bitmap contactImage = getContactImage(CallActivity.this, PHONE_NUMBER);
                            if (contactImage != null) {
                                binding.profilePic.setImageBitmap(contactImage);
                            } else {
                                binding.profilePic.setImageDrawable(getResources().getDrawable(R.drawable.ic_avatar, null));
                            }
                        } else {
                            binding.profilePic.setImageDrawable(getResources().getDrawable(R.drawable.ic_avatar, null));
                        }
                    }));


                    if (contact != null) {
                        if (contact.getCountryName() != null) {
                            binding.countryName.setVisibility(View.VISIBLE);
                            binding.countryName.setText(contact.getCountryName());
                        }
                        if (contact.getCarrierName() != null) {
                            binding.carriorName.setVisibility(View.VISIBLE);
                            binding.carriorName.setText(contact.getCarrierName());
                        }
                        if (contact.isWho()) {
                            binding.whoProfile.setVisibility(View.VISIBLE);
                        }
                        if (contact.isSpam()) {
                            window.setStatusBarColor(getResources().getColor(R.color.red, null));
                            binding.profilePic.setImageDrawable(getResources().getDrawable(R.drawable.spam_circle, null));
                            binding.incomingRLView.setBackground(getDrawable(R.drawable.bg_red));
                        }
                        if (blockCallerDbHelper.isPhoneNumberBlocked(PHONE_NUMBER)) {
                            window.setStatusBarColor(getResources().getColor(R.color.red, null));
                            binding.profilePic2.setImageDrawable(getResources().getDrawable(R.drawable.block_circle, null));
                            binding.inProgressCallRLView.setBackground(getDrawable(R.drawable.bg_red));
                        }
                    }

                    NotificationHelper.createOutgoingNotification(this, Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1));
                }
            }

        } else if (call_state == Call.STATE_DISCONNECTED) {
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (keypadDialog != null) {
            if (keypadDialog.isShowing()) {
                keypadDialog.dismiss();
            }
        }
    }

    private void initializeValues() {
        endCallBtn = findViewById(R.id.endCallBtn);

        muteBtn = findViewById(R.id.muteBtn);
        speakerBtn = findViewById(R.id.speakerBtn);
        holdBtn = findViewById(R.id.holdBtn);
        recordBtn = findViewById(R.id.recordBtn);
        addCallBtn = findViewById(R.id.addCallBtn);
        mergeCallBtn = findViewById(R.id.mergeCallBtn);

        draggableButton = findViewById(R.id.draggable_button);
        arrowUp = findViewById(R.id.arrow_up);
        arrowDown = findViewById(R.id.arrow_down);
        actionBtn = findViewById(R.id.actionBtn);

        callerNameTV = findViewById(R.id.callerName);
        callerPhoneNumberTV = findViewById(R.id.callerPhoneNumber);
        callDurationTV = findViewById(R.id.callingDuration);
        callingStatusTV = findViewById(R.id.callingStatus);

        inProgressCallRLView = findViewById(R.id.inProgressCallRLView);
        incomingRLView = findViewById(R.id.incomingRLView);

        incomingCallerPhoneNumberTV = findViewById(R.id.incomingCallerPhoneNumberTV);
        incomingCallerNameTV = findViewById(R.id.incomingCallerNameTV);
        ringingStatusTV = findViewById(R.id.ringingStatus);

    }

    @SuppressLint("SetTextI18n")
    private void initBottomSheetBtnsAndPlayDTMFtones(Call call, BottomSheetDialog keypadDialog, TextView keypadDialogTextView) {

        btn0 = keypadDialog.findViewById(R.id.btn0);
        btn01 = keypadDialog.findViewById(R.id.btn01);
        btn02 = keypadDialog.findViewById(R.id.btn02);
        btn03 = keypadDialog.findViewById(R.id.btn03);
        btn04 = keypadDialog.findViewById(R.id.btn04);
        btn05 = keypadDialog.findViewById(R.id.btn05);
        btn06 = keypadDialog.findViewById(R.id.btn06);
        btn07 = keypadDialog.findViewById(R.id.btn07);
        btn08 = keypadDialog.findViewById(R.id.btn08);
        btn09 = keypadDialog.findViewById(R.id.btn09);
        btnStar = keypadDialog.findViewById(R.id.btnStar);
        btnHash = keypadDialog.findViewById(R.id.btnHash);

        btn0.setOnClickListener(v -> {
            CallManager.playDtmfTone(call, '0');
            keypadDialogTextViewText = keypadDialogTextView.getText().toString();
            keypadDialogTextView.setText(keypadDialogTextViewText + "0");
        });

        btn0.setOnLongClickListener(v -> {
            String keypadDialogTextViewText = keypadDialogTextView.getText().toString();
            keypadDialogTextView.setText(keypadDialogTextViewText + "+");
            return true;
        });

        btn01.setOnClickListener(v -> {
            CallManager.playDtmfTone(call, '1');
            keypadDialogTextViewText = keypadDialogTextView.getText().toString();
            keypadDialogTextView.setText(keypadDialogTextViewText + "1");
        });
        btn02.setOnClickListener(v -> {
            CallManager.playDtmfTone(call, '2');
            keypadDialogTextViewText = keypadDialogTextView.getText().toString();
            keypadDialogTextView.setText(keypadDialogTextViewText + "2");
        });
        btn03.setOnClickListener(v -> {
            CallManager.playDtmfTone(call, '3');
            keypadDialogTextViewText = keypadDialogTextView.getText().toString();
            keypadDialogTextView.setText(keypadDialogTextViewText + "3");
        });
        btn04.setOnClickListener(v -> {
            CallManager.playDtmfTone(call, '4');
            keypadDialogTextViewText = keypadDialogTextView.getText().toString();
            keypadDialogTextView.setText(keypadDialogTextViewText + "4");
        });
        btn05.setOnClickListener(v -> {
            CallManager.playDtmfTone(call, '5');
            keypadDialogTextViewText = keypadDialogTextView.getText().toString();
            keypadDialogTextView.setText(keypadDialogTextViewText + "5");
        });
        btn06.setOnClickListener(v -> {
            CallManager.playDtmfTone(call, '6');
            keypadDialogTextViewText = keypadDialogTextView.getText().toString();
            keypadDialogTextView.setText(keypadDialogTextViewText + "6");
        });
        btn07.setOnClickListener(v -> {
            CallManager.playDtmfTone(call, '7');
            keypadDialogTextViewText = keypadDialogTextView.getText().toString();
            keypadDialogTextView.setText(keypadDialogTextViewText + "7");
        });
        btn08.setOnClickListener(v -> {
            CallManager.playDtmfTone(call, '8');
            keypadDialogTextViewText = keypadDialogTextView.getText().toString();
            keypadDialogTextView.setText(keypadDialogTextViewText + "8");
        });
        btn09.setOnClickListener(v -> {
            CallManager.playDtmfTone(call, '9');
            keypadDialogTextViewText = keypadDialogTextView.getText().toString();
            keypadDialogTextView.setText(keypadDialogTextViewText + "9");
        });
        btnStar.setOnClickListener(v -> {
            CallManager.playDtmfTone(call, '*');
            keypadDialogTextViewText = keypadDialogTextView.getText().toString();
            keypadDialogTextView.setText(keypadDialogTextViewText + "*");
        });
        btnHash.setOnClickListener(v -> {
            CallManager.playDtmfTone(call, '#');
            keypadDialogTextViewText = keypadDialogTextView.getText().toString();
            keypadDialogTextView.setText(keypadDialogTextViewText + "#");
        });
    }

    @SuppressLint("UseCompatTextViewDrawableApis")
    private void setButtonsDisabled() {
        binding.muteBtn.setEnabled(false);
        binding.muteBtn.setClickable(false);
        binding.holdBtn.setEnabled(false);
        binding.holdBtn.setClickable(false);
        recordBtn.setEnabled(false);
        recordBtn.setClickable(false);
        binding.addCallBtn.setEnabled(false);
        binding.addCallBtn.setClickable(false);

    }

    private void addLockScreenFlags() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setTurnScreenOn(true);
        }

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED);
    }


    private void startUpdatingDuration() {
        updateDurationRunnable = new Runnable() {
            @Override
            public void run() {
                long currentTime = System.currentTimeMillis();
                long duration = currentTime - startTime;
                long seconds = (duration / 1000) % 60;
                long minutes = (duration / (1000 * 60)) % 60;
                long hours = (duration / (1000 * 60 * 60)) % 24;

                @SuppressLint("DefaultLocale") String time = String.format("%02d:%02d:%02d", hours, minutes, seconds);
                callDurationTV.setText(time);

                handler.postDelayed(this, 1000);
            }
        };

        handler.post(updateDurationRunnable);
    }

    private void stopUpdatingDuration() {
        if (handler != null && updateDurationRunnable != null) {
            handler.removeCallbacks(updateDurationRunnable);
        }
    }

    public void getContactData() {
        Utils.getContactDataDetails(PHONE_NUMBER, new Utils.ContactDataCallback() {
            @Override
            public void onSuccess(Object data) {
                if (data != null) {
                    if (data instanceof UserProfile) {
                        UserProfile profile = (UserProfile) data;
                        CALLER_NAME = profile.getFirstName() + " " + profile.getLastName();
                    } else if (data instanceof Contact) {
                        Contact contactz = (Contact) data;
                        CALLER_NAME = contactz.getName();
                    } else {
                        Log.e("CallActivity", "getContactDataDetails: Unknown data type");
                    }
                } else {
                    Log.e("CallActivity", "getContactDataDetails: null");
                }
            }

            @Override
            public void onError(String errorMessage) {
                Log.e("CallActivity", "getContactDataDetails: " + errorMessage);
                CALLER_NAME = getContactNameFromLocal(PHONE_NUMBER, CallActivity.this);
            }
        });
    }
}
