package com.yasser.emissions.parser;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.yasser.emissions.model.Emission;

// Reads the predicted emissions for one year and scenario from the government XML file
public class ReadEmissionsXml {

	public Map<String, Emission> readXml(InputStream xml, int year, String scenario) throws Exception {

		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		// stops a malicious XML file from reading other files on the server
		factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
		Document doc = factory.newDocumentBuilder().parse(xml);

		NodeList rows = doc.getElementsByTagName("Row");
		Map<String, Emission> emissions = new HashMap<>();

		for (int i = 0; i < rows.getLength(); i++) {
			Element row = (Element) rows.item(i);

			String category = getText(row, "Category__1_3");
			String gasUnits = getText(row, "Gas___Units");
			String value = getText(row, "Value");

			if (category.isEmpty() || gasUnits.isEmpty() || value.isEmpty()) {
				continue;
			}
			if (!getText(row, "Year").equals(String.valueOf(year))
					|| !getText(row, "Scenario").equalsIgnoreCase(scenario)) {
				continue;
			}

			double predicted = Double.parseDouble(value);
			if (predicted > 0) {
				emissions.put(EmissionKey.of(category, gasUnits), new Emission(category, gasUnits, predicted));
			}
		}
		return emissions;
	}

	private String getText(Element row, String tag) {
		Node node = row.getElementsByTagName(tag).item(0);
		return node == null ? "" : node.getTextContent().trim();
	}

}
