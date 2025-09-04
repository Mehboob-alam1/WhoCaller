/*
 * Company : AndroPlaza
 * Detailed : Software Development Company in Sri Lanka
 * Developer : Buddhika
 * Contact : mallikadias16@gmail.com
 * Whatsapp : +94764269207
 */

package com.naliya.whocaller.database.prefs;

import android.content.Context;
import android.content.SharedPreferences;

public class ProfilePrefHelper {
    private static final String PREF_NAME = "UserProfile";
    private static final String KEY_FIRST_NAME = "FirstName";
    private static final String KEY_LAST_NAME = "LastName";
    private static final String KEY_PHONE = "Phone";
    private static final String KEY_EMAIL = "Email";

    private static final String KEY_IMAGE = "imgUrl";

    private static final String KEY_STATUS = "status";
    private static final String KEY_INCOMING = "incomingCallsCount";
    private static final String KEY_OUTGOING = "outgoingCallsCount";

    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;


    public static int getProfileScore(Context context) {
        ProfilePrefHelper profilePrefHelper = new ProfilePrefHelper(context);
        int profileComplete = 0;

        if (profilePrefHelper.getFirstName() != null && !profilePrefHelper.getFirstName().equals("whocaller")) {
            profileComplete += 20;
        }
        if (profilePrefHelper.getLastName() != null && !profilePrefHelper.getLastName().isEmpty()) {
            profileComplete += 20;
        }
        if (profilePrefHelper.getPhone() != null && !profilePrefHelper.getPhone().isEmpty()) {
            profileComplete += 20;
        }
        if (profilePrefHelper.getEmail() != null && !profilePrefHelper.getEmail().isEmpty()) {
            profileComplete += 20;
        }
        if (profilePrefHelper.getImage() != null && !profilePrefHelper.getImage().isEmpty()) {
            profileComplete += 20;
        }
        return profileComplete;
    }

    public static String nextProfileStatus(Context context) {
        ProfilePrefHelper profilePrefHelper = new ProfilePrefHelper(context);
        String profileComplete = "";

        if (profilePrefHelper.getFirstName() == null || profilePrefHelper.getFirstName().equals("whocaller")) {
            profileComplete = "Add Your name to get";
        } else if (profilePrefHelper.getLastName() == null || profilePrefHelper.getLastName().isEmpty()) {
            profileComplete = "Add Your name to get";
        } else if (profilePrefHelper.getPhone() == null || profilePrefHelper.getPhone().isEmpty()) {
            profileComplete = "Add Your phone number to get";
        } else if (profilePrefHelper.getEmail() == null || profilePrefHelper.getEmail().isEmpty()) {
            profileComplete = "Add Your email to get";
        } else if (profilePrefHelper.getImage() == null || profilePrefHelper.getImage().isEmpty()) {
            profileComplete = "Add Your image to get";
        }
        return profileComplete;
    }

    public ProfilePrefHelper(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    public void saveUserProfile(String firstName, String lastName, String phone, String email, String imgUrl) {
        editor.putString(KEY_FIRST_NAME, firstName);
        editor.putString(KEY_LAST_NAME, lastName);
        editor.putString(KEY_PHONE, phone);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_IMAGE, imgUrl);
        editor.apply();
    }

    public void setPhone(String phone) {
        editor.putString(KEY_PHONE, phone);
        editor.apply();
    }

    public void saveCallsCount(int incomingCallsCount, int outgoingCallsCount) {
        editor.putInt(KEY_INCOMING, incomingCallsCount);
        editor.putInt(KEY_OUTGOING, outgoingCallsCount);
        editor.apply();
    }

    public int getIncomingCallsCount() {
        return sharedPreferences.getInt(KEY_INCOMING, 0);
    }

    public int getOutgoingCallsCount() {
        return sharedPreferences.getInt(KEY_OUTGOING, 0);
    }

    public Boolean getStatus() {
        return sharedPreferences.getBoolean(KEY_STATUS, false);
    }

    public void setStatus(boolean status) {
        editor.putBoolean(KEY_STATUS, status);
        editor.apply();
    }

    public String getFirstName() {
        return sharedPreferences.getString(KEY_FIRST_NAME, "whocaller");
    }

    public String getLastName() {
        return sharedPreferences.getString(KEY_LAST_NAME, "");
    }

    public String getPhone() {
        return sharedPreferences.getString(KEY_PHONE, "");
    }

    public String getEmail() {
        return sharedPreferences.getString(KEY_EMAIL, "");
    }

    public String getImage() {
        return sharedPreferences.getString(KEY_IMAGE, "");
    }

    public void clear() {
        editor.clear().apply();
    }
}
