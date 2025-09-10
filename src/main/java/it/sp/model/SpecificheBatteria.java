package it.sp.model;

import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
public class SpecificheBatteria {
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	@NotBlank(message = "{specificheBatteria.batteryType.notblank}")
	private String batteryType;

	@NotNull
	private Double totalVoltage;
	
	@NotNull
	private Double totalBatteryCurrent;
	
	@NotNull
	private Double ratedCapacity;
	
	private Double maxDischarge;
	
	private Double nominalVoltage;
	
	private Double maxChargeVoltage;
	
	private Double chargingCurrent;
	
	@NotBlank(message = "{specificheBatteria.disegnoJson.notblank}")
	@Column(columnDefinition = "TEXT", nullable = false)   
	private String disegnoJson;

	public String getDisegnoJson() {
	    return disegnoJson;
	}

	public void setDisegnoJson(String disegnoJson) {
	    this.disegnoJson = disegnoJson;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getBatteryType() {
		return batteryType;
	}

	public void setBatteryType(String batteryType) {
		this.batteryType = batteryType;
	}

	public Double getTotalVoltage() {
		return totalVoltage;
	}

	public void setTotalVoltage(Double totalVoltage) {
		this.totalVoltage = totalVoltage;
	}

	public Double getTotalBatteryCurrent() {
		return totalBatteryCurrent;
	}

	public void setTotalBatteryCurrent(Double totalBatteryCurrent) {
		this.totalBatteryCurrent = totalBatteryCurrent;
	}

	public Double getRatedCapacity() {
		return ratedCapacity;
	}

	public void setRatedCapacity(Double ratedCapacity) {
		this.ratedCapacity = ratedCapacity;
	}

	public Double getMaxDischarge() {
		return maxDischarge;
	}

	public void setMaxDischarge(Double maxDischarge) {
		this.maxDischarge = maxDischarge;
	}

	public Double getNominalVoltage() {
		return nominalVoltage;
	}

	public void setNominalVoltage(Double nominalVoltage) {
		this.nominalVoltage = nominalVoltage;
	}

	public Double getMaxChargeVoltage() {
		return maxChargeVoltage;
	}

	public void setMaxChargeVoltage(Double maxChargeVoltage) {
		this.maxChargeVoltage = maxChargeVoltage;
	}

	public Double getChargingCurrent() {
		return chargingCurrent;
	}

	public void setChargingCurrent(Double chargingCurrent) {
		this.chargingCurrent = chargingCurrent;
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		SpecificheBatteria other = (SpecificheBatteria) obj;
		return Objects.equals(id, other.id);
	}

	

	

}
