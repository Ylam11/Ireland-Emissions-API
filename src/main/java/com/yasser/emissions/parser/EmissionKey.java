package com.yasser.emissions.parser;

// Category and gas together identify one emission, so both files are matched on this key
public class EmissionKey {

	private EmissionKey() {
	}

	public static String of(String category, String gasUnits) {
		return category.trim() + "|" + gasUnits.trim();
	}

}
