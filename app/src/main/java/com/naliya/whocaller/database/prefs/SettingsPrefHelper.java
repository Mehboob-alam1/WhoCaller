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

public class SettingsPrefHelper {

    Context context;
    private final SharedPreferences sharedPreferences;
    private final SharedPreferences.Editor editor;

    public SettingsPrefHelper(Context context) {
        this.context = context;
        sharedPreferences = context.getSharedPreferences("blog_setting", Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    public void saveSettings(String app_new_version, String app_redirect_url, String app_update_desc, String app_description, String app_email,
                             String app_author, String app_contact, String app_website, String app_developed_by,
                             boolean app_update_status, boolean isMaintenance, boolean app_status,
                             String privacyPolicy, String moreAppsUrl) {

        editor.putBoolean("app_status", app_status);
        editor.putString("privacy_policy", privacyPolicy);
        editor.putString("more_apps_url", moreAppsUrl);
        editor.putString("app_redirect_url", app_redirect_url);
        editor.putString("app_update_desc", app_update_desc);
        editor.putString("app_description", app_description);
        editor.putString("app_email", app_email);
        editor.putString("app_author", app_author);
        editor.putString("app_contact", app_contact);
        editor.putString("app_website", app_website);
        editor.putString("app_developed_by", app_developed_by);
        editor.putString("app_new_version", app_new_version);
        editor.putBoolean("app_update_status", app_update_status);
        editor.putBoolean("isMaintenance", isMaintenance);
        editor.apply();
    }


    public String getAppRedirectUrl() {
        return sharedPreferences.getString("app_redirect_url", "");
    }

    public String getAppUpdateDesc() {
        return sharedPreferences.getString("app_update_desc", "");
    }

    public String getAppWebSite() {
        return sharedPreferences.getString("app_website", "");
    }

    public String getAppEmail() {
        return sharedPreferences.getString("app_email", "");
    }

    public String getAppContact() {
        return sharedPreferences.getString("app_contact", "");
    }

    public String getAppDevelopedBy() {
        return sharedPreferences.getString("app_developed_by", "");
    }


    public boolean getAppUpdateStatus() {
        return sharedPreferences.getBoolean("app_update_status", true);
    }

    public boolean getMaintenance() {
        return sharedPreferences.getBoolean("isMaintenance", false);
    }

    public boolean getApp_status() {
        return sharedPreferences.getBoolean("app_status", false);
    }

    public boolean getApp_permission() {
        return sharedPreferences.getBoolean("app_permission", false);
    }

    public void setApp_permission(boolean app_permission) {
        editor.putBoolean("app_permission", app_permission);
        editor.apply();
    }

    public void setCallerIdPosition(String position) {
        editor.putString("id_position", position);
        editor.apply();
    }

    public String getCallerIdPosition() {
        return sharedPreferences.getString("id_position", "Center");
    }

    public void setShowCallerId(boolean show) {
        editor.putBoolean("show_id", show);
        editor.apply();
    }

    public Boolean getShowCallerId() {
        return sharedPreferences.getBoolean("show_id", true);
    }

    public void setCallerIdOnlyContacts(boolean show) {
        editor.putBoolean("id_type", show);
        editor.apply();
    }

    public Boolean getCallerIdOnlyContacts() {
        return sharedPreferences.getBoolean("id_type", false);
    }

    public void setShowCallerIdAfterCall(boolean show) {
        editor.putBoolean("after_call", show);
        editor.apply();
    }

    public Boolean getShowCallerIdAfterCall() {
        return sharedPreferences.getBoolean("after_call", true);
    }

    public String getPrivacyPolicy() {
        return sharedPreferences.getString("privacy_policy", "");
    }

    public String getMoreAppsUrl() {
        return sharedPreferences.getString("more_apps_url", "");
    }


}
