package com.yasser.emissions.service;

import javax.ws.rs.core.Response;

// Small helpers shared by both services
class Responses {

	private Responses() {
	}

	static Response text(int status, String message) {
		return Response.status(status).type("text/plain").entity(message).build();
	}

	static boolean isBlank(String text) {
		return text == null || text.trim().isEmpty();
	}

}
