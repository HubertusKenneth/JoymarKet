package model;

public class Courier extends User{
	private String vehicleType;
    private String vehiclePlate;
    
	public Courier(String userID, String fullName, String email, String password, String phone, String address,
			String vehicleType, String vehiclePlate) {
		super(userID, fullName, email, password, phone, address, "Courier");
		this.vehicleType = vehicleType;
		this.vehiclePlate = vehiclePlate;
	}

	public String getVehicleType() {
		return vehicleType;
	}

	public void setVehicleType(String vehicleType) {
		this.vehicleType = vehicleType;
	}

	public String getVehiclePlate() {
		return vehiclePlate;
	}

	public void setVehiclePlate(String vehiclePlate) {
		this.vehiclePlate = vehiclePlate;
	}
	
	public String getFullName() {
		return fullName;
	}
}
