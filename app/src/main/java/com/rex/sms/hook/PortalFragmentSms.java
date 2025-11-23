package com.rex.sms.hook;

import android.Manifest;
import android.content.Context;
import android.os.Bundle;
import android.os.PowerManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.rex.sms.hook.databinding.FragmentPortalSmsBinding;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//import dagger.hilt.android.AndroidEntryPoint;

//@AndroidEntryPoint
public class PortalFragmentSms extends Fragment {

    private static final Logger logger = LoggerFactory.getLogger(PortalFragmentSms.class);

    private FragmentPortalSmsBinding binding;
    private PortalViewModel model;
    private ActivityResultLauncher<String> permissionLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        logger.trace("");

        permissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), result -> {
            logger.trace("result={}", result);
            if (result) {
                logger.trace("Redirect next");
                NavHostFragment.findNavController(PortalFragmentSms.this)
                        .navigate(R.id.action_FragSms_toNext);
            }
        });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        logger.trace("");
        binding = FragmentPortalSmsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        logger.trace("");
        model = new ViewModelProvider(requireActivity()).get(PortalViewModel.class);
        binding.portalSmsButtonConfigure.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logger.trace("onConfigure");
                permissionLauncher.launch(Manifest.permission.RECEIVE_SMS);
            }
        });
        binding.portalSmsButtonNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logger.trace("onNext");
                NavHostFragment.findNavController(PortalFragmentSms.this)
                        .navigate(R.id.action_FragSms_toNext);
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
        if (canRequestSms(requireContext())) {
            permissionLauncher.launch(Manifest.permission.RECEIVE_SMS);
        } else {
            logger.trace("Redirect next");
            NavHostFragment.findNavController(PortalFragmentSms.this)
                    .navigate(R.id.action_FragSms_toNext);
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        logger.trace("");
    }

    private static boolean canRequestSms(Context ctx) {
        PowerManager mgr = ctx.getSystemService(PowerManager.class);
        return !mgr.isIgnoringBatteryOptimizations(ctx.getPackageName());
    }
}
