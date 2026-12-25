package com.ftf.artagi.controller;

import android.content.Context;
import android.util.Patterns;

import com.ftf.artagi.R;
import com.ftf.artagi.dao.UserDao;
import com.ftf.artagi.model.User;

/** Controller: validation and rules for registration and login. */
public class AuthController {

    private final UserDao userDao;

    public AuthController(Context context) {
        this.userDao = new UserDao(context);
    }

    /** Registers a supporter. Returns 0 if OK, otherwise the string resource of the error. */
    public int register(String name, String email, String phone, String password, String confirm) {
        if (name == null || name.trim().length() < 3) return R.string.err_name;
        if (email == null || !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) return R.string.err_email;
        if (phone != null && !phone.trim().isEmpty() && !phone.trim().matches("[0-9+ ]{8,15}")) return R.string.err_phone;
        if (password == null || password.length() < 6) return R.string.err_password_short;
        if (!password.equals(confirm)) return R.string.err_password_match;
        if (userDao.emailExists(email)) return R.string.err_email_exists;

        User user = new User(name.trim(), email.trim(), phone == null ? "" : phone.trim(), User.ROLE_SUPPORTER);
        long id = userDao.insert(user, password);
        return id > 0 ? 0 : R.string.err_generic;
    }

    /** Returns the user if the credentials are correct, otherwise null. */
    public User login(String email, String password) {
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) return null;
        return userDao.authenticate(email, password);
    }
}
