package com.rex.sms.hook;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;

import com.rex.sms.hook.databinding.FragmentMainBinding;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//import dagger.hilt.android.AndroidEntryPoint;

//@AndroidEntryPoint
public class MainFragment extends Fragment {

    private static final Logger logger = LoggerFactory.getLogger(MainFragment.class);

    private MainViewModel model;
    private FragmentMainBinding binding;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        logger.trace("");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        logger.trace("");
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        logger.trace("");
        binding = FragmentMainBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        logger.trace("");
        if (model == null) {
            model = new ViewModelProvider(this).get(MainViewModel.class);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        logger.trace("");
        binding = null;
    }

    @Override
    public void onStart() {
        super.onStart();
        logger.trace("");

        String uri =  PreferenceManager.getDefaultSharedPreferences(requireContext()).getString("PREFS_WEBHOOK_URL", BuildConfig.WEBHOOK_URL);
        binding.mainUri.setText(!TextUtils.isEmpty(uri) ? uri : getString(R.string.main_webhook_empty));
    }

    @Override
    public void onStop() {
        super.onStop();
        logger.trace("");
    }

    @VisibleForTesting
    public void setDeployViewModel(MainViewModel viewModel) {
        model = viewModel;
    }
}