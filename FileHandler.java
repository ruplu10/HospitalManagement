import java.io.*;
import java.util.*;

public class FileHandler {

    private static final String DATA_DIR = "data/";
    
    public static void loadPatients(String fileName, Management manager) {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        File file = new File(DATA_DIR + fileName);
        if (!file.exists()) {
            System.out.println("File not found. Starting with empty database.");
            return;
        }
        
        int loadedCount = 0;
        int skippedCount = 0;
        
        try (Scanner fileScanner = new Scanner(file)) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine().trim();
                if (line.isEmpty()) continue;
                
                String[] data = line.split(";");
                
                if (data.length < 9) {
                    System.out.println("Skipping invalid row (too few fields): " + line);
                    skippedCount++;
                    continue;
                }
                
                try {
                    String idStr = data[0].trim();
                    int patientId = Integer.parseInt(idStr.replace("P", "").trim());
                    String name = data[1].trim();
                    int age = Integer.parseInt(data[2].trim());
                    String disease = data[5].trim();
                    int healthScore = (int) Double.parseDouble(data[7].trim());
                    String doctor = data[9].trim();
                    
                    String registeredBy = "Unknown";
                    int rewardPoints = 0;
                    
                    if (data.length >= 11) {
                        registeredBy = data[10].trim();
                        if (registeredBy.isEmpty()) registeredBy = "Unknown";
                    }
                    if (data.length >= 12) {
                        try {
                            rewardPoints = Integer.parseInt(data[11].trim());
                        } catch (NumberFormatException e) {
                            rewardPoints = 0;
                        }
                    }
                    
                    if (manager.searchPatient(patientId) == null) {
                        Patient p = new Patient(patientId, name, age, disease, healthScore, doctor, registeredBy);
                        p.setRewardPoints(rewardPoints);
                        manager.addPatient(p, false);
                        loadedCount++;
                    } else {
                        skippedCount++;
                    }
                    
                } catch (NumberFormatException e) {
                    System.out.println("Bad numeric data in row: " + line);
                    skippedCount++;
                }
            }
            System.out.println("Patients loaded: " + loadedCount + " loaded, " + skippedCount + " skipped.");
        } catch (FileNotFoundException e) {
            System.out.println("File not found. Starting with empty database.");
        } catch (Exception e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }

    public static void savePatients(String fileName, Management manager) {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        try (PrintWriter writer = new PrintWriter(DATA_DIR + fileName)) {
            for (Patient p : manager.getPatients()) {
                writer.println(
                    "P" + p.getId() + ";" +
                    p.getName() + ";" +
                    p.getAge() + ";" +
                    "N/A;" +
                    new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()) + ";" +
                    p.getDisease() + ";" +
                    p.getStatus() + ";" +
                    p.getHealthScore() + ";" +
                    "0;" +
                    p.getAssignedDoctor() + ";" +
                    p.getRegisteredBy() + ";" +
                    p.getRewardPoints()
                );
            }
            System.out.println("Saved " + manager.getPatients().size() + " records to " + DATA_DIR + fileName);
        } catch (Exception e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }
}