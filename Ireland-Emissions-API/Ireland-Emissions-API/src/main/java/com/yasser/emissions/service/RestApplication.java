package com.yasser.emissions.service;

import java.util.HashSet;
import java.util.Set;

import javax.ws.rs.core.Application;

// Lists the services that RESTEasy should use
public class RestApplication extends Application {

	@Override
	public Set<Class<?>> getClasses() {
		Set<Class<?>> classes = new HashSet<>();
		classes.add(EmissionService.class);
		classes.add(AppUserService.class);
		return classes;
	}

}
