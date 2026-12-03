import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class RideSharingSystem implements IRideSharingSystem {
    // riders indexes
   private IBST<Integer, IRider> ridersById;
   private IBST<String, IBST<Integer, IRider>> ridersByName;
   private IBST<String, IBST<Integer, IRider>> ridersByHomeCity;

    // drivers indexes
   private IBST<Integer, IDriver> driversById;
   private IBST<String, IDriver> driversByPlate;
   private IBST<VehicleType, IBST<Integer, IDriver>> driversByVehicleType;
   

    // rides indexes
   private IBST<Integer, IRide> ridesById;
   private IBST<String, IBST<Integer, IRide>> ridesByPickupLocation;
   private IBST<IDateTime, IBST<Integer, IRide>> ridesByPickupTime;
   // Generate a unique ID for each successfully scheduled ride
   private int nextRideId = 1;

   public RideSharingSystem() {
      ridersById = new BST<Integer, IRider>();
      ridersByName = new BST<String, IBST<Integer, IRider>>();
      ridersByHomeCity = new BST<String, IBST<Integer, IRider>>();
   
      driversById = new BST<Integer, IDriver>();
      driversByPlate = new BST<String, IDriver>();
      driversByVehicleType = new BST<VehicleType, IBST<Integer, IDriver>>();
   
      ridesById = new BST<Integer, IRide>();
      ridesByPickupLocation = new BST<String, IBST<Integer, IRide>>();
      ridesByPickupTime = new BST<IDateTime, IBST<Integer, IRide>>();
   }

    // helper methods for the indexes that have a BST inside a BST

    // add the object to the inner BST of this key, if the key is new make a new inner BST
   private <K extends Comparable<K>, T> void addToIndex(IBST<K, IBST<Integer, T>> index, K key, int id, T obj) {
      if (index.findKey(key)) {
         index.retrieve().insert(id, obj);
      }
      else {
         IBST<Integer, T> inner = new BST<Integer, T>();
         inner.insert(id, obj);
         index.insert(key, inner);
      }
   }

    // remove the object from the inner BST, if it becomes empty remove the key too
   private <K extends Comparable<K>, T> void removeFromIndex(IBST<K, IBST<Integer, T>> index, K key, int id) {
      if (index.findKey(key)) {
         IBST<Integer, T> inner = index.retrieve();
         inner.removeKey(id);
         if (inner.empty())
            index.removeKey(key);
      }
   }

    // return the objects of this key sorted by ID, or an empty list
   private <K extends Comparable<K>, T> LinkedList<T> searchIndex(IBST<K, IBST<Integer, T>> index, K key) {
      if (key != null && index.findKey(key))
         return index.retrieve().inOrder();
      return new LinkedList<T>();
   }

    // loading the files

    // each line: riderId,name,email,phoneNumber,homeCity
    // add the middle rider first so the ID tree is balanced
   public int loadRidersFromCSV(String ridersFilePath) {
      // count the lines to know the array size
      int lines = 0;
      try {
         Scanner file = new Scanner(new File(ridersFilePath));
         while (file.hasNextLine()) {
            file.nextLine();
            lines++;
         }
         file.close();
      } catch (FileNotFoundException e) {
         return -1;
      }
 
      // read the riders into the array
      IRider[] arr = new IRider[lines];
      int size = 0;
      try {
         Scanner file = new Scanner(new File(ridersFilePath));
         while (file.hasNextLine()) {
            String[] parts = file.nextLine().split(",");
            if (parts.length < 5)
               continue; // empty or wrong line
            try {
               int id = Integer.parseInt(parts[0]);
               arr[size] = new Rider(id, parts[1], parts[2], parts[3], parts[4]);
               size++;
            } catch (IllegalArgumentException e) {
               // wrong id or phone, skip it
            }
         }
         file.close();
      } catch (FileNotFoundException e) {
         return -1;
      }
 
      // sort by ID (insertion sort)
      for (int i = 1; i < size; i++) {
         int j = i;
         while (j > 0 && arr[j - 1].getId() > arr[j].getId()) {
            IRider tmp = arr[j];
            arr[j] = arr[j - 1];
            arr[j - 1] = tmp;
            j--;
         }
      }
 
      return addMiddle(arr, 0, size - 1);
   }
 
    // add the middle one, then the same for each half
   private int addMiddle(IRider[] arr, int low, int high) {
      if (low > high)
         return 0;
      int mid = (low + high) / 2;
      int count = 0;
      if (addRider(arr[mid]))
         count = 1;
      return count + addMiddle(arr, low, mid - 1) + addMiddle(arr, mid + 1, high);
   }
 

        // bonus: the drivers are added middle first so the driver-ID index is balanced
   public int loadDriversFromCSV(String driversFilePath) {
      if (driversFilePath == null)
         return -1;
      try {
            // 1. count the lines to know the size of the array
         int lines = 0;
         Scanner file = new Scanner(new File(driversFilePath));
         while (file.hasNextLine()) {
            file.nextLine();
            lines++;
         }
         file.close();
      
            // 2. read the valid drivers into the array
         IDriver[] drivers = new IDriver[lines];
         int n = 0;
         file = new Scanner(new File(driversFilePath));
         while (file.hasNextLine()) {
            String[] parts = file.nextLine().split(",");
            if (parts.length != 5)
               continue; // empty or wrong line
            try {
               int id = Integer.parseInt(parts[0].trim());
               VehicleType type = VehicleType.valueOf(parts[4].trim());
               drivers[n] = new Driver(id, parts[1].trim(), parts[2].trim(), parts[3].trim(), type);
               n++;
            } catch (IllegalArgumentException e) {
                    // wrong id, phone, plate or vehicle type, skip the line
            }
         }
         file.close();
      
            // 3. sort the drivers by ID
         mergeSort(drivers, 0, n - 1);
      
            // 4. add the middle driver first, then the middle of each half
         return addBalanced(drivers, 0, n - 1);
      } catch (FileNotFoundException e) {
         return -1;
      }
   }

    // adds drivers[first..last] middle first, returns how many were added
   private int addBalanced(IDriver[] drivers, int first, int last) {
      if (first > last)
         return 0;
      int mid = (first + last) / 2;
      int count = 0;
      if (addDriver(drivers[mid]))
         count = 1;
      count += addBalanced(drivers, first, mid - 1);  // smaller IDs: left subtree
      count += addBalanced(drivers, mid + 1, last);   // bigger IDs: right subtree
      return count;
   }

    // merge sort from the lecture, sorts people by ID (works for drivers and riders)
   private void mergeSort(IPerson[] A, int l, int r) {
      if (l >= r)
         return;
      int m = (l + r) / 2;
      mergeSort(A, l, m);      // sort first half
      mergeSort(A, m + 1, r);  // sort second half
      merge(A, l, m, r);       // merge
   }

   private void merge(IPerson[] A, int l, int m, int r) {
      IPerson[] B = new IPerson[r - l + 1];
      int i = l, j = m + 1, k = 0;
      while (i <= m && j <= r)
         if (A[i].getId() <= A[j].getId())
            B[k++] = A[i++];
         else
            B[k++] = A[j++];
      if (i > m)
         while (j <= r)
            B[k++] = A[j++];
      else
         while (i <= m)
            B[k++] = A[i++];
      for (k = 0; k < B.length; k++)
         A[l + k] = B[k]; // copy back to the same part of A
   }

    // converts "MM/DD/YYYY HH:MM" to a DateTime, throws IllegalArgumentException if the format is wrong
   private IDateTime parseCSVDateTime(String value) {
      String[] halves = value.trim().split(" ");
      if (halves.length != 2)
         throw new IllegalArgumentException("Bad date/time");
      String[] date = halves[0].split("/");
      String[] time = halves[1].split(":");
      if (date.length != 3 || time.length != 2)
         throw new IllegalArgumentException("Bad date/time");
      return new DateTime(Integer.parseInt(date[2]), Integer.parseInt(date[0]),
            Integer.parseInt(date[1]), Integer.parseInt(time[0]), Integer.parseInt(time[1]));
   }

    // each line: type,pickupLocation,pickupDateTime,dropoffDateTime,dropoffLocation,driverId,riderIds
    // riderIds is one ID for PRIVATE, or IDs separated by ';' for SHARED
   public int loadRidesFromCSV(String ridesFilePath) {
      if (ridesFilePath == null)
         return -1;
      int count = 0;
      try {
         Scanner file = new Scanner(new File(ridesFilePath));
         while (file.hasNextLine()) {
            String[] parts = file.nextLine().split(",");
            if (parts.length != 7)
               continue; // empty or wrong line
            try {
               String type = parts[0].trim();
               String pickup = parts[1].trim();
               ITimeSlot timeSlot = new TimeSlot(parseCSVDateTime(parts[2]), parseCSVDateTime(parts[3]));
               String dropoff = parts[4].trim();
               int driverId = Integer.parseInt(parts[5].trim());
               int rideId = -1;
            
                    // the file has driverId before the rider IDs, the methods take the riders first
               if (type.equals("PRIVATE")) {
                  int riderId = Integer.parseInt(parts[6].trim());
                  rideId = schedulePrivateRide(pickup, dropoff, timeSlot, riderId, driverId);
               }
               else if (type.equals("SHARED")) {
                  String[] ids = parts[6].split(";");
                  int[] riderIds = new int[ids.length];
                  for (int i = 0; i < ids.length; i++)
                     riderIds[i] = Integer.parseInt(ids[i].trim());
                  rideId = scheduleSharedRide(pickup, dropoff, timeSlot, riderIds, driverId);
               }
            
               if (rideId != -1)
                  count++;
            } catch (IllegalArgumentException e) {
                    // wrong number, date or time slot, skip the line
            }
         }
         file.close();
         return count;
      } catch (FileNotFoundException e) {
         return -1;
      }
   }

    // riders

   public boolean addRider(IRider rider) {
      if (rider == null || rider.getName() == null || rider.getHomeCity() == null)
         return false;
   
        // check the id first so we don't add it to some indexes only
      if (ridersById.findKey(rider.getId()))
         return false;
   
        // add it to the three riders indexes
      ridersById.insert(rider.getId(), rider);
      addToIndex(ridersByName, rider.getName(), rider.getId(), rider);
      addToIndex(ridersByHomeCity, rider.getHomeCity(), rider.getId(), rider);
      return true;
   }

   public IRider searchRiderById(int riderId) {
      if (ridersById.findKey(riderId))
         return ridersById.retrieve();
      return null;
   }

   public LinkedList<IRider> searchRidersByName(String fullName) {
      return searchIndex(ridersByName, fullName);
   }

   public LinkedList<IRider> searchRidersByHomeCity(String homeCity) {
      return searchIndex(ridersByHomeCity, homeCity);
   }

   public LinkedList<IRider> getAllRiders() {
      return ridersById.inOrder();
   }
      
   public boolean removeRider(int riderId) {
      if (!ridersById.findKey(riderId))
         return false;
      IRider rider = ridersById.retrieve();
 
      // use a copy so we can remove from the schedule
      LinkedList<IRide> rides = rider.getSchedule().inOrder();
      if (!rides.empty()) {
         rides.findFirst();
         while (true) {
            IRide ride = rides.retrieve();
 
            // private ride
            if (ride instanceof IPrivateRide) {
               cancelRide(ride.getRideId());
            }
            // shared ride, cancel it if empty
            else if (ride instanceof ISharedRide) {
               ISharedRide shared = (ISharedRide) ride;
               shared.removeParticipantById(riderId);
               rider.getSchedule().removeKey(ride.getTimeSlot());
               if (shared.isEmpty())
                  cancelRide(ride.getRideId());
            }
 
            if (rides.last())
               break;
            rides.findNext();
         }
      }
 
      // remove from the riders indexes
      ridersById.removeKey(riderId);
      removeFromIndex(ridersByName, rider.getName(), riderId);
      removeFromIndex(ridersByHomeCity, rider.getHomeCity(), riderId);
      return true;
   }

   

    // drivers

     public boolean addDriver(IDriver driver) {
      if (driver == null || driver.getVehiclePlate() == null || driver.getVehicleType() == null)
         return false;
   
        // check the id and the plate first so we don't add it to some indexes only
      if (driversById.findKey(driver.getId()) || driversByPlate.findKey(driver.getVehiclePlate()))
         return false;
   
        // add it to the three drivers indexes
      driversById.insert(driver.getId(), driver);
      driversByPlate.insert(driver.getVehiclePlate(), driver);
      addToIndex(driversByVehicleType, driver.getVehicleType(), driver.getId(), driver);
      return true;
   }

   public IDriver searchDriverById(int driverId) {
      if (driversById.findKey(driverId))
         return driversById.retrieve();
      return null;
   }

    // drivers of this vehicle type sorted by ID (the inner BST of the type)
   public LinkedList<IDriver> searchDriversByVehicleType(VehicleType vehicleType) {
      return searchIndex(driversByVehicleType, vehicleType);
   }

    // all drivers sorted by ID
   public LinkedList<IDriver> getAllDrivers() {
      return driversById.inOrder();
   }

    // removes the driver after deleting all their rides
   public boolean removeDriver(int driverId) {
      if (!driversById.findKey(driverId))
         return false;
      IDriver driver = driversById.retrieve();
   
        // inOrder gives a new list, so cancelling rides does not change the list we are walking on
      LinkedList<IRide> rides = driver.getSchedule().inOrder();
      if (!rides.empty()) {
         rides.findFirst();
         while (true) {
               // cancelRide removes the ride from every index and every schedule
            cancelRide(rides.retrieve().getRideId());
         
            if (rides.last())
               break;
            rides.findNext();
         }
      }
   
        // remove the driver from the three drivers indexes
      driversById.removeKey(driverId);
      driversByPlate.removeKey(driver.getVehiclePlate());
      removeFromIndex(driversByVehicleType, driver.getVehicleType(), driverId);
      return true;
   }
    // rides

   public int schedulePrivateRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int riderId, int driverId) {
      // Validate the ride information
      if (pickupLocation == null || dropoffLocation == null ||
        timeSlot == null || timeSlot.getStart() == null || timeSlot.getEnd() == null ||
        timeSlot.getStart().compareTo(timeSlot.getEnd()) >= 0)
         return -1;
   
    // Check if the rider exists
      IRider rider = searchRiderById(riderId);
      if (rider == null)
         return -1;
   
    // Check if the driver exists
      IDriver driver = searchDriverById(driverId);
      if (driver == null)
         return -1;
   
    // Check for conflicts in both schedules
      if (rider.getSchedule().findKey(timeSlot) || driver.getSchedule().findKey(timeSlot))
         return -1;
   
    // Create the private ride
      int rideId = nextRideId;
   
      IRide newRide = new PrivateRide(rideId, pickupLocation, dropoffLocation, timeSlot, rider, driver);
   
    // Add the ride to the three ride indexes
      ridesById.insert(rideId, newRide);
   
      addToIndex(ridesByPickupLocation, pickupLocation, rideId, newRide);
   
      addToIndex(ridesByPickupTime,timeSlot.getStart(), rideId, newRide);
   
    // Add the ride to both schedules
      rider.getSchedule().insert(timeSlot, newRide);
      driver.getSchedule().insert(timeSlot, newRide);
   
    // Increment the ID after successful scheduling
      nextRideId++;
   
      return rideId;
   }
   public int scheduleSharedRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int[] riderIds, int driverId) {
      // Validate the ride information
      if (pickupLocation == null || dropoffLocation == null ||
        timeSlot == null || timeSlot.getStart() == null || timeSlot.getEnd() == null ||
        timeSlot.getStart().compareTo(timeSlot.getEnd()) >= 0 || riderIds == null || riderIds.length <2)
         return -1;
   
    // Check if the driver exists
      IDriver driver = searchDriverById(driverId);
      if (driver == null)
         return -1;
   
    // Check the driver's schedule
      if (driver.getSchedule().findKey(timeSlot))
         return -1;
   
    // Create the shared ride
      int rideId = nextRideId;
      SharedRide newRide = new SharedRide(rideId,pickupLocation, dropoffLocation, timeSlot, driver);
   
    // Validate and add all participants
      for (int i = 0; i < riderIds.length; i++) {
         IRider rider = searchRiderById(riderIds[i]);
      
         if (rider == null)
            return -1;
      
        // Check the rider's schedule
         if (rider.getSchedule().findKey(timeSlot))
            return -1;
      
        // Prevent duplicate participants
         if (!newRide.addParticipant(rider))
            return -1;
      }
   
    // Add the ride to the three ride indexes
      ridesById.insert(rideId, newRide);
   
      addToIndex(ridesByPickupLocation,pickupLocation, rideId, newRide);
   
      addToIndex(ridesByPickupTime,timeSlot.getStart(), rideId, newRide);
   
    // Add the ride to the driver's schedule
      driver.getSchedule().insert(timeSlot, newRide);
   
    // Add the ride to all riders' schedules
      LinkedList<IRider> participants = newRide.getParticipants();
   
      if (!participants.empty()) {
         participants.findFirst();
      
         while (!participants.last()) {
            participants.retrieve().getSchedule().insert(timeSlot, newRide);
         
            participants.findNext();
         }
      
         participants.retrieve().getSchedule().insert(timeSlot, newRide);
      }
   
    // Increment the ID after successful scheduling
      nextRideId++;
   
      return rideId;
   }


    // Cancel a ride and remove it from all indexes and schedules
   @Override
   public boolean cancelRide(int rideId) {
   
    // Check if the ride exists
      if (!ridesById.findKey(rideId))
         return false;
   
      IRide ride = ridesById.retrieve();
      ITimeSlot timeSlot = ride.getTimeSlot();
   
    // Remove the ride from the driver's schedule
      ride.getDriver().getSchedule().removeKey(timeSlot);
   
    // Remove the ride from the private rider's schedule
      if (ride instanceof IPrivateRide) {
         IRider rider = ((IPrivateRide) ride).getRider();
         rider.getSchedule().removeKey(timeSlot);
      }
      
      // Remove the ride from all shared riders' schedules
      else if (ride instanceof ISharedRide) {
         LinkedList<IRider> participants = ((ISharedRide) ride).getParticipants();
      
         if (!participants.empty()) {
            participants.findFirst();
         
            while (true) {
               participants.retrieve().getSchedule().removeKey(timeSlot);
            
               if (participants.last())
                  break;
            
               participants.findNext();
            }
         }
      }
   
    // Remove the ride from all three ride indexes
      removeFromIndex(ridesByPickupLocation, ride.getPickupLocation(), rideId);
   
      removeFromIndex(ridesByPickupTime,timeSlot.getStart(), rideId);
   
      ridesById.removeKey(rideId);
   
      return true;
   }
   
   public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation) {
      return searchIndex(ridesByPickupLocation, pickupLocation);
   }


   public LinkedList<IRide> searchRidesByRiderName(String riderName) {
      IBST<Integer, IRide> result = new BST<Integer, IRide>();
   
      LinkedList<IRider> riders = searchRidersByName(riderName);
   
      if (!riders.empty()) {
         riders.findFirst();
      
         while (true) {
            LinkedList<IRide> rides = riders.retrieve().getSchedule().inOrder();
         
            if (!rides.empty()) {
               rides.findFirst();
            
               while (true) {
                  IRide ride = rides.retrieve();
                  result.insert(ride.getRideId(), ride);
               
                  if (rides.last())
                     break;
               
                  rides.findNext();
               }
            }
         
            if (riders.last())
               break;
         
            riders.findNext();
         }
      }
   
      return result.inOrder();
    
   }
   

   public LinkedList<IRider> getSharedRideParticipants(int rideId) {
   // Check if the ride exists
      if (!ridesById.findKey(rideId))
         return new LinkedList<IRider>();
   
      IRide ride = ridesById.retrieve();
   
    // Check if the ride is a shared ride
      if (ride instanceof ISharedRide)
         return ((ISharedRide) ride).getParticipants();
   
      return new LinkedList<IRider>();
   }


   public LinkedList<IRide> getAllRidesAlphabetically() {
    LinkedList<IRide> result = new LinkedList<IRide>();

    // Get the inner BSTs sorted by pickup location
    LinkedList<IBST<Integer, IRide>> locations = ridesByPickupLocation.inOrder();

    if (!locations.empty()) {
        locations.findFirst();

        while (true) {
            LinkedList<IRide> rides = locations.retrieve().inOrder();

            if (!rides.empty()) {
                rides.findFirst();

                while (true) {
                    result.insert(rides.retrieve());

                    if (rides.last())
                        break;

                    rides.findNext();
                }
            }

            if (locations.last())
                break;

            locations.findNext();
        }
    }

    return result;

   }

   public LinkedList<IRide> searchRidesByPickupTimeRange(IDateTime from, IDateTime to) {

    LinkedList<IRide> result = new LinkedList<IRide>();

    // Validate the time range
    if (from == null || to == null || from.compareTo(to) > 0)
        return result;

    // Get the inner BSTs within the time range
    LinkedList<IBST<Integer, IRide>> times = ridesByPickupTime.rangeSearch(from, to);

    if (!times.empty()) {
        times.findFirst();

        while (true) {
            LinkedList<IRide> rides = times.retrieve().inOrder();

            if (!rides.empty()) {
                rides.findFirst();

                while (true) {
                    result.insert(rides.retrieve());

                    if (rides.last())
                        break;

                    rides.findNext();
                }
            }

            if (times.last())
                break;

            times.findNext();
        }
    }

    return result;
       }
       
      // drivers of this type with no ride overlapping the time slot, sorted by ID
   public LinkedList<IDriver> findAvailableDrivers(ITimeSlot timeSlot, VehicleType vehicleType) {
      LinkedList<IDriver> result = new LinkedList<IDriver>();
      if (timeSlot == null)
         return result;
   
        // the drivers of this type, sorted by ID
      LinkedList<IDriver> drivers = searchDriversByVehicleType(vehicleType);
      if (drivers.empty())
         return result;
   
      drivers.findFirst();
      while (true) {
         IDriver driver = drivers.retrieve();
            // findKey is true only if a ride in the schedule overlaps the time slot
         if (!driver.getSchedule().findKey(timeSlot))
            result.insert(driver);
      
         if (drivers.last())
            break;
         drivers.findNext();
      }
      return result;
   }

    // tree statistics

   public int nbKeyCompRiderById(int riderId) {
      return ridersById.nbKeyComp(riderId);
   }

       // size of the index (for a BST inside a BST: the number of keys of the outer BST)
   public int indexSize(IndexName index) {
      if (index == null)
         return 0;
      switch (index) {
         case RIDERS_BY_ID:
            return ridersById.size();
         case RIDERS_BY_NAME:
            return ridersByName.size();
         case RIDERS_BY_HOME_CITY:
            return ridersByHomeCity.size();
         case DRIVERS_BY_ID:
            return driversById.size();
         case DRIVERS_BY_PLATE:
            return driversByPlate.size();
         case DRIVERS_BY_VEHICLE_TYPE:
            return driversByVehicleType.size();
         case RIDES_BY_ID:
            return ridesById.size();
         case RIDES_BY_PICKUP_LOCATION:
            return ridesByPickupLocation.size();
         case RIDES_BY_PICKUP_TIME:
            return ridesByPickupTime.size();
      }
      return 0;
   }

    // height of the index (for a BST inside a BST: the height of the outer BST)
   public int indexHeight(IndexName index) {
      if (index == null)
         return 0;
      switch (index) {
         case RIDERS_BY_ID:
            return ridersById.height();
         case RIDERS_BY_NAME:
            return ridersByName.height();
         case RIDERS_BY_HOME_CITY:
            return ridersByHomeCity.height();
         case DRIVERS_BY_ID:
            return driversById.height();
         case DRIVERS_BY_PLATE:
            return driversByPlate.height();
         case DRIVERS_BY_VEHICLE_TYPE:
            return driversByVehicleType.height();
         case RIDES_BY_ID:
            return ridesById.height();
         case RIDES_BY_PICKUP_LOCATION:
            return ridesByPickupLocation.height();
         case RIDES_BY_PICKUP_TIME:
            return ridesByPickupTime.height();
      }
      return 0;
   }
}
