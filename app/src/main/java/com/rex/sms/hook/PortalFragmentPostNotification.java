package com.rex.sms.hook;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.rex.sms.hook.databinding.FragmentPortalPostNotificationBinding;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//import dagger.hilt.android.AndroidEntryPoint;

//@AndroidEntryPoint
public class PortalFragmentPostNotification extends Fragment {

    private static final Logger logger = LoggerFactory.getLogger(PortalFragmentPostNotification.class);

    private FragmentPortalPostNotificationBinding binding;
    private PortalViewModel model;
    private ActivityResultLauncher<String> permissionLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        logger.trace("");

        permissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), result -> {
            logger.debug("Receive permission result {} for POST_NOTIFICATION", result);
            if (result) {
                NavHostFragment.findNavController(PortalFragmentPostNotification.this)
                        .navigate(R.id.action_FragNotify_toNext);
            }
        });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        logger.trace("");
        binding = FragmentPortalPostNotificationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        logger.trace("");
        model = new ViewModelProvider(requireActivity()).get(PortalViewModel.class);
        binding.portalPostNotifyButtonConfigure.setEnabled(canRequestPostNotifications(view.getContext()));
        binding.portalPostNotifyButtonConfigure.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logger.trace("onConfigure");
                if (canRequestPostNotifications(v.getContext())) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
                }
            }
        });
        binding.portalPostNotifyButtonNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logger.trace("onNext");
                NavHostFragment.findNavController(PortalFragmentPostNotification.this)
                        .navigate(R.id.action_FragNotify_toNext);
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
        if (canRequestPostNotifications(requireContext())) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        } else {
            logger.trace("Redirect next");
            NavHostFragment.findNavController(PortalFragmentPostNotification.this)
                    .navigate(R.id.action_FragNotify_toNext);
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        logger.trace("");
    }

    private static boolean canRequestPostNotifications(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return true;
            }
        }
        return false;
    }
}
