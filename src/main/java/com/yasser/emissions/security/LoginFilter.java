package com.yasser.emissions.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.yasser.emissions.dao.AppUserDAO;
import com.yasser.emissions.model.AppUser;

// Runs before every request. Anyone can view emissions or register.
// Everything else needs a username and password (HTTP Basic).
public class LoginFilter implements Filter {

	public static final String USERNAME = "loggedInUser";

	@Override
	public void init(FilterConfig config) {
	}

	@Override
	public void destroy() {
	}

	@Override
	public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
			throws IOException, ServletException {

		HttpServletRequest request = (HttpServletRequest) req;
		HttpServletResponse response = (HttpServletResponse) res;

		if (isPublic(request)) {
			chain.doFilter(req, res);
			return;
		}

		String username = checkLogin(request.getHeader("Authorization"));
		if (username == null) {
			response.setHeader("WWW-Authenticate", "Basic realm=\"emissions\"");
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			response.setContentType("text/plain");
			response.getWriter().write("Please log in");
			return;
		}

		request.setAttribute(USERNAME, username);
		chain.doFilter(req, res);
	}

	private boolean isPublic(HttpServletRequest request) {
		String method = request.getMethod();
		String path = request.getPathInfo() == null ? "" : request.getPathInfo();
		boolean viewing = method.equals("GET") && (path.equals("/emissions") || path.startsWith("/emissions/"));
		boolean registering = method.equals("POST") && path.equals("/users");
		return viewing || registering;
	}

	// Returns the username if the login is right, or null if it isn't
	private String checkLogin(String header) {
		if (header == null || !header.startsWith("Basic ")) {
			return null;
		}
		try {
			String decoded = new String(Base64.getDecoder().decode(header.substring(6).trim()),
					StandardCharsets.UTF_8);
			String[] parts = decoded.split(":", 2);
			if (parts.length != 2) {
				return null;
			}
			AppUser user = new AppUserDAO().getUserByName(parts[0]);
			if (user != null && PasswordHasher.matches(parts[1], user.getPasswordHash())) {
				return user.getUsername();
			}
			return null;
		} catch (IllegalArgumentException e) {
			return null; // the header wasn't valid Base64
		}
	}

}
