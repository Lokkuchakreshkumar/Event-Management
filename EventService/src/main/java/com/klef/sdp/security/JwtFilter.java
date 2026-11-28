package com.klef.sdp.security;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {

	@Autowired
	private JwtUtil jwtUtil;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {

		String requestURI = request.getRequestURI();
		String path = request.getServletPath();

		boolean isPublicEndpoint = requestURI.equals("/event")
				|| requestURI.equals("/event/")
				|| requestURI.startsWith("/event/display")
				|| requestURI.startsWith("/event/release-seats")
				|| requestURI.contains("/swagger-ui")
				|| requestURI.contains("/v3/api-docs")
				|| requestURI.contains("/actuator")
				|| (path != null && (path.equals("/event") || path.equals("/event/") || path.startsWith("/event/display") || path.startsWith("/event/release-seats")));

		if (isPublicEndpoint) {
			chain.doFilter(request, response);
			return;
		}

		String header = request.getHeader("Authorization");

		if (header == null || !header.startsWith("Bearer ")) {
			sendErrorResponse(response, 401, "Authorization header is missing or invalid. Please provide a valid Bearer token.");
			return;
		}

		String token = header.substring(7).trim();

		try {
			if (jwtUtil.validateToken(token)) {
				String username = jwtUtil.extractUsername(token);
				String role = jwtUtil.extractRole(token);

				List<SimpleGrantedAuthority> authorities = Collections.emptyList();
				if (role != null && !role.isBlank()) {
					String formattedRole = role.startsWith("ROLE_") ? role : "ROLE_" + role;
					authorities = List.of(new SimpleGrantedAuthority(formattedRole));
				}

				UsernamePasswordAuthenticationToken authToken =
						new UsernamePasswordAuthenticationToken(username, null, authorities);
				authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
				SecurityContextHolder.getContext().setAuthentication(authToken);
			} else {
				sendErrorResponse(response, 401, "Invalid or expired token");
				return;
			}
		} catch (Exception e) {
			sendErrorResponse(response, 401, "Invalid token: " + e.getMessage());
			return;
		}

		chain.doFilter(request, response);
	}

	private void sendErrorResponse(HttpServletResponse response, int status, String message) throws IOException {
		response.setStatus(status);
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");

		String jsonResponse = "{\"error\":\"Unauthorized\",\"message\":\"" + message + "\"}";
		response.getWriter().write(jsonResponse);
	}
}
