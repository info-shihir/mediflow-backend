package com.example.secure.user;

import com.example.secure.common.exception.UserInformException;
import java.util.Locale;
import org.springframework.stereotype.Component;

/** NIST-style: length over composition rules. Extend here (e.g. breached-password check). */
@Component
public class PasswordPolicy {

    public void validate(String raw, String username) {
        if (raw.length() < 12 || raw.length() > 128) {
            throw new UserInformException("Password must be 12 to 128 characters");
        }
        String user = username == null ? "" : username.toLowerCase(Locale.ROOT);
        String localPart = user.contains("@") ? user.substring(0, user.indexOf('@')) : user;
        String pwd = raw.toLowerCase(Locale.ROOT);
        // Ignore very short local-parts so emails like a@x.com don't over-block.
        boolean hitsLocal = localPart.length() >= 3 && pwd.contains(localPart);
        boolean hitsFull = user.length() >= 3 && pwd.contains(user);
        if (hitsLocal || hitsFull) {
            throw new UserInformException("Password must not contain the username");
        }
    }
}
