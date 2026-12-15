package com.example.petcare;

import android.os.CountDownTimer;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;

import java.util.concurrent.TimeUnit;

/**
 * Sends a Firebase SMS OTP to the user's SIM number and shows an OTP dialog.
 * It only returns a PhoneAuthCredential; the caller decides what to do with it
 * (sign in, link, reset password ...).
 */
public class PhoneOtpHelper {

    public interface Listener {

        // OTP typed by the user (or auto-detected by Google Play services)
        void onCredential(PhoneAuthCredential credential);

        // SMS could not be sent
        void onFailed(String message);
    }

    private static final int RESEND_SECONDS = 30;

    private final AppCompatActivity activity;
    private final Listener listener;
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    private String phone;
    private String verificationId;
    private PhoneAuthProvider.ForceResendingToken resendToken;

    private AlertDialog dialog;
    private EditText codeInput;
    private CountDownTimer timer;

    public PhoneOtpHelper(AppCompatActivity activity, Listener listener) {
        this.activity = activity;
        this.listener = listener;
    }

    // phoneE164 example: +9779812345678
    public void send(String phoneE164) {

        phone = phoneE164;
        verificationId = null;
        resendToken = null;

        startVerification(false);
    }

    private void startVerification(boolean resend) {

        PhoneAuthOptions.Builder builder =
                PhoneAuthOptions.newBuilder(auth)
                        .setPhoneNumber(phone)
                        .setTimeout(60L, TimeUnit.SECONDS)
                        .setActivity(activity)
                        .setCallbacks(callbacks);

        if (resend && resendToken != null) {
            builder.setForceResendingToken(resendToken);
        }

        PhoneAuthProvider.verifyPhoneNumber(builder.build());
    }

    private final PhoneAuthProvider.OnVerificationStateChangedCallbacks callbacks =
            new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                @Override
                public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                    dismissDialog();
                    listener.onCredential(credential);
                }

                @Override
                public void onVerificationFailed(@NonNull FirebaseException e) {
                    dismissDialog();
                    listener.onFailed(AuthUtils.friendlyError(e));
                }

                @Override
                public void onCodeSent(
                        @NonNull String id,
                        @NonNull PhoneAuthProvider.ForceResendingToken token
                ) {

                    verificationId = id;
                    resendToken = token;

                    if (dialog != null && dialog.isShowing()) {
                        Toast.makeText(activity, "OTP sent again", Toast.LENGTH_SHORT).show();
                    } else {
                        showDialog(null);
                    }
                }
            };

    // Shows the OTP box. Pass an error text to re-open it after a wrong code.
    public void showDialog(String error) {

        if (activity.isFinishing() || activity.isDestroyed() || verificationId == null) {
            return;
        }

        dismissDialog();

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(24), dp(12), dp(24), 0);

        TextView info = new TextView(activity);
        info.setText("Enter the 6-digit code sent by SMS to " + phone);
        layout.addView(info);

        codeInput = new EditText(activity);
        codeInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        codeInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(6)});
        codeInput.setGravity(Gravity.CENTER);
        codeInput.setHint("6-digit OTP");
        codeInput.setLetterSpacing(0.3f);
        layout.addView(codeInput);

        if (error != null) {
            codeInput.setError(error);
        }

        dialog = new AlertDialog.Builder(activity)
                .setTitle("Verify your phone")
                .setView(layout)
                .setCancelable(false)
                .setPositiveButton("Verify", null)
                .setNegativeButton("Cancel", null)
                .setNeutralButton("Resend OTP", null)
                .create();

        dialog.setOnShowListener(d -> {

            Button verify = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            Button cancel = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
            Button resend = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);

            verify.setOnClickListener(v -> {

                String code = codeInput.getText().toString().trim();

                if (code.length() != 6) {
                    codeInput.setError("Enter the 6-digit code");
                    return;
                }

                PhoneAuthCredential credential =
                        PhoneAuthProvider.getCredential(verificationId, code);

                dismissDialog();
                listener.onCredential(credential);
            });

            cancel.setOnClickListener(v -> dismissDialog());

            resend.setOnClickListener(v -> {
                startVerification(true);
                startResendCountdown(resend);
            });

            startResendCountdown(resend);
        });

        dialog.show();
    }

    private void startResendCountdown(Button resend) {

        if (timer != null) {
            timer.cancel();
        }

        resend.setEnabled(false);

        timer = new CountDownTimer(RESEND_SECONDS * 1000L, 1000) {

            @Override
            public void onTick(long millisUntilFinished) {
                resend.setText("Resend in " + (millisUntilFinished / 1000) + "s");
            }

            @Override
            public void onFinish() {
                resend.setText("Resend OTP");
                resend.setEnabled(true);
            }
        }.start();
    }

    private void dismissDialog() {

        if (timer != null) {
            timer.cancel();
            timer = null;
        }

        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }

        dialog = null;
    }

    // Call from onDestroy()
    public void cancel() {
        dismissDialog();
    }

    private int dp(int value) {
        return (int) (value * activity.getResources().getDisplayMetrics().density);
    }
}