package com.yasser.emissions.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class Emission {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int emissionId;

	private String category;
	private String gasUnits;
	private double predicted;
	// Double, not double, because most categories have no actual reading
	private Double actual;
	private boolean approved;
	private String approvedBy;

	public Emission() {
	}

	public Emission(String category, String gasUnits, double predicted) {
		this.category = category;
		this.gasUnits = gasUnits;
		this.predicted = predicted;
	}

	public int getEmissionId() {
		return emissionId;
	}

	public void setEmissionId(int emissionId) {
		this.emissionId = emissionId;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public String getGasUnits() {
		return gasUnits;
	}

	public void setGasUnits(String gasUnits) {
		this.gasUnits = gasUnits;
	}

	public double getPredicted() {
		return predicted;
	}

	public void setPredicted(double predicted) {
		this.predicted = predicted;
	}

	public Double getActual() {
		return actual;
	}

	public void setActual(Double actual) {
		this.actual = actual;
	}

	public boolean isApproved() {
		return approved;
	}

	public void setApproved(boolean approved) {
		this.approved = approved;
	}

	public String getApprovedBy() {
		return approvedBy;
	}

	public void setApprovedBy(String approvedBy) {
		this.approvedBy = approvedBy;
	}

}
