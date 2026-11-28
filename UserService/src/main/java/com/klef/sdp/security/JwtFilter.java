package com.klef.sdp.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.klef.sdp.service.UserService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {

	@Autowired
	private JwtUtil jwtUtil;

	@Autowired
	private UserService service;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {

		String requestURI = request.getRequestURI();
		String path = request.getServletPath();

		boolean isPublicEndpoint = requestURI.equals("/user/")
				|| requestURI.equals("/user")
				|| requestURI.equals("/user/test")
				|| requestURI.equals("/user/login")
				|| requestURI.equals("/user/add")
				|| requestURI.equals("/user/allevents")
				|| requestURI.startsWith("/user/event/")
				|| requestURI.contains("/swagger-ui")
				|| requestURI.contains("/v3/api-docs")
				|| requestURI.contains("/actuator")
				|| (path != null && (path.equals("/user/") || path.equals("/user") || path.equals("/user/login") || path.equals("/user/add") || path.equals("/user/test") || path.equals("/user/allevents") || path.startsWith("/user/event/")));

		if (isPublicEndpoint) {
			chain.doFilter(request, response);
			return;
		}

		String header = request.getHeader("Authorization");
		System.out.println("Authorization Header = " + header);

		if (header == null || !header.startsWith("Bearer ")) {
			sendErrorResponse(response, 401, "Authorization header is missing or invalid");
			return;
		}

		String token = header.substring(7).trim();

		try {
			String username = jwtUtil.extractUsername(token);
			System.out.println("Username from JWT = " + username);

			if (SecurityContextHolder.getContext().getAuthentication() == null) {
				UserDetails userDetails = service.loadUserByUsername(username);

				// validate token
				if (userDetails != null && jwtUtil.validateToken(token, userDetails)) {
					UsernamePasswordAuthenticationToken authToken =
							new UsernamePasswordAuthenticationToken(
									userDetails,
									null,
									userDetails.getAuthorities()
							);

					authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

					SecurityContextHolder.getContext().setAuthentication(authToken);
					System.out.println("JWT validation successful");
				} else {
					sendErrorResponse(response, 401, "Invalid or expired token");
					return;
				}
			}
		} catch (Exception e) {
			sendErrorResponse(response, 401, "Invalid token");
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
