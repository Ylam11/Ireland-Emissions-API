package com.yasser.emissions.service;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;

import com.yasser.emissions.dao.AppUserDAO;
import com.yasser.emissions.model.AppUser;
import com.yasser.emissions.model.Credentials;
import com.yasser.emissions.security.LoginFilter;
import com.yasser.emissions.security.PasswordHasher;

// "/me" always means the person who is logged in, so nobody can change someone else's account
@Path("/users")
public class AppUserService {

	private AppUserDAO dao = new AppUserDAO();

	@POST
	@Consumes("application/json")
	@Produces("text/plain")
	public Response register(Credentials sent) {
		if (sent == null || Responses.isBlank(sent.getUsername()) || Responses.isBlank(sent.getPassword())
				|| sent.getUsername().contains(":")) {
			return Responses.text(400, "A username (without a colon) and password are needed");
		}
		if (dao.getUserByName(sent.getUsername()) != null) {
			return Responses.text(409, "That username is taken");
		}
		dao.persist(new AppUser(sent.getUsername(), PasswordHasher.hash(sent.getPassword())));
		return Responses.text(201, "Registered " + sent.getUsername());
	}

	@GET
	@Path("/me")
	@Produces("text/plain")
	public Response getMe(@Context HttpServletRequest request) {
		return Responses.text(200, "Logged in as " + getUsername(request));
	}

	@PUT
	@Path("/me/password")
	@Consumes("application/json")
	@Produces("text/plain")
	public Response changePassword(Credentials sent, @Context HttpServletRequest request) {
		if (sent == null || Responses.isBlank(sent.getPassword())) {
			return Responses.text(400, "A new password is needed");
		}
		AppUser user = dao.getUserByName(getUsername(request));
		user.setPasswordHash(PasswordHasher.hash(sent.getPassword()));
		dao.merge(user);
		return Responses.text(200, "Password changed");
	}

	@DELETE
	@Path("/me")
	@Produces("text/plain")
	public Response deleteMe(@Context HttpServletRequest request) {
		dao.remove(dao.getUserByName(getUsername(request)));
		return Responses.text(200, "Account deleted");
	}

	private String getUsername(HttpServletRequest request) {
		return (String) request.getAttribute(LoginFilter.USERNAME);
	}

}
