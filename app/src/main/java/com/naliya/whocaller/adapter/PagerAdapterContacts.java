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

import com.naliya.whocaller.tabsFragments.IdentifiedTabFragment;
import com.naliya.whocaller.tabsFragments.SavedTabFragment;

public class PagerAdapterContacts extends FragmentStateAdapter {
    public PagerAdapterContacts(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new SavedTabFragment();
            case 1:
                return new IdentifiedTabFragment();
            default:
                return new SavedTabFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}

