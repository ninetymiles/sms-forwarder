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
import androidx.preference.PreferenceManager;

import com.github.tony19.logback.android.BuildConfig;
import com.rex.sms.hook.databinding.FragmentPortalSuccessBinding;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//import dagger.hilt.android.AndroidEntryPoint;

//@AndroidEntryPoint
public class PortalFragmentSuccess extends Fragment {

    private static final Logger logger = LoggerFactory.getLogger(PortalFragmentSuccess.class);

    private FragmentPortalSuccessBinding binding;
    private PortalViewModel model;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        logger.trace("");
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        logger.trace("");
        binding = FragmentPortalSuccessBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        logger.trace("");
        model = new ViewModelProvider(requireActivity()).get(PortalViewModel.class);
        binding.portalSuccessButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logger.trace("onConfirm");
                PreferenceManager.getDefaultSharedPreferences(requireContext())
                        .edit()
                        .putBoolean("PREFS_PORTAL_FINISH", true)
                        .putLong("PREFS_EULA_ACCEPT", System.currentTimeMillis())
                        .putString("PREFS_EULA_VERSION", BuildConfig.VERSION_NAME) // TODO: Use real EULA version
                        .apply();
                NavHostFragment.findNavController(PortalFragmentSuccess.this)
                        .navigate(R.id.action_to_Main);
                try {
                    requireActivity().finish();
                } catch (IllegalStateException ex) {
                    logger.warn("Failed to finish portal - {}", ex.getMessage());
                }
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
}
