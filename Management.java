import java.util.*;

public class Management {

    private ArrayList<Patient> patients;
    private LinkedList<Patient> criticalQueue;
    private Map<Integer, String> previousStatus;
    private Map<Integer, Integer> previousHealth;

    public Management() {
        patients = new ArrayList<>();
        criticalQueue = new LinkedList<>();
        previousStatus = new HashMap<>();
        previousHealth = new HashMap<>();
    }

    public ArrayList<Patient> getPatients() {
        return patients;
    }
    
    public LinkedList<Patient> getCriticalQueue() {
        return criticalQueue;
    }
    
    public int getCriticalQueueSize() {
        return criticalQueue.size();
    }
    
    public Patient peekNextCritical() {
        return criticalQueue.peek();
    }

    private void takeSnapshot() {
        for (Patient p : patients) {
            previousStatus.put(p.getId(), p.getStatus());
            previousHealth.put(p.getId(), p.getHealthScore());
        }
    }

    public void addPatient(Patient p, boolean showMessage) {
        if (searchPatient(p.getId()) != null) {
            if (showMessage) {
                System.out.println("Error: Patient with ID " + p.getId() + " already exists!");
            }
            return;
        }
        
        patients.add(p);
        if (p.getStatus().equals("Critical")) {
            criticalQueue.offer(p);
        }
        if (showMessage) {
            System.out.println("Patient added successfully.");
        }
        previousStatus.put(p.getId(), p.getStatus());
        previousHealth.put(p.getId(), p.getHealthScore());
    }

    public void addPatient(Patient p) {
        addPatient(p, false);
    }

    public void updateHealth(int id, int score) {
        Patient p = searchPatient(id);
        if (p != null) {
            p.setHealthScore(score);
            updateCriticalQueue(p);
            System.out.println("Health score updated.");
        } else {
            System.out.println("Patient not found.");
        }
    }
    
    private void updateCriticalQueue(Patient p) {
        if (p.getStatus().equals("Critical") && !criticalQueue.contains(p)) {
            criticalQueue.offer(p);
            System.out.println("Patient moved to Critical - added to treatment queue.");
        } else if (!p.getStatus().equals("Critical") && criticalQueue.contains(p)) {
            criticalQueue.remove(p);
            System.out.println("Patient removed from critical queue (no longer critical).");
        }
    }
    
    private void rebuildCriticalQueue() {
        criticalQueue.clear();
        for (Patient p : patients) {
            if (p.getStatus().equals("Critical")) {
                criticalQueue.offer(p);
            }
        }
    }

    public void runEvaluations() {
        System.out.println("\n=== Running Periodic Evaluation ===");
        int statusChanges = 0;
        int healthChanges = 0;
        int sharpDrops = 0;
        
        for (Patient p : patients) {
            int id = p.getId();
            String oldStatus = previousStatus.get(id);
            int oldHealth = previousHealth.get(id);
            String newStatus = p.getStatus();
            int newHealth = p.getHealthScore();
            
            if (oldStatus == null) {
                oldStatus = newStatus;
                oldHealth = newHealth;
            }
            
            if (!newStatus.equals(oldStatus)) {
                statusChanges++;
                System.out.println("Status changed for " + p.getName() + ": " + oldStatus + " -> " + newStatus);
            }
            
            if (newHealth != oldHealth) {
                healthChanges++;
                int diff = newHealth - oldHealth;
                System.out.println("Health change for " + p.getName() + ": " + oldHealth + " -> " + newHealth + " (" + (diff>0?"+":"") + diff + ")");
                
                if (oldHealth - newHealth > 20) {
                    sharpDrops++;
                    System.out.println("  WARNING: Sharp health drop of " + (oldHealth - newHealth) + " points!");
                }
            }
        }
        
        rebuildCriticalQueue();
        
        if (statusChanges == 0 && healthChanges == 0) {
            System.out.println("No changes in patient status or health score since last evaluation.");
        } else {
            System.out.println("Summary: " + statusChanges + " status change(s), " + healthChanges + " health score change(s), " + sharpDrops + " sharp drop(s).");
        }
        
        takeSnapshot();
        System.out.println("Evaluation complete.\n");
    }

    public void processNextCritical() {
        Patient p = criticalQueue.poll();
        if (p == null) {
            System.out.println("No critical patients in queue.");
            return;
        }
        System.out.println("\n=== Treating Critical Patient (FIFO) ===");
        p.displayInfo();
        int improvement = new Random().nextInt(30) + 10;
        System.out.println("Administering treatment... Health +" + improvement);
        int newScore = p.getHealthScore() + improvement;
        if (newScore > 100) newScore = 100;
        p.setHealthScore(newScore);
        System.out.println("New health score: " + p.getHealthScore());
        System.out.println("New status: " + p.getStatus());
        
        if (!p.getStatus().equals("Critical")) {
            System.out.println("Patient no longer critical - removed from queue.");
        } else {
            criticalQueue.offer(p);
            System.out.println("Still critical - re-added to end of queue.");
        }
    }

    public void viewPatients() {
        if (patients.isEmpty()) {
            System.out.println("No records.");
            return;
        }
        System.out.println("\n=== ALL PATIENTS ===");
        for (Patient p : patients) {
            p.displayInfo();
            System.out.println("----------------");
        }
    }
    
    public Patient searchPatient(int id) {
        for (Patient p : patients) {
            if (p.getId() == id) return p;
        }
        return null;
    }
    
    public Patient searchPatientByName(String name) {
        for (Patient p : patients) {
            if (p.getName().equalsIgnoreCase(name)) return p;
        }
        return null;
    }
    
    public ArrayList<Patient> searchPatientsByNamePartial(String partialName) {
        ArrayList<Patient> results = new ArrayList<>();
        for (Patient p : patients) {
            if (p.getName().toLowerCase().contains(partialName.toLowerCase())) {
                results.add(p);
            }
        }
        return results;
    }
    
    public void deletePatient(int id) {
        Patient p = searchPatient(id);
        if (p != null) {
            patients.remove(p);
            criticalQueue.remove(p);
            previousStatus.remove(id);
            previousHealth.remove(id);
            System.out.println("Patient with ID " + id + " deleted successfully.");
        } else {
            System.out.println("Patient not found.");
        }
    }
    
    public void viewCriticalQueue() {
        if (criticalQueue.isEmpty()) {
            System.out.println("No critical patients in queue.");
            return;
        }
        System.out.println("\n=== Critical Queue (FIFO order) ===");
        int pos = 1;
        for (Patient p : criticalQueue) {
            System.out.println("Position " + pos++ + ": " + p.getName() + " (ID: " + p.getId() + ") - Health: " + p.getHealthScore());
        }
    }
    
    public void viewRewardPoints() {
        System.out.println("\n=== REWARD POINTS ===");
        if (patients.isEmpty()) {
            System.out.println("No patients in system.");
            return;
        }
        for (Patient p : patients) {
            System.out.println(p.getName() + " (ID " + p.getId() + "): " + p.getRewardPoints() + " points");
        }
    }
    
    public void sortByHealthScore() {
        patients.sort((a, b) -> b.getHealthScore() - a.getHealthScore());
        System.out.println("Patients sorted by health score (descending).");
    }

    public void sortByName() {
        patients.sort(Comparator.comparing(Patient::getName));
        System.out.println("Patients sorted by name (alphabetical).");
    }
    
    public int getTotalPatients() {
        return patients.size();
    }
    
    public int getStableCount() {
        int count = 0;
        for (Patient p : patients) {
            if (p.getStatus().equals("Stable")) count++;
        }
        return count;
    }
    
    public int getObservationCount() {
        int count = 0;
        for (Patient p : patients) {
            if (p.getStatus().equals("Observation")) count++;
        }
        return count;
    }
    
    public int getCriticalCount() {
        int count = 0;
        for (Patient p : patients) {
            if (p.getStatus().equals("Critical")) count++;
        }
        return count;
    }
    
    public double getAverageHealthScore() {
        if (patients.isEmpty()) return 0;
        int sum = 0;
        for (Patient p : patients) {
            sum += p.getHealthScore();
        }
        return (double) sum / patients.size();
    }
    
    public int getTotalRewardPoints() {
        int sum = 0;
        for (Patient p : patients) {
            sum += p.getRewardPoints();
        }
        return sum;
    }
}