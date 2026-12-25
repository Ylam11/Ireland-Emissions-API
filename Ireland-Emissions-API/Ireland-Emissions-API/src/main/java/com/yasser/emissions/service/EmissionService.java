package com.yasser.emissions.service;

import java.util.Collection;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;

import com.yasser.emissions.dao.EmissionDAO;
import com.yasser.emissions.model.Emission;
import com.yasser.emissions.parser.EmissionLoader;
import com.yasser.emissions.security.LoginFilter;

@Path("/emissions")
public class EmissionService {

	private EmissionDAO dao = new EmissionDAO();

	// Reads the XML and JSON files and fills the database
	@POST
	@Path("/load")
	@Produces("text/plain")
	public Response load() throws Exception {
		if (!dao.getAllEmissions().isEmpty()) {
			return Responses.text(409, "The emissions are already loaded");
		}
		Collection<Emission> emissions = new EmissionLoader().load();
		dao.persistAll(emissions);
		return Responses.text(201, "Loaded " + emissions.size() + " emissions");
	}

	@GET
	@Produces("application/json")
	public List<Emission> getEmissions(@QueryParam("category") String category) {
		if (category == null) {
			return dao.getAllEmissions();
		}
		return dao.getEmissionsByCategory(category);
	}

	@GET
	@Path("/{id}")
	@Produces("application/json")
	public Response getEmission(@PathParam("id") int id) {
		Emission emission = dao.getEmissionById(id);
		if (emission == null) {
			return notFound(id);
		}
		return Response.ok(emission).build();
	}

	@POST
	@Consumes("application/json")
	@Produces("application/json")
	public Response createEmission(Emission sent) {
		if (!isValid(sent)) {
			return invalid();
		}
		// built from scratch so nobody can send in their own id or approval
		Emission emission = new Emission(sent.getCategory(), sent.getGasUnits(), sent.getPredicted());
		emission.setActual(sent.getActual());
		dao.persist(emission);
		return Response.status(201).entity(emission).build();
	}

	@PUT
	@Path("/{id}")
	@Consumes("application/json")
	@Produces("application/json")
	public Response updateEmission(@PathParam("id") int id, Emission sent) {
		if (!isValid(sent)) {
			return invalid();
		}
		Emission emission = dao.getEmissionById(id);
		if (emission == null) {
			return notFound(id);
		}
		emission.setCategory(sent.getCategory());
		emission.setGasUnits(sent.getGasUnits());
		emission.setPredicted(sent.getPredicted());
		emission.setActual(sent.getActual());
		// the figures changed, so it has to be approved again
		emission.setApproved(false);
		emission.setApprovedBy(null);
		return Response.ok(dao.merge(emission)).build();
	}

	// Marks an emission as final and records who approved it
	@PUT
	@Path("/{id}/approve")
	@Produces("application/json")
	public Response approveEmission(@PathParam("id") int id, @Context HttpServletRequest request) {
		Emission emission = dao.getEmissionById(id);
		if (emission == null) {
			return notFound(id);
		}
		emission.setApproved(true);
		emission.setApprovedBy((String) request.getAttribute(LoginFilter.USERNAME));
		return Response.ok(dao.merge(emission)).build();
	}

	@DELETE
	@Path("/{id}")
	@Produces("text/plain")
	public Response deleteEmission(@PathParam("id") int id) {
		Emission emission = dao.getEmissionById(id);
		if (emission == null) {
			return notFound(id);
		}
		dao.remove(emission);
		return Responses.text(200, "Emission " + id + " deleted");
	}

	private boolean isValid(Emission emission) {
		return emission != null && !Responses.isBlank(emission.getCategory())
				&& !Responses.isBlank(emission.getGasUnits()) && emission.getPredicted() > 0;
	}

	private Response invalid() {
		return Responses.text(400, "Category, gas units and a predicted value above 0 are needed");
	}

	private Response notFound(int id) {
		return Responses.text(404, "There is no emission with id " + id);
	}

}
