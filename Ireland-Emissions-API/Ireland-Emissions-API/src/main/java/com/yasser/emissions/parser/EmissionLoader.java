package com.yasser.emissions.parser;

import java.io.InputStream;
import java.util.Collection;
import java.util.Map;

import com.yasser.emissions.model.Emission;

// Reads both files and joins them, so each emission has its predicted and actual figure together
public class EmissionLoader {

	private static final String PREDICTED_FILE = "/data/emissions-projections.xml";
	private static final String ACTUAL_FILE = "/data/sample-actual-2023.json";
	private static final int YEAR = 2023;
	// WEM = "with existing measures"
	private static final String SCENARIO = "WEM";

	public Collection<Emission> load() throws Exception {
		try (InputStream xml = getClass().getResourceAsStream(PREDICTED_FILE);
				InputStream json = getClass().getResourceAsStream(ACTUAL_FILE)) {

			Map<String, Emission> emissions = new ReadEmissionsXml().readXml(xml, YEAR, SCENARIO);
			Map<String, Double> actuals = new ReadEmissionsJson().readJson(json);
			addActuals(emissions, actuals);
			return emissions.values();
		}
	}

	void addActuals(Map<String, Emission> emissions, Map<String, Double> actuals) {
		for (String key : actuals.keySet()) {
			Emission emission = emissions.get(key);
			if (emission != null) {
				emission.setActual(actuals.get(key));
			}
		}
	}

}
