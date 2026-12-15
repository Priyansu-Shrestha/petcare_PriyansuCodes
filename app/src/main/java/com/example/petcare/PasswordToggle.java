package com.example.petcare;

import android.graphics.drawable.Drawable;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;

import androidx.core.content.ContextCompat;

/**
 * Adds a show / hide (eye) icon at the end of a password EditText.
 * Usage: PasswordToggle.attach(passwordInput);
 */
public final class PasswordToggle {

    private PasswordToggle() { }

    public static void attach(final EditText editText) {

        final Drawable eyeOpen =
                ContextCompat.getDrawable(editText.getContext(), R.drawable.ic_visibility);

        final Drawable eyeClosed =
                ContextCompat.getDrawable(editText.getContext(), R.drawable.ic_visibility_off);

        final boolean[] visible = {false};

        editText.setTransformationMethod(PasswordTransformationMethod.getInstance());
        editText.setCompoundDrawablePadding(12);
        editText.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, eyeClosed, null);

        editText.setOnTouchListener((v, event) -> {

            if (event.getAction() != MotionEvent.ACTION_UP) {
                return false;
            }

            boolean rtl = editText.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;

            boolean hit = rtl
                    ? event.getX() <= editText.getTotalPaddingEnd()
                    : event.getX() >= editText.getWidth() - editText.getTotalPaddingEnd();

            if (!hit) {
                return false;
            }

            int cursor = editText.getSelectionStart();

            visible[0] = !visible[0];

            editText.setTransformationMethod(
                    visible[0]
                            ? HideReturnsTransformationMethod.getInstance()
                            : PasswordTransformationMethod.getInstance()
            );

            editText.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    null, null, visible[0] ? eyeOpen : eyeClosed, null
            );

            if (cursor >= 0) {
                editText.setSelection(cursor);
            }

            v.performClick();

            return true;
        });
    }
}