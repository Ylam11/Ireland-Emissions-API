package com.yasser.emissions.parser;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

// Reads the actual emissions from a JSON file
public class ReadEmissionsJson {

	public Map<String, Double> readJson(InputStream json) throws Exception {

		JSONObject root = (JSONObject) new JSONParser().parse(new InputStreamReader(json, StandardCharsets.UTF_8));
		JSONArray rows = (JSONArray) root.get("Emissions");

		Map<String, Double> actuals = new HashMap<>();

		for (Object item : rows) {
			JSONObject row = (JSONObject) item;
			Object category = row.get("Category");
			Object gasUnits = row.get("Gas Units");
			Object value = row.get("Value");

			if (category != null && gasUnits != null && value != null) {
				actuals.put(EmissionKey.of(category.toString(), gasUnits.toString()),
						Double.parseDouble(value.toString().trim()));
			}
		}
		return actuals;
	}

}
