package app.infrastructure.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collection;

public final class SecurityUtil {

    private SecurityUtil() {}

    public static String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return null;
        Object principal = auth.getPrincipal();
        return principal == null ? null : principal.toString();
    }

    public static String getCurrentRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return null;
        Collection<? extends GrantedAuthority> authorities = auth.getAuthorities();
        if (authorities == null || authorities.isEmpty()) return null;
        // Return first authority without ROLE_ prefix.
        String authStr = authorities.iterator().next().getAuthority();
        if (authStr != null && authStr.startsWith("ROLE_")) {
            return authStr.substring(5);
        }
        return authStr;
    }

    public static String getCurrentUserRole() {
        return getCurrentRole();
    }
}

