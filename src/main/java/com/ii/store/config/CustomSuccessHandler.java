package com.ii.store.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;

/**
 * Custom authentication success handler component responsible for dynamic post-login routing.
 * Inspects the security principal authorities and dispatches users to appropriate entry points
 * based on their designated administrative or customer roles.
 *
 * @author YourName
 * @since 1.0
 */
@Component
public class CustomSuccessHandler implements AuthenticationSuccessHandler {
    /**
     * Evaluates the authenticated authority scopes to determine the core landing destination.
     * Routes administrators straight to management pipelines while preserving customer storefront pathways.
     *
     * @param request        the incoming HTTP servlet request validation execution frame
     * @param response       the outgoing HTTP servlet response target pipeline context
     * @param authentication the processed security principal token token containing verified roles
     * @throws IOException      if an input or output mismatch occurs during redirection
     * @throws ServletException if any core inner servlet subsystem processing routine fails
     */
    @Override
    public void onAuthenticationSuccess(final HttpServletRequest request,
                                        final HttpServletResponse response,
                                        final Authentication authentication) throws IOException, ServletException {

        final Set<String> roles = AuthorityUtils.authorityListToSet(authentication.getAuthorities());

        if (roles.contains("ROLE_ADMIN")) {
            // Администратора перенаправляем на его отдельную страницу каталога
            response.sendRedirect(request.getContextPath() + "/admin/catalog");
        } else {
            // Обычных пользователей отправляем в покупательский каталог
            response.sendRedirect(request.getContextPath() + "/catalog");
        }
    }
}
