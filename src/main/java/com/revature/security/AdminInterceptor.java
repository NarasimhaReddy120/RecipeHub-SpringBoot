package com.revature.security;

import com.revature.model.Chef;
import com.revature.service.AuthenticationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Spring HandlerInterceptor that protects admin-only routes.
 *
 * Protected operations:
 *   POST   /ingredients      – create ingredient
 *   PUT    /ingredients/**   – update ingredient
 *   DELETE /ingredients/**   – delete ingredient
 *   DELETE /recipes/**       – delete recipe
 *
 * Bug fix from original AdminMiddleware:
 *   The original checked admin by joining ALL session-token keys into one
 *   string and looking up the chef, which broke with multiple active sessions.
 *   This implementation reads the Bearer token directly from the Authorization
 *   header and looks up the associated chef correctly.
 */
@Component
public class AdminInterceptor implements HandlerInterceptor {

    private final AuthenticationService authService;

    public AdminInterceptor(AuthenticationService authService) {
        this.authService = authService;
    }

    @Override
    public boolean preHandle(HttpServletRequest  request,
                             HttpServletResponse response,
                             Object              handler) throws Exception {

        // Always allow CORS preflight through
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        if (!isAdminRequired(request)) {
            return true;
        }

        // Extract Bearer token
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Unauthorized: missing token");
            return false;
        }

        String token = authHeader.substring(7);
        Chef   chef  = authService.getChefFromSessionToken(token);

        if (chef == null || !chef.isAdmin()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Unauthorized: admin access required");
            return false;
        }

        return true;
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private boolean isAdminRequired(HttpServletRequest request) {
        String method = request.getMethod().toUpperCase();
        String path   = request.getRequestURI();

        // All mutating /ingredients operations require admin
        if (path.startsWith("/ingredients")) {
            return method.equals("POST")
                || method.equals("PUT")
                || method.equals("DELETE");
        }

        // Only DELETE on /recipes/** requires admin
        if (path.matches("/recipes/\\d+") && method.equals("DELETE")) {
            return true;
        }

        return false;
    }
}
