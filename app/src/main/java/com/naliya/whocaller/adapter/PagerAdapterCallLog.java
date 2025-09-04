/*
 * Company : AndroPlaza
 * Detailed : Software Development Company in Sri Lanka
 * Developer : Buddhika
 * Contact : mallikadias16@gmail.com
 * Whatsapp : +94764269207
 */

package com.naliya.whocaller.adapter;


import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.naliya.whocaller.tabsFragments.FavouritesTabFragment;
import com.naliya.whocaller.tabsFragments.RecentsTabFragment;

public class PagerAdapterCallLog extends FragmentStateAdapter {
    public PagerAdapterCallLog(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new RecentsTabFragment();
            case 1:
                return new FavouritesTabFragment();
            default:
                return new RecentsTabFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}

