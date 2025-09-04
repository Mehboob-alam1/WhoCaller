/*
 * Company : AndroPlaza
 * Detailed : Software Development Company in Sri Lanka
 * Developer : Buddhika
 * Contact : mallikadias16@gmail.com
 * Whatsapp : +94764269207
 */

package com.naliya.whocaller.api;


import com.google.gson.annotations.SerializedName;
import com.naliya.whocaller.modal.Ads;
import com.naliya.whocaller.modal.Settings;

import java.util.List;

public class ApiResponse {
    @SerializedName("settings")
    private List<Settings> settings;

    @SerializedName("ads")
    private List<Ads> ads;

    public List<Settings> getSettings() {
        return settings;
    }

    public List<Ads> getAds() {
        return ads;
    }
}
