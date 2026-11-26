package org.delcom.ifs18000springbootcashflow.framework.auth;

import org.delcom.ifs18000springbootcashflow.domain.entity.User;
import org.delcom.ifs18000springbootcashflow.domain.repository.IUserRepository;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinRequest;
import com.vaadin.flow.server.VaadinResponse;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.VaadinSession;
import jakarta.servlet.http.Cookie;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Optional;

/**
 * Sesi login: user disimpan di VaadinSession + cookie bertanda tangan (cashflow_uid).
 * LOGGED_OUT_KEY mencegah cookie memulihkan sesi setelah logout.
 */
public final class AuthSession {
    private static final String USER_ID_KEY = "cashflow.userId";
    private static final String LOGGED_OUT_KEY = "cashflow.loggedOut";
    private static final String COOKIE = "cashflow_uid";
    private static final int MAX_AGE = 8 * 60 * 60;

    private AuthSession() {
    }

    public static void login(User user) {
        VaadinSession session = VaadinSession.getCurrent();
        session.setAttribute(USER_ID_KEY, user.getId());
        session.setAttribute(LOGGED_OUT_KEY, Boolean.FALSE);
        writeCookie(user.getId() + "." + sign(user.getId()), MAX_AGE);
    }

    public static void logout() {
        VaadinSession session = VaadinSession.getCurrent();
        session.setAttribute(USER_ID_KEY, null);
        session.setAttribute(LOGGED_OUT_KEY, Boolean.TRUE);
        writeCookie("", 0);
        UI ui = UI.getCurrent();
        if (ui != null) {
            ui.getPage().setLocation("/login");
        }
    }

    /** User yang sedang login (dari sesi, atau dipulihkan dari cookie setelah refresh/restart). */
    public static Optional<User> currentUser(IUserRepository users) {
        VaadinSession session = VaadinSession.getCurrent();
        if (session == null) {
            return Optional.empty();
        }
        if (session.getAttribute(USER_ID_KEY) instanceof Integer id) {
            Optional<User> user = users.findById(id);
            if (user.isPresent()) {
                return user;
            }
            session.setAttribute(USER_ID_KEY, null);
        }
        if (Boolean.TRUE.equals(session.getAttribute(LOGGED_OUT_KEY))) {
            return Optional.empty();
        }
        Optional<User> restored = readCookieUserId().flatMap(users::findById);
        restored.ifPresent(u -> session.setAttribute(USER_ID_KEY, u.getId()));
        return restored;
    }

    private static Optional<Integer> readCookieUserId() {
        VaadinRequest request = VaadinService.getCurrentRequest();
        if (request == null || request.getCookies() == null) {
            return Optional.empty();
        }
        for (Cookie c : request.getCookies()) {
            if (COOKIE.equals(c.getName()) && c.getValue() != null) {
                String[] parts = c.getValue().split("\\.", 2);
                try {
                    int id = Integer.parseInt(parts[0]);
                    if (parts.length == 2 && MessageDigest.isEqual(
                            sign(id).getBytes(StandardCharsets.UTF_8), parts[1].getBytes(StandardCharsets.UTF_8))) {
                        return Optional.of(id);
                    }
                } catch (NumberFormatException ignored) {
                    return Optional.empty();
                }
            }
        }
        return Optional.empty();
    }

    private static void writeCookie(String value, int maxAge) {
        VaadinResponse response = VaadinService.getCurrentResponse();
        if (response == null) {
            return;
        }
        Cookie cookie = new Cookie(COOKIE, value);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(maxAge);
        response.addCookie(cookie);
    }

    private static String sign(int id) {
        try {
            String secret = System.getenv("COOKIE_SECRET") != null ? System.getenv("COOKIE_SECRET")
                    : System.getProperty("COOKIE_SECRET", "cashflow-dev-secret");
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(String.valueOf(id).getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
