package com.yasser.emissions.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.yasser.emissions.model.Emission;

class EmissionLoaderTest {

	@Test
	void joinsActualToPredicted() {
		Map<String, Emission> emissions = new HashMap<>();
		emissions.put("1.A|CO2 (kt)", new Emission("1.A", "CO2 (kt)", 100));
		emissions.put("1.B|CO2 (kt)", new Emission("1.B", "CO2 (kt)", 50));

		Map<String, Double> actuals = new HashMap<>();
		actuals.put("1.A|CO2 (kt)", 90.0);
		actuals.put("9.Z|CO2 (kt)", 5.0);

		new EmissionLoader().addActuals(emissions, actuals);

		assertEquals(90.0, emissions.get("1.A|CO2 (kt)").getActual());
		assertNull(emissions.get("1.B|CO2 (kt)").getActual());
		assertEquals(2, emissions.size());
	}

	@Test
	void loadsTheRealFiles() throws Exception {
		assertEquals(242, new EmissionLoader().load().size());
		assertEquals(7, new EmissionLoader().load().stream().filter(e -> e.getActual() != null).count());
	}

}
