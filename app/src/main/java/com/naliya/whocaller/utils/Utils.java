/*
 * Company : AndroPlaza
 * Detailed : Software Development Company in Sri Lanka
 * Developer : Buddhika
 * Contact : mallikadias16@gmail.com
 * Whatsapp : +94764269207
 */

package com.naliya.whocaller.utils;


import static com.naliya.whocaller.tabsFragments.SavedTabFragment.phonenumber;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.AssetManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.TrafficStats;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.CallLog;
import android.provider.ContactsContract;
import android.telecom.TelecomManager;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.webkit.WebView;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.ads.AdSize;
import com.google.gson.Gson;
import com.naliya.whocaller.BuildConfig;
import com.naliya.whocaller.R;
import com.naliya.whocaller.activities.MainActivity;
import com.naliya.whocaller.activities.RedirectActivity;
import com.naliya.whocaller.api.ApiClient;
import com.naliya.whocaller.api.ApiResponse;
import com.naliya.whocaller.database.prefs.AdsPrefHelper;
import com.naliya.whocaller.database.prefs.ProfilePrefHelper;
import com.naliya.whocaller.database.prefs.SettingsPrefHelper;
import com.naliya.whocaller.modal.Ads;
import com.naliya.whocaller.modal.Contact;
import com.naliya.whocaller.modal.ResponseWrapper;
import com.naliya.whocaller.modal.Settings;
import com.naliya.whocaller.modal.UserProfile;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.MalformedURLException;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class Utils {
    public static String TAG = "Utils";
    public static final String BASE_URL = "https://apps.shodns.in/who";
    private static final int REQUEST_CALL_PERMISSION = 1;


    public static AdSize getAdSize(Activity activity) {
        Display display = activity.getWindowManager().getDefaultDisplay();
        DisplayMetrics outMetrics = new DisplayMetrics();
        display.getMetrics(outMetrics);
        float widthPixels = outMetrics.widthPixels;
        float density = outMetrics.density;
        int adWidth = (int) (widthPixels / density);
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, adWidth);
    }


    public static void shareApp(Activity activity, String title) {
        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, title + "\n\n" + "https://play.google.com/store/apps/details?id=" + BuildConfig.APPLICATION_ID);
        sendIntent.setType("text/plain");
        activity.startActivity(sendIntent);
    }


    public static void rateApp(Activity activity) {
        activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + BuildConfig.APPLICATION_ID)));
    }

    public static void saveSettings(SettingsPrefHelper sharedPref, Settings settings) {
        sharedPref.saveSettings(
                settings.app_new_version,
                settings.app_redirect_url,
                settings.app_update_desc,
                settings.app_description,
                settings.app_email,
                settings.app_author,
                settings.app_contact,
                settings.app_website,
                settings.app_developed_by,
                settings.app_update_status == 1,
                settings.isMaintenance == 1,
                settings.app_status == 1,
                settings.privacy_policy,
                settings.more_apps_url


        );
    }

    public static void saveAds(AdsPrefHelper adsPref, Ads ads) {
        adsPref.saveAds(
                ads.ad_status == 1,
                ads.main_ads,
                ads.backup_ads,
                ads.admob_publisher_id,
                ads.admob_banner_unit_id,
                ads.admob_interstitial_unit_id,
                ads.admob_native_unit_id,
                ads.unity_game_id,
                ads.unity_banner_placement_id,
                ads.unity_interstitial_placement_id
        );
    }

    public static List<android.telecom.Call> callList = new ArrayList<>();

    public static void getSettingsData(Context context) {
        SettingsPrefHelper sharedPref = new SettingsPrefHelper(context);
        ProfilePrefHelper profilePrefHelper = new ProfilePrefHelper(context);
        new Handler().postDelayed(() -> {
            TrafficStats.setThreadStatsTag(10000);
            ApiClient.ApiService apiService = ApiClient.getClient().create(ApiClient.ApiService.class);
            Call<ApiResponse> call = apiService.getApiData();

            call.enqueue(new Callback<>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        ApiResponse apiResponse = response.body();
                        List<Settings> settings = apiResponse.getSettings();
                        List<Ads> ads = apiResponse.getAds();

                        AdsPrefHelper adsPref = new AdsPrefHelper(context);


                        if (!ads.isEmpty()) {
                            Ads ads1 = ads.get(0);
                            Utils.saveAds(adsPref, ads1);
                        }

                        if (!settings.isEmpty()) {
                            Settings settings1 = settings.get(0);
                            Utils.saveSettings(sharedPref, settings1);
                        }

                        if (sharedPref.getApp_status()) {
                            profilePrefHelper.setStatus(true);
                        }

                    } else {
                        Log.e("API Error", "Response unsuccessful or empty body");
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    Log.e("API Error", t.getMessage(), t);
                }
            });
        }, 100);
    }


    public static void openContactEditPage(Context context, String lookupKey) {
        if (lookupKey != null && !lookupKey.isEmpty()) {
            Uri lookupUri = Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_LOOKUP_URI, lookupKey);
            Uri contactUri = ContactsContract.Contacts.lookupContact(context.getContentResolver(), lookupUri);

            if (contactUri != null) {
                Log.d("ContactEdit", "Contact URI: " + contactUri);
                Intent editIntent = new Intent(Intent.ACTION_EDIT);
                editIntent.setData(contactUri);
                editIntent.putExtra("finishActivityOnSaveCompleted", true);

                if (editIntent.resolveActivity(context.getPackageManager()) != null) {
                    context.startActivity(editIntent);
                    Log.d("ContactEdit", "Starting contact edit activity.");
                } else {
                    Log.e("ContactEdit", "No activity found to handle edit contact intent.");
                }
            } else {
                Toast.makeText(context, "Contact not found", Toast.LENGTH_SHORT).show();
                Log.e("ContactEdit", "Contact not found.");
            }
        } else {
            Toast.makeText(context, "cant edit at that time", Toast.LENGTH_SHORT).show();
            Log.e("ContactEdit", "Invalid lookup key.");
        }
    }

    public static void openContactCreatePage(Context context, String phoneNumber, String name) {
        Intent intent = new Intent(Intent.ACTION_INSERT);
        intent.setType(ContactsContract.Contacts.CONTENT_TYPE);
        intent.putExtra(ContactsContract.Intents.Insert.PHONE, phoneNumber);
        intent.putExtra(ContactsContract.Intents.Insert.NAME, name);

        if (intent.resolveActivity(context.getPackageManager()) != null) {
            context.startActivity(intent);
        } else {
            Toast.makeText(context, "No app found to create contact", Toast.LENGTH_SHORT).show();
        }
    }

    public static void getContactDataDetails(String phone, ContactDataCallback callback) {
        ApiClient.ApiService apiService = ApiClient.getClient().create(ApiClient.ApiService.class);

        Call<ResponseWrapper<Object>> call = apiService.getContactData(phone);
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ResponseWrapper<Object>> call, @NonNull Response<ResponseWrapper<Object>> response) {
                if (response.isSuccessful()) {
                    ResponseWrapper<Object> responseWrapper = response.body();
                    if (responseWrapper != null) {
                        String type = responseWrapper.getType();
                        if ("profile".equals(type)) {
                            UserProfile profile = new Gson().fromJson(new Gson().toJson(responseWrapper.getModel()), UserProfile.class);
                            callback.onSuccess(profile);
                        } else if ("contacts".equals(type)) {
                            Contact contact = new Gson().fromJson(new Gson().toJson(responseWrapper.getModel()), Contact.class);
                            callback.onSuccess(contact);
                        } else {
                            callback.onError("Unknown type: " + type);
                        }
                    } else {
                        callback.onError("No data found");
                    }
                } else {
                    callback.onError("Response code: " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseWrapper<Object>> call, @NonNull Throwable t) {
                callback.onError("Failure: " + t.getMessage());
            }
        });
    }

    public interface ContactDataCallback {
        void onSuccess(Object data);

        void onError(String errorMessage);
    }

    public static void getSearchContactDataDetails(int id, String type, SearchContactDataCallback callback) {
        ApiClient.ApiService apiService = ApiClient.getClient().create(ApiClient.ApiService.class);

        Call<ResponseWrapper<Object>> call = apiService.getSearchContactData(id, type);
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ResponseWrapper<Object>> call, @NonNull Response<ResponseWrapper<Object>> response) {
                if (response.isSuccessful()) {
                    ResponseWrapper<Object> responseWrapper = response.body();

                    if (responseWrapper != null) {
                        if ("UserProfile".equals(responseWrapper.getType())) {
                            UserProfile profile = new Gson().fromJson(new Gson().toJson(responseWrapper.getModel()), UserProfile.class);
                            callback.onSuccess(profile);
                        } else if ("Contact".equals(responseWrapper.getType())) {
                            Contact contact = new Gson().fromJson(new Gson().toJson(responseWrapper.getModel()), Contact.class);
                            callback.onSuccess(contact);
                        } else {
                            callback.onError("Unknown type: " + responseWrapper.getType());
                        }
                    } else {
                        callback.onError("No data found");
                    }
                } else {
                    callback.onError("Response code: " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseWrapper<Object>> call, @NonNull Throwable t) {
                callback.onError("Failure: " + t.getMessage());
            }
        });
    }

    public interface SearchContactDataCallback {
        void onSuccess(Object data);

        void onError(String errorMessage);
    }


    public static boolean isValidURL(String urlString) {
        try {
            new URL(urlString);
            return true;
        } catch (MalformedURLException e) {
            return false;
        }
    }

    public static void shareContact(Context context, String name, String number) {
        String contactInfo = "Name: " + name + "\nNumber: " + number;
        Intent shareIntent = new Intent();
        shareIntent.setAction(Intent.ACTION_SEND);
        shareIntent.putExtra(Intent.EXTRA_TEXT, contactInfo);
        shareIntent.setType("text/plain");
        context.startActivity(Intent.createChooser(shareIntent, "Share contact via"));
    }

    public static void copyToClipboard(Context context, String text, String label) {
        ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText(label, text);
        clipboard.setPrimaryClip(clip);
    }

    public static void showToast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    public static String toTextCase(String input) {
        StringBuilder titleCase = new StringBuilder();
        boolean nextTitleCase = true;

        for (char c : input.toCharArray()) {
            if (Character.isSpaceChar(c)) {
                nextTitleCase = true;
            } else if (nextTitleCase) {
                c = Character.toTitleCase(c);
                nextTitleCase = false;
            }
            titleCase.append(c);
        }

        return titleCase.toString();
    }

    public static void reDirectMainActivity(Context context) {
        SettingsPrefHelper sharedPref = new SettingsPrefHelper(context);
        if (sharedPref.getApp_status() && !sharedPref.getMaintenance() && !sharedPref.getAppUpdateStatus()) {
            context.startActivity(new Intent(context, MainActivity.class));
        } else if (sharedPref.getMaintenance()) {
            Intent intent = new Intent(context, RedirectActivity.class);
            intent.putExtra("isUpdate", false);
            context.startActivity(intent);
        } else if (!sharedPref.getMaintenance() && sharedPref.getAppUpdateStatus()) {
            Intent intent = new Intent(context, RedirectActivity.class);
            intent.putExtra("isUpdate", true);
            context.startActivity(intent);
        }

    }


    public static void getProfileData(Context context, UserProfile userProfile) {
        ApiClient.ApiService apiService = ApiClient.getClient().create(ApiClient.ApiService.class);
        Call<UserProfile.UserProfileResponse> call = apiService.getProfileDetails(userProfile);
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<UserProfile.UserProfileResponse> call, @NonNull Response<UserProfile.UserProfileResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    UserProfile.UserProfileResponse userProfileResponse = response.body();
                    if ("success".equals(userProfileResponse.getStatus())) {
                        UserProfile user = userProfileResponse.getData();
                        setUserdata(context, user);

                    } else {
                        setUserdata(context, userProfile);
                        Log.e("setProfileData", "Error: " + userProfileResponse.getMessage());
                    }
                } else {
                    setUserdata(context, userProfile);
                    Log.e("setProfileData", "Response unsuccessful or empty");
                }
            }

            @Override
            public void onFailure(@NonNull Call<UserProfile.UserProfileResponse> call, @NonNull Throwable t) {
                setUserdata(context, userProfile);
                Log.e("setProfileData", "Request failed", t);
            }
        });

    }

    public static void setUserdata(Context context, UserProfile user) {
        ProfilePrefHelper profilePrefHelper = new ProfilePrefHelper(context);

        String FirstName = (user.getFirstName());
        String LastName = (user.getLastName());
        String Phone = (user.getPhone());
        String Email = (user.getEmail());
        String ImageUrl = "";

        if(user.getImgUrl() != null){
            if (user.getImgUrl().contains("public/")) {
                ImageUrl = user.getImgUrl().replace("public/", "");
            } else {
                ImageUrl = (user.getImgUrl());
            }
        }
        
        profilePrefHelper.saveUserProfile(FirstName, LastName, Phone, Email, ImageUrl);
        Utils.reDirectMainActivity(context);
    }


    public static void postContacts(List<Contact> contactList, String phone_number) {
        phonenumber = phone_number;
        retrieveContactsFromBackend(new OnContactsRetrievedListener() {
            @Override
            public void onContactsRetrieved(List<Contact> backendContacts) {
                List<Contact> contactsToSave = filterContact(contactList, backendContacts);

                if (contactsToSave.isEmpty()) {
                    Log.d(TAG, "All contacts are already saved");
                    return;
                }


                ApiClient.ContactListRequest contactListRequest = new ApiClient.ContactListRequest(contactsToSave, phonenumber);


                ApiClient.ApiService apiService = ApiClient.getClient().create(ApiClient.ApiService.class);
                Call<Void> call = apiService.postContacts(contactListRequest);
                call.enqueue(new Callback<>() {
                    @Override
                    public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                        if (response.isSuccessful()) {
                            Log.d(TAG, "Contacts posted successfully");
                        } else {
                            Log.e(TAG, "Failed to post contact");
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                        Log.e(TAG, "Failed to post contact: " + t.getMessage());
                    }
                });
            }

            @Override
            public void onError(String errorMessage) {
                Log.e(TAG, "Failed to retrieve contacts from backend: " + errorMessage);
            }
        });
    }

    public static void postContact(List<Contact> contactList, String phone_number) {


        ApiClient.ContactListRequest contactListRequest = new ApiClient.ContactListRequest(contactList, phone_number);


        ApiClient.ApiService apiService = ApiClient.getClient().create(ApiClient.ApiService.class);
        Call<Void> call = apiService.postContact(contactListRequest);
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "Contacts posted successfully");
                } else {
                    Log.e(TAG, "Failed to post contact");
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                Log.e(TAG, "Failed to post contact: " + t.getMessage());
            }
        });
    }


    public static void retrieveContactsFromBackend(OnContactsRetrievedListener listener) {
        ApiClient.ApiService apiService = ApiClient.getClient().create(ApiClient.ApiService.class);
        Call<List<Contact>> call = apiService.getContacts(phonenumber);
        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<List<Contact>> call, @NonNull Response<List<Contact>> response) {
                if (response.isSuccessful()) {
                    List<Contact> backendContacts = response.body();
                    listener.onContactsRetrieved(backendContacts);
                } else {
                    listener.onError("Failed to retrieve contacts from backend: " + response.message());
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Contact>> call, @NonNull Throwable t) {
                listener.onError("Failed to retrieve contacts from backend: " + t.getMessage());
            }
        });
    }

    public interface OnContactsRetrievedListener {
        void onContactsRetrieved(List<Contact> backendContacts);

        void onError(String errorMessage);

    }

    private static List<Contact> filterContact(List<Contact> deviceContacts, List<Contact> backendContacts) {
        Set<String> deviceContactNumbers = new HashSet<>();
        for (Contact contact : deviceContacts) {
            deviceContactNumbers.add(contact.getPhoneNumber());
        }

        Set<String> backendContactNumbers = new HashSet<>();
        for (Contact contact : backendContacts) {
            backendContactNumbers.add(contact.getPhoneNumber());
        }


        List<Contact> filteredContacts = new ArrayList<>();
        for (Contact contact : deviceContacts) {
            if (!backendContactNumbers.contains(contact.getPhoneNumber())) {
                filteredContacts.add(contact);
            }
        }

        return filteredContacts;
    }


    public static boolean isContactStarred(String phoneNumber, Context context) {
        boolean isStarred = false;
        Cursor cursor = null;

        try {
            // Check if the READ_CONTACTS permission is granted
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }

            // Build the URI to query the contact by phone number
            Uri uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(phoneNumber));

            // Query the contact using the ContentResolver
            cursor = context.getContentResolver().query(
                    uri,
                    new String[]{ContactsContract.PhoneLookup.STARRED},
                    null,
                    null,
                    null
            );

            // If the cursor is not null and has at least one row, retrieve the STARRED column value
            if (cursor != null && cursor.moveToFirst()) {
                int starred = cursor.getInt(cursor.getColumnIndexOrThrow(ContactsContract.PhoneLookup.STARRED));
                isStarred = (starred == 1);
            }
        } catch (Exception e) {
            Log.e("ContactUtils", "Error checking if contact is starred", e);
        } finally {
            // Ensure the cursor is closed after use
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }

        return isStarred;
    }


    public static boolean isPhoneNumberSaved(String phoneNumber, Context context) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            return false;
        }

        boolean isSaved = false;
        ContentResolver contentResolver = context.getContentResolver();
        Uri uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI;

        String[] projection = new String[]{ContactsContract.CommonDataKinds.Phone._ID};
        String selection = ContactsContract.CommonDataKinds.Phone.NUMBER + " = ?";
        String[] selectionArgs = new String[]{phoneNumber};

        try (Cursor cursor = contentResolver.query(uri, projection, selection, selectionArgs, null)) {
            if (cursor != null && cursor.getCount() > 0) {
                isSaved = true;
            }
        } catch (Exception e) {
            Log.e("Contacts Check", "Error checking phone number", e);
        }

        return isSaved;
    }


    public static List<Contact> loadFavoriteContacts(Context context) {
        List<Contact> contacts = new ArrayList<>();
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            return contacts;
        }

        String selection = ContactsContract.Contacts.STARRED + "=?";
        String[] selectionArgs = new String[]{"1"};

        try (Cursor cursor = context.getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                new String[]{ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER},
                selection,
                selectionArgs,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC")) {

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    String name = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME));
                    String phone = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER));
                    contacts.add(new Contact(name, phone, false, false, null, null, null, null, "contacts"));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return contacts;
    }

    public static List<Contact> loadFavoriteContactsx(Context context) {
        List<Contact> contacts = new ArrayList<>();

        // Define the selection criteria
        String selection = ContactsContract.Contacts.STARRED + "=?";
        String[] selectionArgs = new String[]{"1"};

        // Query the contacts database with the selection criteria
        Cursor cursor = context.getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                null,
                selection,
                selectionArgs,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC");

        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                String name = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME));
                String phone = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER));
                contacts.add(new Contact(name, phone, false, false, null, null, null, null, "contacts"));

            }
            cursor.close();
        }

        return contacts;
    }

    public static class ContactLoaderTask {

        private Context context;
        private OnContactsLoadedListener listener;
        private RelativeLayout progressBar;

        public ContactLoaderTask(Context context, RelativeLayout progressBar, OnContactsLoadedListener listener) {
            this.context = context;
            this.listener = listener;
            this.progressBar = progressBar;
        }

        public void execute() {
            if (progressBar != null) {
                progressBar.setVisibility(View.VISIBLE);
            }

            ExecutorService executor = Executors.newSingleThreadExecutor();
            executor.execute(() -> {
                List<Contact> contacts = doInBackground();
                new Handler(Looper.getMainLooper()).post(() -> onPostExecute(contacts));
                executor.shutdown();
            });
        }

        private List<Contact> doInBackground() {
            List<Contact> contacts = new ArrayList<>();
            Cursor cursor = null;

            try {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
                    return contacts;
                }

                cursor = context.getContentResolver().query(
                        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                        null, null, null, null);

                if (cursor != null) {
                    while (cursor.moveToNext()) {
                        String name = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME));
                        String phone = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER));
                        contacts.add(new Contact(name, phone, false, false, null, null, null, null, "contacts"));
                    }
                }
            } catch (Exception e) {
                Log.e("ContactLoaderTask", "Error loading contacts", e);
            } finally {
                if (cursor != null && !cursor.isClosed()) {
                    cursor.close();
                }
            }

            return contacts;
        }

        private void onPostExecute(List<Contact> contacts) {
            if (progressBar != null) {
                progressBar.setVisibility(View.GONE);
            }

            if (listener != null) {
                listener.onContactsLoaded(contacts);
            }
        }

        public interface OnContactsLoadedListener {
            void onContactsLoaded(List<Contact> contacts);
        }
    }

    @SuppressLint("Range")
    public static String getLookupKeyFromPhoneNumber(String phoneNumber, Context context) {
        String lookupKey = null;
        Cursor cursor = null;

        try {
            Uri uri = ContactsContract.PhoneLookup.CONTENT_FILTER_URI.buildUpon()
                    .appendPath(Uri.encode(phoneNumber)).build();

            cursor = context.getContentResolver().query(
                    uri,
                    new String[]{ContactsContract.PhoneLookup.LOOKUP_KEY},
                    null,
                    null,
                    null);

            if (cursor != null && cursor.moveToFirst()) {
                lookupKey = cursor.getString(cursor.getColumnIndex(ContactsContract.PhoneLookup.LOOKUP_KEY));
            }
        } catch (Exception e) {
            Log.e("ContactUtils", "Error retrieving lookup key", e);
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }

        return lookupKey;
    }

    public static boolean isNetworkAvailable(Context context) {
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager != null) {
            Network network = connectivityManager.getActiveNetwork();
            if (network != null) {
                NetworkCapabilities networkCapabilities = connectivityManager.getNetworkCapabilities(network);
                return networkCapabilities != null &&
                        (networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                                networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR));
            }
        }
        return false;
    }

    @SuppressLint("MissingPermission")
    public static void makeCall(String inputNumber, Context context) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            Uri uri = Uri.fromParts("tel", inputNumber, null);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Use TelecomManager for Android 10 and above
                TelecomManager telecomManager = (TelecomManager) context.getSystemService(Context.TELECOM_SERVICE);
                Bundle extras = new Bundle();
                extras.putBoolean(TelecomManager.EXTRA_START_CALL_WITH_SPEAKERPHONE, false);

                if (telecomManager != null && telecomManager.getDefaultDialerPackage().equals(context.getPackageName())) {
                    telecomManager.placeCall(uri, extras);
                } else {
                    Uri phoneNumber = Uri.parse("tel:" + inputNumber);
                    Intent callIntent = new Intent(Intent.ACTION_CALL, phoneNumber);
                    callIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(callIntent);
                    Toast.makeText(context, "Please set this app as the default whocaller", Toast.LENGTH_SHORT).show();
                }
            } else {
                Intent callIntent = new Intent(Intent.ACTION_CALL, uri);
                callIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(callIntent);
            }
        } else {
            ActivityCompat.requestPermissions((Activity) context, new String[]{Manifest.permission.CALL_PHONE}, REQUEST_CALL_PERMISSION);
        }
    }

    public static int getCallTypeIconResId(int callType) {
        switch (callType) {
            case CallLog.Calls.INCOMING_TYPE:
                return R.drawable.ic_incoming_call;
            case CallLog.Calls.OUTGOING_TYPE:
                return R.drawable.ic_outgoing_call;
            case CallLog.Calls.MISSED_TYPE:
                return R.drawable.ic_missed_call;
            case CallLog.Calls.VOICEMAIL_TYPE:
                return R.drawable.ic_voicemail;
            case CallLog.Calls.REJECTED_TYPE:
                return R.drawable.ic_rejected_call;
            case CallLog.Calls.BLOCKED_TYPE:
                return R.drawable.ic_blocked_call;
            case CallLog.Calls.ANSWERED_EXTERNALLY_TYPE:
                return R.drawable.ic_answered_externally;
            default:
                return R.drawable.ic_unknown_call;
        }
    }

    public static String formatDate(String dateString) {
        long milliseconds = Long.parseLong(dateString);
        Calendar callDate = Calendar.getInstance();
        callDate.setTimeInMillis(milliseconds);

        Calendar now = Calendar.getInstance();

        if (now.get(Calendar.YEAR) == callDate.get(Calendar.YEAR)) {
            if (now.get(Calendar.DAY_OF_YEAR) == callDate.get(Calendar.DAY_OF_YEAR)) {
                // Today: Show time only with AM/PM
                SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
                return timeFormat.format(callDate.getTime());
            } else if (now.get(Calendar.DAY_OF_YEAR) - callDate.get(Calendar.DAY_OF_YEAR) == 1) {
                // Yesterday: Show "Yesterday" with month name and day number
                SimpleDateFormat monthDayFormat = new SimpleDateFormat("MMM dd", Locale.getDefault());
                return monthDayFormat.format(callDate.getTime());
            } else if (now.get(Calendar.DAY_OF_YEAR) - callDate.get(Calendar.DAY_OF_YEAR) < 7) {
                // This week: Show day name
                SimpleDateFormat monthDayFormat = new SimpleDateFormat("MMM dd", Locale.getDefault());
                return monthDayFormat.format(callDate.getTime());
            } else {
                // This year: Show month name and day number
                SimpleDateFormat monthDayFormat = new SimpleDateFormat("MMM dd", Locale.getDefault());
                return monthDayFormat.format(callDate.getTime());
            }
        } else {
            // Other years: Show month name, day number, and year
            SimpleDateFormat fullDateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            return fullDateFormat.format(callDate.getTime());
        }
    }


    public static Bitmap generateAvatar(String name) {
        int size = 100;
        int backgroundColor = getLightColor();

        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint();
        paint.setColor(backgroundColor);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(size / 2, size / 2, size / 2, paint);

        int darkenedColor = getDarkenedColor(backgroundColor);
        paint.setColor(darkenedColor);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(45);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText(String.valueOf(name.charAt(0)).toUpperCase(), size / 2, size / 2 + 15, paint);

        return bitmap;
    }

    public static int getDarkenedColor(int color) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[2] *= 0.6f;
        return Color.HSVToColor(hsv);
    }

    public static int getLightColor() {
        Random random = new Random();
        int red = (random.nextInt(156) + 100);
        int green = (random.nextInt(156) + 100);
        int blue = (random.nextInt(156) + 100);
        return Color.rgb(red, green, blue);
    }


    public static boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty() && name.matches(".*[a-zA-Z]+.*");
    }

    public static boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return false;
        }
        String regex = "^[+]?[0-9]{10,15}$";
        return phoneNumber.matches(regex);
    }

    public static String getCallTypeString(int callType) {
        switch (callType) {
            case CallLog.Calls.INCOMING_TYPE:
                return "Incoming";
            case CallLog.Calls.OUTGOING_TYPE:
                return "Outgoing";
            case CallLog.Calls.MISSED_TYPE:
                return "Missed";
            case CallLog.Calls.REJECTED_TYPE:
                return "Rejected";
            default:
                return "Rejected";
        }
    }


    public static Bitmap getContactImage(Context context, String phoneNumber) {
        Bitmap contactImage = null;
        Cursor cursor = null;

        try {
            Uri uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(phoneNumber));
            String[] projection = new String[]{ContactsContract.PhoneLookup.PHOTO_URI};

            cursor = context.getContentResolver().query(uri, projection, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                @SuppressLint("Range")
                String photoUri = cursor.getString(cursor.getColumnIndex(ContactsContract.PhoneLookup.PHOTO_URI));

                if (photoUri != null) {
                    try (InputStream inputStream = context.getContentResolver().openInputStream(Uri.parse(photoUri))) {
                        if (inputStream != null) {
                            contactImage = BitmapFactory.decodeStream(inputStream);
                        }
                    } catch (Exception e) {
                        Log.e("getContactImage", "Error decoding contact image", e);
                    }
                }
            }
        } catch (Exception e) {
            Log.e("getContactImage", "Error retrieving contact image", e);
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }

        return contactImage;
    }


    public static void startExternalApplication(Context context, String url) {
        try {
            String[] results = url.split("package=");
            String packageName = results[1];
            boolean isAppInstalled = appInstalledOrNot(context, packageName);
            if (isAppInstalled) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                intent.setPackage(packageName);
                intent.setData(Uri.parse(url));
                context.startActivity(intent);
                Log.i(TAG, "Application is already installed.");
            } else {
                context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + packageName)));
                Log.i(TAG, "Application is not currently installed.");
            }
        } catch (ActivityNotFoundException e) {
            e.printStackTrace();
            Log.i(TAG, "error : " + e.getMessage());
        }
    }

    private static boolean appInstalledOrNot(Context context, String uri) {
        PackageManager pm = context.getPackageManager();
        try {
            pm.getPackageInfo(uri, PackageManager.GET_ACTIVITIES);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            Log.d(TAG, "NameNotFoundException");
        }
        return false;
    }

    public static void loadHtml(Activity activity, WebView webView, String content, boolean injectAssets) {

        webView.setBackgroundColor(Color.TRANSPARENT);
        try {
            AssetManager assetManager = activity.getAssets();
            InputStream stream;
            stream = assetManager.open("html/light.html");


            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(stream));
            StringBuilder startBuilder = new StringBuilder();
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                startBuilder.append(line).append("\n");
            }
            String endBuilder = "</body></html>";
            if (injectAssets) {
                webView.loadDataWithBaseURL(null, startBuilder + content + endBuilder, "text/html", "UTF-8", null);
            } else {
                webView.loadDataWithBaseURL(null, content, "text/html", "UTF-8", null);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
