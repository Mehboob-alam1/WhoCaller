/*
 * Company : AndroPlaza
 * Detailed : Software Development Company in Sri Lanka
 * Developer : Buddhika
 * Contact : mallikadias16@gmail.com
 * Whatsapp : +94764269207
 */

package com.naliya.whocaller.receivers;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.util.Log;

import com.naliya.whocaller.R;
import com.naliya.whocaller.activities.CallActivity;
import com.naliya.whocaller.activities.MainActivity;
import com.naliya.whocaller.databinding.ActivityCallBinding;
import com.naliya.whocaller.helpers.CallManager;
import com.naliya.whocaller.helpers.NotificationHelper;
import com.naliya.whocaller.utils.Utils;

public class ActionReceiver extends BroadcastReceiver {


    ActivityCallBinding binding;

    @SuppressLint({"UseCompatTextViewDrawableApis", "SetTextI18n"})
    @Override
    public void onReceive(Context context, Intent intent) {

        Log.d(MainActivity.TAG, "onReceive222: " + Utils.callList.size());

        Bundle intentExtras = intent.getExtras();

        assert intentExtras != null;
        for (String k : intentExtras.keySet()) {
            Log.d(MainActivity.TAG, "onReceive333 intent: " + k);
        }

        if (intentExtras.containsKey("pickUpCall")) {

            Log.d(MainActivity.TAG, "onReceive333: ");

            String action = intent.getStringExtra("pickUpCall");

            Log.d(MainActivity.TAG, "onReceive444: " + action);

            assert action != null;
            if (action.equalsIgnoreCase("YES")) {
                CallManager.answerCall(Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1));
            } else if (action.equalsIgnoreCase("NO")) {
                CallManager.hangUpCall(Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1));
            }
        }

        if (intentExtras.containsKey("cancelCall")) {

            String action = intent.getStringExtra("cancelCall");

            assert action != null;
            if (action.equalsIgnoreCase("YES"))
                CallManager.hangUpCall(Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1));
        }

        if (intentExtras.containsKey("endCall")) {

            String action = intent.getStringExtra("endCall");

            assert action != null;
            if (action.equalsIgnoreCase("YES"))
                CallManager.hangUpCall(Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1));
        }


        if (intentExtras.containsKey("speakerCall")) {

            String action = intent.getStringExtra("speakerCall");

            String muteBtnName;

            if (CallActivity.isMuted) {
                muteBtnName = "Unmute";
            } else {
                muteBtnName = "Mute";
            }

            assert action != null;
            if (action.equalsIgnoreCase("YES")) {

                if (CallActivity.isSpeakerOn) {
                    CallManager.speakerCall(false);
                    binding.speakerBtn.setBackgroundResource(R.drawable.rounded_padding_btn);
                    binding.speakerBtn.setImageTintList(ColorStateList.valueOf(context.getColor(R.color.white)));
                    CallActivity.isSpeakerOn = false;

                    NotificationHelper.createIngoingCallNotification(context, Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1), "01:12:00", "Speaker On", muteBtnName);
                } else {
                    CallManager.speakerCall(true);
                    binding.speakerBtn.setBackgroundResource(R.drawable.rounded_fill_btn);
                    binding.speakerBtn.setImageTintList(ColorStateList.valueOf(context.getColor(R.color.black)));
                    CallActivity.isSpeakerOn = true;

                    NotificationHelper.createIngoingCallNotification(context, Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1), "01:12:00", "Speaker Off", muteBtnName);
                }
            }
        }


        if (intentExtras.containsKey("muteCall")) {

            String action = intent.getStringExtra("muteCall");

            String speakerBtnName;

            if (CallActivity.isSpeakerOn) {
                speakerBtnName = "Speaker Off";
            } else {
                speakerBtnName = "Speaker On";
            }

            assert action != null;
            if (action.equalsIgnoreCase("YES")) {
                if (CallActivity.isMuted) {
                    CallManager.muteCall(false);

                    binding.muteBtnTxt.setText("Mute");
                    binding.muteBtn.setImageTintList(ColorStateList.valueOf(context.getColor(R.color.white)));
                    binding.muteBtn.setBackgroundResource(R.drawable.rounded_padding_btn);
                    CallActivity.isMuted = false;

                    NotificationHelper.createIngoingCallNotification(context, Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1), "01:12:00", speakerBtnName, "Mute");
                } else {
                    CallManager.muteCall(true);
                    binding.muteBtnTxt.setText("Unmute");
                    binding.muteBtn.setImageTintList(ColorStateList.valueOf(context.getColor(R.color.black)));
                    binding.muteBtn.setBackgroundResource(R.drawable.rounded_fill_btn);
                    CallActivity.isMuted = true;

                    NotificationHelper.createIngoingCallNotification(context, Utils.callList.get(CallManager.NUMBER_OF_CALLS - 1), "01:12:00", speakerBtnName, "Unmute");
                }
            }
        }
    }
}
