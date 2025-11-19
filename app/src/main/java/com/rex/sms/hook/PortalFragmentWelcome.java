package com.rex.sms.hook;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.rex.sms.hook.databinding.FragmentPortalWelcomeBinding;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//import dagger.hilt.android.AndroidEntryPoint;

//@AndroidEntryPoint
public class PortalFragmentWelcome extends Fragment {

    private static final Logger logger = LoggerFactory.getLogger(PortalFragmentWelcome.class);

    private FragmentPortalWelcomeBinding binding;
    private PortalViewModel model;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        logger.trace("");
        navRoute();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPortalWelcomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        logger.trace("");
        model = new ViewModelProvider(requireActivity()).get(PortalViewModel.class);
        binding.portalWelcomeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logger.trace("onConfirm");
                //navRoute();
                NavHostFragment.findNavController(PortalFragmentWelcome.this)
                        .navigate(R.id.action_FragWelcome_toNext);
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        logger.trace("");
    }

    @Override
    public void onStart() {
        super.onStart();
        logger.trace("");
    }

    @Override
    public void onStop() {
        super.onStop();
        logger.trace("");
    }

    private void navRoute() {
        //logger.trace("");
        //SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(requireContext());
    }
}
