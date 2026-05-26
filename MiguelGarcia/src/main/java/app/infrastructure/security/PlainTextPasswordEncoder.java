package app.infrastructure.security;


import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Plain text password encoder - stores and compares passwords without any encoding.
 * 
 * WARNING: This is ONLY for the specific requirement of this system where passwords
 * must be stored and compared as plain text. This provides NO security and should
 * NEVER be used in production environments.
 */
public class PlainTextPasswordEncoder implements PasswordEncoder {

    @Override
    public String encode(CharSequence rawPassword) {
        // Return password as-is, no encoding
        return rawPassword.toString();
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        // Compare plain text passwords directly
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }
        return rawPassword.toString().equals(encodedPassword);
    }
}



