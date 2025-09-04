/*
 * Company : AndroPlaza
 * Detailed : Software Development Company in Sri Lanka
 * Developer : Buddhika
 * Contact : mallikadias16@gmail.com
 * Whatsapp : +94764269207
 */

package com.naliya.whocaller.services;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.os.Build;
import android.os.Bundle;
import android.telecom.Call;
import android.telecom.InCallService;
import android.telecom.TelecomManager;
import android.telecom.VideoProfile;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;

import com.naliya.whocaller.R;
import com.naliya.whocaller.activities.CallActivity;
import com.naliya.whocaller.activities.MainActivity;
import com.naliya.whocaller.databinding.ActivityCallBinding;
import com.naliya.whocaller.helpers.CallManager;
import com.naliya.whocaller.helpers.NotificationHelper;
import com.naliya.whocaller.utils.Utils;

public class CallService extends InCallService {

    int call_state;
    ActivityCallBinding binding;

    @SuppressLint({"SetTextI18n", "UseCompatTextViewDrawableApis"})
    @Override
    public void onCallAdded(Call call) {
        super.onCallAdded(call);


        Log.d(MainActivity.TAG, "onCallAdded: Service");
        Log.d(MainActivity.TAG, "onCallAdded: Call Details: " + call.getDetails().toString());

        if (call.getDetails().hasProperty(Call.Details.PROPERTY_CONFERENCE)) {


            Utils.callList.clear();
            CallActivity.callerNameTV.setText("Conference Call");
            CallActivity.callerPhoneNumberTV.setText("");

            CallActivity.addCallBtn.setEnabled(true);
            CallActivity.addCallBtn.setClickable(true);
            binding.addCallBtn.setBackgroundResource(R.drawable.rounded_padding_btn);
            binding.addCallBtn.setImageTintList(ColorStateList.valueOf(getColor(R.color.white)));


            CallActivity.holdBtn.setEnabled(true);
            CallActivity.holdBtn.setClickable(true);
            binding.holdBtn.setBackgroundResource(R.drawable.rounded_fill_btn);
            binding.holdBtn.setImageTintList(ColorStateList.valueOf(getColor(R.color.black)));


            String speakerBtnName, muteBtnName;

            if (CallActivity.isSpeakerOn) {
                speakerBtnName = "Speaker Off";
            } else {
                speakerBtnName = "Speaker On";
            }

            if (CallActivity.isMuted) {
                muteBtnName = "Unmute";
            } else {
                muteBtnName = "Mute";
            }

            NotificationHelper.createIngoingCallNotification(this, call, "12:00:4", speakerBtnName, muteBtnName);
        } else {
            // Handle regular call
            handleOutgoingCall(call);
        }

        Utils.callList.add(call);
        CallManager.inCallService = this;
        CallManager.NUMBER_OF_CALLS = Utils.callList.size();

        Log.d(MainActivity.TAG, "onCallAdded: NUM " + CallManager.NUMBER_OF_CALLS);

        call.registerCallback(CallManager.callback);


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            call_state = call.getDetails().getState();
        } else {
            TelephonyManager telephonyManager = (TelephonyManager) getApplication().getSystemService(Context.TELEPHONY_SERVICE);
            if (telephonyManager != null) {
                call_state = telephonyManager.getCallState();
            } else {
                call_state = TelephonyManager.CALL_STATE_IDLE;
            }
        }


        CallManager.HP_CALL_STATE = call.getState();


        if (call.getState() == Call.STATE_RINGING) {
            Intent intent = new Intent(this, CallActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_BROUGHT_TO_FRONT | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } else if (call.getState() == Call.STATE_CONNECTING || call_state == Call.STATE_DIALING) {
            Intent intent = new Intent(this, CallActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);

        } else if (call.getState() == Call.STATE_NEW) {
            Intent intent = new Intent(this, CallActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        }
    }


    private void handleOutgoingCall(Call call) {
        int subscriptionId = SubscriptionManager.getDefaultVoiceSubscriptionId();
        if (subscriptionId != SubscriptionManager.INVALID_SUBSCRIPTION_ID) {
            Bundle extras = new Bundle();
            extras.putInt(TelecomManager.EXTRA_START_CALL_WITH_VIDEO_STATE, VideoProfile.STATE_AUDIO_ONLY);
            extras.putInt(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, subscriptionId);

            TelecomManager telecomManager = (TelecomManager) getSystemService(Context.TELECOM_SERVICE);
            if (telecomManager != null) {
                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
                    return;
                }
                telecomManager.placeCall(call.getDetails().getHandle(), extras);
            }

            NotificationHelper.createOutgoingNotification(this, call);
        } else {
            Log.e(MainActivity.TAG, "Invalid subscription ID");
        }


    }


    @Override
    public void onCallRemoved(Call call) {
        Toast.makeText(this, "Call ended", Toast.LENGTH_SHORT).show();

        if (Utils.callList.size() > 0) {

            NotificationHelper.createIngoingCallNotification(this, Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1), "00:12:45", CallActivity.speakerBtnName, CallActivity.muteBtnName);
            CallManager.HP_CALL_STATE = Call.STATE_ACTIVE;

            Log.d(MainActivity.TAG, "onCallRemoved:........ " + call.getDetails().getDisconnectCause().toString());
        } else {
            Log.d(MainActivity.TAG, "onCallRemoved:________ " + call.getDetails().getDisconnectCause().toString());
        }
    }
}
