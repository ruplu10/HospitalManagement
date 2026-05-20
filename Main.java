import java.util.*;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Management manager = new Management();

        System.out.println("               HOSPITAL MANAGEMENT SYSTEM                   ");
        System.out.println("                      ICT711 Programming                      ");
        
        try {
            FileHandler.loadPatients("patients.csv", manager);
        } catch (Exception e) {
            System.out.println("Error during loading: " + e.getMessage());
        }

        System.out.println("                  SELECT INTERFACE MODE                    ");
        System.out.println("   1. Console Mode (Text-Based Interface)                    ");
        System.out.println("  2. GUI Mode (Graphical User Interface)                    ");
        System.out.print("Enter your choice (1 or 2): ");

        String choice = sc.nextLine().trim();

        if (choice.equals("2")) {
            System.out.println("\nLaunching GUI Mode...");
            SwingUtilities.invokeLater(() -> new HospitalGUI(manager));
            System.out.println("GUI launched! Close the GUI window to exit.\n");
        } else {
            System.out.println("\nLaunching Console Mode...\n");
            runConsoleMode(sc, manager);
        }

        sc.close();
    }

    private static void runConsoleMode(Scanner sc, Management manager) {
        int choice = 0;
        do {
            System.out.println("                      HOSPITAL MANAGEMENT SYSTEM               ");
            System.out.println("   1. Add Patient                                             ");
            System.out.println("  2. View All Patients                                       ");
            System.out.println("  3. Search Patient by ID                                    ");
            System.out.println("   4. Search Patient by Name                                  ");
            System.out.println("   5. Update Health Score                                     ");
            System.out.println("  6. Delete Patient                                          ");
            System.out.println("   7. Run Periodic Evaluation                                 ");
            System.out.println("   8. View Critical Queue                                     ");
            System.out.println("   9. Process Next Critical Patient                           ");
            System.out.println("  10. Save to File                                            ");
            System.out.println("  11. View Reward Points                                      ");
            System.out.println("  12. Sort by Name                                            ");
            System.out.println("  13. Sort by Health Score                                    ");
            System.out.println("  14. Exit                                                    ");
            System.out.print("Enter your choice (1-14): ");

            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number between 1 and 14.");
                continue;
            }

            switch (choice) {
                case 1:
                    addPatient(sc, manager);
                    break;
                case 2:
                    manager.viewPatients();
                    break;
                case 3:
                    searchById(sc, manager);
                    break;
                case 4:
                    searchByName(sc, manager);
                    break;
                case 5:
                    updateHealth(sc, manager);
                    break;
                case 6:
                    deletePatient(sc, manager);
                    break;
                case 7:
                    manager.runEvaluations();
                    break;
                case 8:
                    manager.viewCriticalQueue();
                    break;
                case 9:
                    manager.processNextCritical();
                    break;
                case 10:
                    try {
                        FileHandler.savePatients("patients.csv", manager);
                    } catch (Exception e) {
                        System.out.println("Error saving file: " + e.getMessage());
                    }
                    break;
                case 11:
                    manager.viewRewardPoints();
                    break;
                case 12:
                    manager.sortByName();
                    break;
                case 13:
                    manager.sortByHealthScore();
                    break;
                case 14:
                    System.out.println("\nExiting system. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number between 1 and 14.");
            }
        } while (choice != 14);
    }

    private static void addPatient(Scanner sc, Management manager) {
        try {
            System.out.print("Patient ID (integer): ");
            int id = Integer.parseInt(sc.nextLine().trim());
            
            if (manager.searchPatient(id) != null) {
                System.out.println("Patient with ID " + id + " already exists!");
                return;
            }

            System.out.print("Name: ");
            String name = sc.nextLine().trim();
            if (name.isEmpty()) throw new IllegalArgumentException("Name cannot be empty.");

            System.out.print("Age: ");
            int age = Integer.parseInt(sc.nextLine().trim());
            if (age < 0 || age > 100) throw new IllegalArgumentException("Age must be between 0 and 100.");

            System.out.print("Disease: ");
            String disease = sc.nextLine().trim();
            if (disease.isEmpty()) throw new IllegalArgumentException("Disease cannot be empty.");

            System.out.print("Health Score (0-100): ");
            int score = Integer.parseInt(sc.nextLine().trim());
            if (score < 0 || score > 100) throw new IllegalArgumentException("Health score must be between 0 and 100.");

            System.out.print("Assigned Doctor: ");
            String doctor = sc.nextLine().trim();
            if (doctor.isEmpty()) throw new IllegalArgumentException("Doctor name cannot be empty.");

            System.out.print("Registered by (group member name): ");
            String registeredBy = sc.nextLine().trim();
            if (registeredBy.isEmpty()) registeredBy = "Unknown";

            Patient p = new Patient(id, name, age, disease, score, doctor, registeredBy);
            manager.addPatient(p, true);

        } catch (NumberFormatException e) {
            System.out.println("Invalid number format.");
        } catch (IllegalArgumentException e) {
            System.out.println("Input error: " + e.getMessage());
        }
    }

    private static void searchById(Scanner sc, Management manager) {
        try {
            System.out.print("Enter Patient ID: ");
            int id = Integer.parseInt(sc.nextLine().trim());
            Patient p = manager.searchPatient(id);
            if (p != null) {
                p.displayInfo();
            } else {
                System.out.println("Patient with ID " + id + " not found.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID.");
        }
    }

    private static void searchByName(Scanner sc, Management manager) {
        System.out.print("Enter Patient Name: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }
        Patient p = manager.searchPatientByName(name);
        if (p != null) {
            p.displayInfo();
        } else {
            System.out.println("No patient found with name \"" + name + "\".");
        }
    }

    private static void updateHealth(Scanner sc, Management manager) {
        try {
            System.out.print("Patient ID: ");
            int id = Integer.parseInt(sc.nextLine().trim());
            Patient p = manager.searchPatient(id);
            if (p == null) {
                System.out.println("Patient not found.");
                return;
            }
            System.out.println("Current Health Score: " + p.getHealthScore());
            System.out.print("New Health Score (0-100): ");
            int newScore = Integer.parseInt(sc.nextLine().trim());
            if (newScore < 0 || newScore > 100) {
                System.out.println("Health score must be between 0 and 100.");
                return;
            }
            manager.updateHealth(id, newScore);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        }
    }

    private static void deletePatient(Scanner sc, Management manager) {
        try {
            System.out.print("Patient ID to delete: ");
            int id = Integer.parseInt(sc.nextLine().trim());
            Patient p = manager.searchPatient(id);
            if (p == null) {
                System.out.println("Patient not found.");
                return;
            }
            System.out.print("Delete " + p.getName() + "? (y/n): ");
            String confirm = sc.nextLine().trim().toLowerCase();
            if (confirm.equals("y")) {
                manager.deletePatient(id);
            } else {
                System.out.println("Deletion cancelled.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID.");
        }
    }
}