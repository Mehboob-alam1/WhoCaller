/*
 * Company : AndroPlaza
 * Detailed : Software Development Company in Sri Lanka
 * Developer : Buddhika
 * Contact : mallikadias16@gmail.com
 * Whatsapp : +94764269207
 */

package com.naliya.whocaller.tabsFragments;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.naliya.whocaller.adapter.OnlineContactAdapter;
import com.naliya.whocaller.database.sqlite.BlockCallerDbHelper;
import com.naliya.whocaller.databinding.FragmentBlockTabBinding;
import com.naliya.whocaller.modal.Contact;

import java.util.List;

public class BlockTabFragment extends Fragment {

    FragmentBlockTabBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBlockTabBinding.inflate(inflater, container, false);

        binding.recyclerview.setLayoutManager(new LinearLayoutManager(requireContext()));
        loadContacts();

        return binding.getRoot();
    }

    @SuppressLint("NotifyDataSetChanged")
    private void loadContacts() {
        BlockCallerDbHelper blockCallerDbHelper = new BlockCallerDbHelper(requireContext());
        List<Contact> contactList = blockCallerDbHelper.getAllBlockCallers();

        OnlineContactAdapter contactAdapter = new OnlineContactAdapter(contactList, requireContext());
        binding.recyclerview.setAdapter(contactAdapter);
        contactAdapter.notifyDataSetChanged();

        if (contactList.isEmpty()) {
            binding.demoItem.setVisibility(View.VISIBLE);
            binding.recyclerview.setVisibility(View.GONE);
        } else {
            binding.demoItem.setVisibility(View.GONE);
            binding.recyclerview.setVisibility(View.VISIBLE);
        }
    }
}
