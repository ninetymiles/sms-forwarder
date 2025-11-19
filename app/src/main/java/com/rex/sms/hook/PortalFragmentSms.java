package com.rex.sms.hook;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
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
    private ActivityResultLauncher<Intent> permissionLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        logger.trace("");

        permissionLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            logger.trace("result={}", result);
            if (!canRequestIgnoreBatteryOptimizations(requireContext())) {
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
        binding.portalPowerManagerButtonConfigure.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logger.trace("onConfigure");
                try {
                    Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                    intent.setData(Uri.parse("package:" + requireContext().getPackageName()));
                    permissionLauncher.launch(intent);
                } catch (Exception ex) {
                    logger.warn("Failed to request ignore battery optimizations - {}", ex.getMessage());
                }
            }
        });
        binding.portalPowerManagerButtonNext.setOnClickListener(new View.OnClickListener() {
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
        if (!canRequestIgnoreBatteryOptimizations(requireContext())) {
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

    private static boolean canRequestIgnoreBatteryOptimizations(Context ctx) {
        PowerManager mgr = ctx.getSystemService(PowerManager.class);
        return !mgr.isIgnoringBatteryOptimizations(ctx.getPackageName());
    }
}
