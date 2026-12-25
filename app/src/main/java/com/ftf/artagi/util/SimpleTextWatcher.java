package com.ftf.artagi.util;

import android.text.TextWatcher;

/** TextWatcher with empty default methods: only afterTextChanged must be written. */
public abstract class SimpleTextWatcher implements TextWatcher {
    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) { }
}
