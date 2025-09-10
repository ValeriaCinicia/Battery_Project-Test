package it.sp.dto;

import java.util.Objects;

public class SpecificheRequestDTO {

    private Long progettoId;
    private String batteryType;
    private Double totalVoltage;
    private Double totalBatteryCurrent;
    private Double ratedCapacity;
    private Double maxDischarge;
    private Double nominalVoltage;
    private Double maxChargeVoltage;
    private Double chargingCurrent;
    private String disegnoJson;
	public Long getProgettoId() {
		return progettoId;
	}
	public void setProgettoId(Long progettoId) {
		this.progettoId = progettoId;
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
	public String getDisegnoJson() {
		return disegnoJson;
	}
	public void setDisegnoJson(String disegnoJson) {
		this.disegnoJson = disegnoJson;
	}
	@Override
	public int hashCode() {
		return Objects.hash(progettoId);
	}
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		SpecificheRequestDTO other = (SpecificheRequestDTO) obj;
		return Objects.equals(progettoId, other.progettoId);
	}
	
	

    
}
