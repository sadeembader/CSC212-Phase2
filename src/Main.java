
import java.util.Scanner;

public class Main {
   public static void main(String[] args) {
      Scanner input = new Scanner(System.in);
      RideSharingSystem system = new RideSharingSystem();
   
      // load the three files before showing the menu
      int ridersLoaded = system.loadRidersFromCSV("riders_100.csv");
      int driversLoaded = system.loadDriversFromCSV("drivers_30.csv");
      int ridesLoaded = system.loadRidesFromCSV("rides_40.csv");
   
      System.out.println("Riders loaded: " + ridersLoaded);
      System.out.println("Drivers loaded: " + driversLoaded);
      System.out.println("Rides loaded: " + ridesLoaded);
   
      int choice;
      do {
         System.out.println("\n--- Ride-Sharing System Menu ---");
         System.out.println("1. List all riders");
         System.out.println("2. Search for a rider by ID");
         System.out.println("3. Search for riders by home city");
         System.out.println("4. List all rides alphabetically by pickup location");
         System.out.println("5. Show the schedule of a rider or a driver");
         System.out.println("6. Show the size and height of each index");
         System.out.println("7. Add a rider");
         System.out.println("8. List the rides whose pickup time falls in a given range");
         System.out.println("9. Find the available drivers of a given vehicle type for a given time slot");
         System.out.println("10. Add a ride (private or shared)");
         System.out.println("11. Cancel a ride");
         System.out.println("12. Remove a rider");
         System.out.println("0. Exit the program");
         System.out.print("Enter your choice: ");
      
         try {
            choice = input.nextInt();
         } catch (Exception e) {
            choice = -1; // not a number, goes to "Invalid choice"
         }
         input.nextLine();
      
         switch (choice) {
            case 1: // list all riders
               LinkedList<IRider> allRiders = system.getAllRiders();
               if (allRiders.empty()) {
                  System.out.println("Rider list is empty.");
               } else {
                  System.out.println("--- All Riders ---");
                  allRiders.findFirst();
                  while (true) {
                     System.out.println(allRiders.retrieve().toString());
                     if (allRiders.last())
                        break;
                     allRiders.findNext();
                  }
               }
               break;
         
            case 2: // search rider by ID
               try {
                  System.out.print("Enter rider ID: ");
                  int searchId = input.nextInt();
                  input.nextLine();
               
                  IRider found = system.searchRiderById(searchId);
                  if (found == null)
                     System.out.println("No rider found with this ID.");
                  else
                     System.out.println(found.toString());
               
                  System.out.println("Number of key comparisons: " + system.nbKeyCompRiderById(searchId));
               } catch (Exception e) {
                  System.out.println("Error: Please enter a number.");
                  input.nextLine();
               }
               break;
         
            case 3: // search riders by home city
               System.out.print("Enter city name to search: ");
               String city = input.nextLine();
               LinkedList<IRider> cityResults = system.searchRidersByHomeCity(city);
            
               if (cityResults.empty()) {
                  System.out.println("No riders found in this city.");
               } else {
                  System.out.println("--- Search Results ---");
                  cityResults.findFirst();
                  while (true) {
                     System.out.println(cityResults.retrieve().toString());
                     if (cityResults.last())
                        break;
                     cityResults.findNext();
                  }
               }
               break;
               
            case 4: // list all rides
               LinkedList<IRide> allRides = system.getAllRidesAlphabetically();
            
               if (allRides.empty()) {
                  System.out.println("Ride list is empty.");
               } else {
                  System.out.println("--- All Rides Alphabetically ---");
               
                  allRides.findFirst();
               
                  while (true) {
                     System.out.println(allRides.retrieve().toString());
                  
                     if (allRides.last())
                        break;
                  
                     allRides.findNext();
                  }
               }
               break;
               
                        case 5: // schedule of a rider or a driver
               try {
                  System.out.print("Show the schedule of (1. Rider  2. Driver): ");
                  int personType = Integer.parseInt(input.nextLine().trim());
                  if (personType != 1 && personType != 2) {
                     System.out.println("Invalid choice.");
                     break;
                  }
               
                  System.out.print("Enter ID: ");
                  int personId = Integer.parseInt(input.nextLine().trim());
               
                  IPerson person;
                  if (personType == 1)
                     person = system.searchRiderById(personId);
                  else
                     person = system.searchDriverById(personId);
               
                  if (person == null) {
                     System.out.println("No one found with this ID.");
                     break;
                  }
               
                     // the schedule BST in order = the rides sorted by time
                  LinkedList<IRide> schedule = person.getSchedule().inOrder();
                  if (schedule.empty()) {
                     System.out.println("The schedule is empty.");
                  } else {
                     System.out.println("--- Schedule of " + person.getName() + " ---");
                     schedule.findFirst();
                     while (true) {
                        System.out.println(schedule.retrieve().toString());
                        if (schedule.last())
                           break;
                        schedule.findNext();
                     }
                  }
               } catch (NumberFormatException e) {
                  System.out.println("Error: Please enter a number.");
               }
               break;
               
            case 6: // size, height and smallest possible height of each index
               System.out.println("--- Indexes ---");
               IndexName[] indexes = IndexName.values();
               for (int i = 0; i < indexes.length; i++) {
                  int n = system.indexSize(indexes[i]);
                  int h = system.indexHeight(indexes[i]);
               
                     // smallest height = ceil(log2(n + 1)): the smallest h where a full tree (2^h - 1 nodes) holds n
                  int minHeight = 0;
                  int fullTree = 0;
                  while (fullTree < n) {
                     minHeight++;
                     fullTree = fullTree * 2 + 1;
                  }
               
                  System.out.println(indexes[i] + ": size = " + n + ", height = " + h
                        + ", smallest possible height = " + minHeight);
               }
               break;
               
            case 7: // add a rider
               try {
                  System.out.print("Enter ID: ");
                  int id = input.nextInt();
                  input.nextLine();
               
                  System.out.print("Enter Full Name: ");
                  String fullName = input.nextLine();
               
                  System.out.print("Enter Email: ");
                  String email = input.nextLine();
               
                  System.out.print("Enter Phone Number (10 digits): ");
                  String phone = input.nextLine();
               
                  System.out.print("Enter Home City: ");
                  String homeCity = input.nextLine();
               
                  Rider newRider = new Rider(id, fullName, email, phone, homeCity);
                  if (system.addRider(newRider))
                     System.out.println("Rider added successfully!");
                  else
                     System.out.println("Error: A rider with the same ID already exists.");
               } catch (IllegalArgumentException e) {
                  System.out.println("Input Error: " + e.getMessage());
               } catch (Exception e) {
                  System.out.println("Error: Please enter the data in the correct format.");
                  input.nextLine();
               }
               break;
               
            case 8: // rides in a pickup time range
               try {
                  System.out.print("Enter start date and time (MM/DD/YYYY HH:MM): ");
                  String[] start = input.nextLine().trim().split("[/ :]+");
               
                  IDateTime from = new DateTime(
                     Integer.parseInt(start[2]),
                     Integer.parseInt(start[0]),
                     Integer.parseInt(start[1]),
                     Integer.parseInt(start[3]),
                     Integer.parseInt(start[4]));
               
                  System.out.print("Enter end date and time (MM/DD/YYYY HH:MM): ");
                  String[] end = input.nextLine().trim().split("[/ :]+");
               
                  IDateTime to = new DateTime(
                     Integer.parseInt(end[2]),
                     Integer.parseInt(end[0]),
                     Integer.parseInt(end[1]),
                     Integer.parseInt(end[3]),
                     Integer.parseInt(end[4]));
               
                  if (from.compareTo(to) > 0) {
                     System.out.println("Invalid time range.");
                  } else {
                     LinkedList<IRide> rangeResults = system.searchRidesByPickupTimeRange(from, to);
                  
                     if (rangeResults.empty()) {
                        System.out.println("No rides found in this time range.");
                     } else {
                        System.out.println("--- Search Results ---");
                     
                        rangeResults.findFirst();
                     
                        while (true) {
                           System.out.println(rangeResults.retrieve().toString());
                        
                           if (rangeResults.last())
                              break;
                        
                           rangeResults.findNext();
                        }
                     }
                  }
               } catch (Exception e) {
                  System.out.println("Invalid date or time.");
               }
               break;    
                          
                        case 9: // available drivers of a vehicle type for a time slot
               try {
                  System.out.print("Choose vehicle type - enter a number (1. SEDAN  2. LUXURY_SEDAN  3. SUV  4. VAN): ");
                  int typeChoice = Integer.parseInt(input.nextLine().trim());
               
                  VehicleType type = null;
                  if (typeChoice == 1)
                     type = VehicleType.SEDAN;
                  else if (typeChoice == 2)
                     type = VehicleType.LUXURY_SEDAN;
                  else if (typeChoice == 3)
                     type = VehicleType.SUV;
                  else if (typeChoice == 4)
                     type = VehicleType.VAN;
               
                  if (type == null) {
                     System.out.println("Input Error: Invalid vehicle type.");
                     break;
                  }
               
                  System.out.print("Enter start date and time (MM/DD/YYYY HH:MM): ");
                  IDateTime slotStart = readDateTime(input.nextLine());
                  System.out.print("Enter end date and time (MM/DD/YYYY HH:MM): ");
                  IDateTime slotEnd = readDateTime(input.nextLine());
               
                  ITimeSlot slot = new TimeSlot(slotStart, slotEnd); // throws if start is not before end
               
                  LinkedList<IDriver> available = system.findAvailableDrivers(slot, type);
                  if (available.empty()) {
                     System.out.println("No available drivers for this time slot.");
                  } else {
                     System.out.println("--- Available Drivers ---");
                     available.findFirst();
                     while (true) {
                        System.out.println(available.retrieve().toString());
                        if (available.last())
                           break;
                        available.findNext();
                     }
                  }
               } catch (IllegalArgumentException e) {
                  System.out.println("Input Error: invalid number, date or time slot.");
               }
               break;
               
            case 10: // add a ride
               try {
                  System.out.println("1. Private Ride");
                  System.out.println("2. Shared Ride");
                  System.out.print("Enter ride type: ");
               
                  int rideType = Integer.parseInt(input.nextLine());
               
                  if (rideType != 1 && rideType != 2) {
                     System.out.println("Invalid ride type.");
                     break;
                  }
               
                  System.out.print("Enter pickup location: ");
                  String pickup = input.nextLine();
               
                  System.out.print("Enter drop-off location: ");
                  String dropoff = input.nextLine();
               
                  System.out.print("Enter pickup date and time (MM/DD/YYYY HH:MM): ");
                  String[] start = input.nextLine().trim().split("[/ :]+");
               
                  IDateTime pickupTime = new DateTime(
                     Integer.parseInt(start[2]),
                     Integer.parseInt(start[0]),
                     Integer.parseInt(start[1]),
                     Integer.parseInt(start[3]),
                     Integer.parseInt(start[4]));
               
                  System.out.print("Enter drop-off date and time (MM/DD/YYYY HH:MM): ");
                  String[] end = input.nextLine().trim().split("[/ :]+");
               
                  IDateTime dropoffTime = new DateTime(
                     Integer.parseInt(end[2]),
                     Integer.parseInt(end[0]),
                     Integer.parseInt(end[1]),
                     Integer.parseInt(end[3]),
                     Integer.parseInt(end[4]));
               
                  ITimeSlot timeSlot = new TimeSlot(pickupTime, dropoffTime);
               
                  System.out.print("Enter driver ID: ");
                  int driverId = Integer.parseInt(input.nextLine());
               
                  int rideId = -1;
               
                  if (rideType == 1) {
                  // Private ride
                     System.out.print("Enter rider ID: ");
                     int riderId = Integer.parseInt(input.nextLine());
                  
                     rideId = system.schedulePrivateRide(pickup, dropoff, timeSlot, riderId, driverId);
                  
                  } else {
                  // Shared ride
                     System.out.print("Enter number of riders: ");
                     int numberOfRiders = Integer.parseInt(input.nextLine());
                  
                     if (numberOfRiders < 2) {
                        System.out.println("Shared ride requires at least two riders.");
                        break;
                     }
                  
                     int[] riderIds = new int[numberOfRiders];
                  
                     for (int i = 0; i < numberOfRiders; i++) {
                        System.out.print("Enter rider ID " + (i + 1) + ": ");
                        riderIds[i] = Integer.parseInt(input.nextLine());
                     }
                  
                     rideId = system.scheduleSharedRide(pickup, dropoff, timeSlot, riderIds, driverId);
                  }
               
                  if (rideId == -1)
                     System.out.println("Error: Ride could not be scheduled.");
                  else
                     System.out.println("Ride added successfully! Ride ID: " + rideId);
               
               } catch (Exception e) {
                  System.out.println("Error: Invalid input.");
               }
               break;
               
            case 11: // cancel a ride
               try {
                  System.out.print("Enter ride ID: ");
                  int cancelId = input.nextInt();
                  input.nextLine();
               
                  if (system.cancelRide(cancelId))
                     System.out.println("Ride cancelled successfully!");
                  else
                     System.out.println("No ride found with this ID.");
               
               } catch (java.util.InputMismatchException e) {
                  System.out.println("Error: Please enter a number.");
                  input.nextLine();
               }
               break;
               
              case 12: // remove a rider
               try {
                  System.out.print("Enter rider ID: ");
                  int removeId = input.nextInt();
                  input.nextLine();
 
                  if (system.removeRider(removeId))
                     System.out.println("Rider removed successfully!");
                  else
                     System.out.println("Error: No rider found with this ID.");
               } catch (Exception e) {
                  System.out.println("Error: Please enter a number.");
                  input.nextLine();
               }
               break;
 
            case 0:
               System.out.println("Exiting the system.");
               break;
            default:
               System.out.println("Invalid choice, please try again.");
         }
      } while (choice != 0);
   
            input.close();
   }

    // converts "MM/DD/YYYY HH:MM" to a DateTime, throws IllegalArgumentException if the format is wrong
   private static IDateTime readDateTime(String text) {
      String[] halves = text.trim().split(" ");
      if (halves.length != 2)
         throw new IllegalArgumentException("Bad date/time");
      String[] date = halves[0].split("/");
      String[] time = halves[1].split(":");
      if (date.length != 3 || time.length != 2)
         throw new IllegalArgumentException("Bad date/time");
      return new DateTime(Integer.parseInt(date[2]), Integer.parseInt(date[0]),
            Integer.parseInt(date[1]), Integer.parseInt(time[0]), Integer.parseInt(time[1]));
   }
}
