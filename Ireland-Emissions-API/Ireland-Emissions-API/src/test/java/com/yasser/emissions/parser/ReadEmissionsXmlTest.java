package com.yasser.emissions.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.yasser.emissions.model.Emission;

class ReadEmissionsXmlTest {

	private Map<String, Emission> read(String rows) throws Exception {
		InputStream xml = new ByteArrayInputStream(("<Table>" + rows + "</Table>").getBytes(StandardCharsets.UTF_8));
		return new ReadEmissionsXml().readXml(xml, 2023, "WEM");
	}

	private String row(String year, String scenario, String value) {
		return "<Row><Category__1_3>1.A</Category__1_3><Year>" + year + "</Year><Scenario>" + scenario
				+ "</Scenario><Gas___Units>CO2 (kt)</Gas___Units><Value>" + value + "</Value></Row>";
	}

	@Test
	void keepsARowThatMatches() throws Exception {
		Emission emission = read(row("2023", "WEM", "12.5")).get("1.A|CO2 (kt)");

		assertEquals("1.A", emission.getCategory());
		assertEquals("CO2 (kt)", emission.getGasUnits());
		assertEquals(12.5, emission.getPredicted());
	}

	@Test
	void skipsOtherYearsAndScenarios() throws Exception {
		assertTrue(read(row("2022", "WEM", "12.5")).isEmpty());
		assertTrue(read(row("2023", "WAM", "12.5")).isEmpty());
	}

	@Test
	void skipsEmptyZeroAndNegativeValues() throws Exception {
		assertTrue(read(row("2023", "WEM", "")).isEmpty());
		assertTrue(read(row("2023", "WEM", "0")).isEmpty());
		assertTrue(read(row("2023", "WEM", "-3")).isEmpty());
	}

}
