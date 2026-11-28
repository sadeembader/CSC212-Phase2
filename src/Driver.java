// A driver with a vehicle. Drivers are compared by ID.
public class Driver extends Person implements IDriver {
    private final String vehiclePlate;
    private final VehicleType vehicleType;

    // the plate must be 3 uppercase letters followed by 4 digits, and the vehicle type is required
    public Driver(int id, String name, String phoneNumber, String vehiclePlate, VehicleType vehicleType) {
        super(id, name, phoneNumber);
        if (!isValidPlate(vehiclePlate))
            throw new IllegalArgumentException("Plate must be 3 uppercase letters followed by 4 digits.");
        if (vehicleType == null)
            throw new IllegalArgumentException("Vehicle type is required.");
        this.vehiclePlate = vehiclePlate;
        this.vehicleType = vehicleType;
    }

    // checks the plate format, for example "ABC1234"
    private boolean isValidPlate(String plate) {
        if (plate == null || plate.length() != 7)
            return false;

        // first 3 characters: uppercase letters A to Z
        for (int i = 0; i < 3; i++) {
            char c = plate.charAt(i);
            if (c < 'A' || c > 'Z')
                return false;
        }

        // last 4 characters: digits 0 to 9
        for (int i = 3; i < 7; i++) {
            char c = plate.charAt(i);
            if (c < '0' || c > '9')
                return false;
        }
        return true;
    }

    public String getVehiclePlate() {
        return vehiclePlate;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    // compare drivers by ID
    public int compareTo(IDriver other) {
        return Integer.compare(id, other.getId());
    }

    // format driver details for printing
    public String toString() {
        return "Driver ID: " + id + ", Name: " + name + ", Phone: " + phoneNumber
                + ", Plate: " + vehiclePlate + ", Type: " + vehicleType;
    }
}
