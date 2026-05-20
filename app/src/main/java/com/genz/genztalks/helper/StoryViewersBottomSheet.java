package com.genz.genztalks.helper;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.genz.genztalks.R;
import com.genz.genztalks.adapter.ViewersAdapter;
import com.genz.genztalks.model.data.viewersData;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;
import java.util.List;


public class StoryViewersBottomSheet extends BottomSheetDialogFragment {

    RecyclerView rvViewers;
    ViewersAdapter adapter;

    public static StoryViewersBottomSheet newInstance(ArrayList<viewersData> viewersList) {

        StoryViewersBottomSheet fragment = new StoryViewersBottomSheet();

        Bundle bundle = new Bundle();
        bundle.putSerializable("VIEWERS_LIST", viewersList);
        fragment.setArguments(bundle);

        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.bottom_viewers, container, false);

        rvViewers = view.findViewById(R.id.rvViewers);

        ArrayList<viewersData> viewersList = new ArrayList<>();

        if (getArguments() != null) {
            viewersList = (ArrayList<viewersData>) getArguments().getSerializable("VIEWERS_LIST");
        }

        adapter = new ViewersAdapter(requireContext(), viewersList);

        rvViewers.setLayoutManager(new LinearLayoutManager(getContext()));
        rvViewers.setAdapter(adapter);

        return view;
    }
}
