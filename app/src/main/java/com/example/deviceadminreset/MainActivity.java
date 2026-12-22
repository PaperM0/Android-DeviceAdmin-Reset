package com.example.deviceadminreset;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.admin.DevicePolicyManager;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Reconstructed v1.0 UI/behavior: dark three-button console, manual confirmation.
 */
public class MainActivity extends Activity {

    private static final String TAG = "DeviceAdminReset";
    private static final int REQUEST_ADD_DEVICE_ADMIN = 1001;

    private DevicePolicyManager devicePolicyManager;
    private ComponentName adminComponent;

    private Button activateButton;
    private Button checkButton;
    private Button resetButton;
    private View statusDot;
    private TextView statusTitle;
    private TextView statusDetail;
    private TextView statusBadge;
    private TextView statusMeta;
    private TextView resetHint;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        devicePolicyManager =
                (DevicePolicyManager) getSystemService(DEVICE_POLICY_SERVICE);
        adminComponent = new ComponentName(this, AdminReceiver.class);

        activateButton = findViewById(R.id.btnActivate);
        checkButton = findViewById(R.id.btnCheck);
        resetButton = findViewById(R.id.btnReset);
        statusDot = findViewById(R.id.statusDot);
        statusTitle = findViewById(R.id.statusTitle);
        statusDetail = findViewById(R.id.statusDetail);
        statusBadge = findViewById(R.id.statusBadge);
        statusMeta = findViewById(R.id.statusMeta);
        resetHint = findViewById(R.id.resetHint);

        if (devicePolicyManager == null) {
            Log.e(TAG, "DevicePolicyManager is unavailable on this device");
            setActionsEnabled(false);
            showMessage(
                    R.string.activation_unavailable_title,
                    getString(R.string.activation_unavailable_message));
            return;
        }

        activateButton.setOnClickListener(v -> requestAdminActivation());
        checkButton.setOnClickListener(v -> showStatusCheck());
        resetButton.setOnClickListener(v -> confirmFactoryReset());

        refreshState();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshState();
    }

    @Override
    @SuppressWarnings("deprecation")
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_ADD_DEVICE_ADMIN) {
            return;
        }

        refreshState();
        Toast.makeText(
                        this,
                        isAdminActive()
                                ? R.string.toast_activation_result_on
                                : R.string.toast_activation_result_off,
                        Toast.LENGTH_LONG)
                .show();
    }

    private boolean isAdminActive() {
        return devicePolicyManager != null
                && adminComponent != null
                && devicePolicyManager.isAdminActive(adminComponent);
    }

    private boolean isDeviceOwner() {
        return devicePolicyManager != null
                && devicePolicyManager.isDeviceOwnerApp(getPackageName());
    }

    private void refreshState() {
        if (devicePolicyManager == null || adminComponent == null) {
            return;
        }

        final boolean active = isAdminActive();
        final boolean owner = isDeviceOwner();

        statusMeta.setText(
                getString(
                        R.string.status_meta_format,
                        Build.MANUFACTURER + " " + Build.MODEL,
                        Build.VERSION.RELEASE,
                        Build.VERSION.SDK_INT));

        if (active) {
            statusDot.setBackgroundResource(R.drawable.bg_dot_on);
            statusTitle.setText(R.string.status_active);
            statusTitle.setTextColor(getColor(R.color.success));
            statusBadge.setText(R.string.badge_active);
            statusBadge.setTextColor(getColor(R.color.success));
            statusBadge.setBackgroundResource(R.drawable.bg_badge_on);
            statusDetail.setText(
                    owner ? R.string.status_detail_owner : R.string.status_detail_active);

            activateButton.setText(R.string.btn_activate_done);
            activateButton.setEnabled(false);
            resetButton.setEnabled(true);
            resetHint.setText(R.string.reset_hint_active);
            resetHint.setTextColor(getColor(R.color.warning));
        } else {
            statusDot.setBackgroundResource(R.drawable.bg_dot_off);
            statusTitle.setText(R.string.status_inactive);
            statusTitle.setTextColor(getColor(R.color.text_primary));
            statusBadge.setText(R.string.badge_inactive);
            statusBadge.setTextColor(getColor(R.color.text_secondary));
            statusBadge.setBackgroundResource(R.drawable.bg_badge_off);
            statusDetail.setText(R.string.status_detail_inactive);

            activateButton.setText(R.string.btn_activate);
            activateButton.setEnabled(true);
            resetButton.setEnabled(false);
            resetHint.setText(R.string.reset_hint_inactive);
            resetHint.setTextColor(getColor(R.color.text_muted));
        }
    }

    private void setActionsEnabled(boolean enabled) {
        activateButton.setEnabled(enabled);
        checkButton.setEnabled(enabled);
        resetButton.setEnabled(false);
    }

    private void requestAdminActivation() {
        if (devicePolicyManager == null) {
            return;
        }

        if (isAdminActive()) {
            Toast.makeText(this, R.string.toast_already_active, Toast.LENGTH_SHORT).show();
            refreshState();
            return;
        }

        Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
        intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent);
        intent.putExtra(
                DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                getString(R.string.admin_add_explanation));

        try {
            startActivityForResult(intent, REQUEST_ADD_DEVICE_ADMIN);
        } catch (ActivityNotFoundException e) {
            Log.e(TAG, "No activity can handle ACTION_ADD_DEVICE_ADMIN", e);
            showMessage(
                    R.string.activation_unavailable_title,
                    getString(R.string.activation_unavailable_message));
        }
    }

    private void showStatusCheck() {
        refreshState();

        final boolean active = isAdminActive();
        final boolean owner = isDeviceOwner();
        final String message =
                getString(
                        R.string.check_message,
                        active ? getString(R.string.value_yes) : getString(R.string.value_no),
                        owner
                                ? getString(R.string.value_yes)
                                : getString(R.string.value_no_legacy),
                        Build.VERSION.RELEASE,
                        Build.VERSION.SDK_INT,
                        getString(
                                active
                                        ? R.string.check_ready
                                        : R.string.check_not_ready));

        new AlertDialog.Builder(this)
                .setTitle(R.string.check_dialog_title)
                .setMessage(message)
                .setPositiveButton(R.string.dialog_ok, null)
                .show();
    }

    private void confirmFactoryReset() {
        if (!isAdminActive()) {
            refreshState();
            new AlertDialog.Builder(this)
                    .setTitle(R.string.not_active_dialog_title)
                    .setMessage(R.string.not_active_dialog_message)
                    .setNegativeButton(R.string.dialog_cancel, null)
                    .setPositiveButton(
                            R.string.dialog_go_activate,
                            (dialog, which) -> requestAdminActivation())
                    .show();
            return;
        }

        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setTitle(R.string.reset_dialog_title)
                        .setMessage(R.string.reset_dialog_message)
                        .setNegativeButton(R.string.dialog_cancel, null)
                        .setPositiveButton(
                                R.string.reset_confirm,
                                (ignored, which) -> performFactoryReset())
                        .create();

        dialog.setOnShowListener(
                ignored ->
                        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                                .setTextColor(getColor(R.color.danger_text)));
        dialog.show();
    }

    private void performFactoryReset() {
        if (!isAdminActive()) {
            showMessage(
                    R.string.not_active_dialog_title,
                    getString(R.string.not_active_dialog_message));
            refreshState();
            return;
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE
                    && isDeviceOwner()) {
                devicePolicyManager.wipeDevice(0);
            } else {
                devicePolicyManager.wipeData(0);
            }
            Toast.makeText(this, R.string.toast_reset_submitted, Toast.LENGTH_LONG).show();
        } catch (SecurityException | IllegalStateException e) {
            showResetFailure(e);
        } catch (RuntimeException e) {
            showResetFailure(e);
        }
    }

    private void showResetFailure(RuntimeException error) {
        Log.e(TAG, "Factory reset request was rejected", error);

        String detail = error.getMessage();
        if (detail == null || detail.trim().isEmpty()) {
            detail = error.getClass().getSimpleName();
        } else if (detail.length() > 300) {
            detail = detail.substring(0, 300) + "…";
        }

        showMessage(
                R.string.reset_failed_title,
                getString(R.string.reset_failed_message, detail));
    }

    private void showMessage(int titleResId, String message) {
        new AlertDialog.Builder(this)
                .setTitle(titleResId)
                .setMessage(message)
                .setPositiveButton(R.string.dialog_ok, null)
                .show();
    }
}
