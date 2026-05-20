public class Patient extends Person {

    private String disease;
    private int healthScore;
    private String status;
    private String assignedDoctor;
    private int rewardPoints;
    private String registeredBy;

    public Patient(int id, String name, int age, String disease,
                   int healthScore, String assignedDoctor, String registeredBy) {
        super(id, name, age);
        this.disease = disease;
        this.healthScore = healthScore;
        this.assignedDoctor = assignedDoctor;
        this.registeredBy = registeredBy;
        this.rewardPoints = 0;
        evaluateStatus();
    }

    public Patient(int id, String name, int age, String disease,
                   int healthScore, String assignedDoctor) {
        this(id, name, age, disease, healthScore, assignedDoctor, "Unknown");
    }

    public String getDisease() { return disease; }
    public int getHealthScore() { return healthScore; }
    public String getStatus() { return status; }
    public String getAssignedDoctor() { return assignedDoctor; }
    public int getRewardPoints() { return rewardPoints; }
    public String getRegisteredBy() { return registeredBy; }

    public void setHealthScore(int score) {
        int oldScore = this.healthScore;
        String oldStatus = this.status;
        this.healthScore = score;
        evaluateStatus();
        
        if (!oldStatus.equals(this.status)) {
            if (oldStatus.equals("Critical") && this.status.equals("Stable")) {
                rewardPoints += 10;
                System.out.println("Reward: +10 points for " + name + " (improved from Critical to Stable)");
            } else if (oldStatus.equals("Stable") && this.status.equals("Critical")) {
                rewardPoints -= 5;
                System.out.println("Penalty: -5 points for " + name + " (deteriorated to Critical)");
            } else if (oldStatus.equals("Observation") && this.status.equals("Stable")) {
                rewardPoints += 5;
                System.out.println("Reward: +5 points for " + name + " (now Stable)");
            } else if (oldStatus.equals("Observation") && this.status.equals("Critical")) {
                rewardPoints -= 3;
                System.out.println("Penalty: -3 points for " + name + " (worsened to Critical)");
            } else if (oldStatus.equals("Stable") && this.status.equals("Observation")) {
                rewardPoints -= 2;
                System.out.println("Penalty: -2 points for " + name + " (deteriorated to Observation)");
            } else if (oldStatus.equals("Critical") && this.status.equals("Observation")) {
                rewardPoints += 3;
                System.out.println("Reward: +3 points for " + name + " (improved from Critical)");
            }
        }
        
        if (oldScore - score > 20) {
            rewardPoints -= 2;
            System.out.println("Penalty: -2 points for " + name + " (sharp health drop of " + (oldScore - score) + " points)");
        }
    }

    public void addRewardPoints(int points) {
        this.rewardPoints += points;
        System.out.println(name + " earned " + points + " reward points. Total: " + rewardPoints);
    }

    public void deductRewardPoints(int points) {
        this.rewardPoints -= points;
        System.out.println(name + " lost " + points + " reward points. Total: " + rewardPoints);
    }

    public void setRewardPoints(int points) {
        this.rewardPoints = points;
    }
    
    @Override
    public void evaluateStatus() {
        if (healthScore > 80) {
            status = "Stable";
        } else if (healthScore >= 50) {
            status = "Observation";
        } else {
            status = "Critical";
        }
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Disease: " + disease);
        System.out.println("Health Score: " + healthScore);
        System.out.println("Status: " + status);
        System.out.println("Doctor: " + assignedDoctor);
        System.out.println("Reward Points: " + rewardPoints);
        System.out.println("Registered by: " + registeredBy);
    }
}