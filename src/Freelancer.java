public class Freelancer {

    private final String freelancerId;
    private String serviceType;
    private int jobPrice;
    private double averageFreelancerRating;
    private boolean isNotEmployed;
    private boolean isBlacklisted;
    private boolean isBurnout;
    private int freelancerReviews;
    private int completedJobs;
    private int cancelledJobs;
    private int monthlyCompletedJobs;
    private int monthlyCancelledJobs;
    private String employerId;   // We also store the id of the employer of each freelancer BUT the id belongs to the current customer that they're hired by
    // since they can be hired by only one customer at a time


    // Adding the service types (as they'll belong to the freelancer and later will be used in checking for matches)
    private int T;
    private int C;
    private int R;
    private int E;
    private int A;

    // Main constructor
    public Freelancer(String id, String serviceType, int price, int t, int c, int r, int e, int a) {
        this.freelancerId = id;
        this.serviceType = serviceType;
        this.jobPrice = price;

        this.T = t;
        this.C = c;
        this.R = r;
        this.E = e;
        this.A = a;

        this.averageFreelancerRating = 5.0;
        this.freelancerReviews = 1; // initial implicit 5-star rating
        this.completedJobs = 0;
        this.cancelledJobs = 0;
        this.monthlyCompletedJobs = 0;
        this.monthlyCancelledJobs = 0;
        this.isNotEmployed = true;
        this.isBlacklisted = false;
        this.isBurnout = false;
        this.employerId = null;
    }

    // There'll be initial skill values given to every freelancer that need to be attributed in the beginning (these will change in the process)
    public void setSkillToInit(int t, int c, int r, int e, int a) {
        this.T = t;
        this.C = c;
        this.R = r;
        this.E = e;
        this.A = a;
    }

    ///  Changing those skill values
    // Increasing skill values if necessary
    public void skillIncrease(int changeT, int changeC, int changeR, int changeE, int changeA) {
        // Skill values can't get above 100 so we also check that
        T = Math.min(100, T + changeT);
        C = Math.min(100, C + changeC);
        R = Math.min(100, R + changeR);
        E = Math.min(100, E + changeE);
        A = Math.min(100, A + changeA);
    }

    // Decreasing skill values if necessary
    public void skillDamage() {
        // Skill values can't get below 0 so we also check that
        T = Math.max(0, T - 3);
        C = Math.max(0, C - 3);
        R = Math.max(0, R - 3);
        E = Math.max(0, E - 3);
        A = Math.max(0, A - 3);
    }


    public void incrementRating(int rating) {
        double totalScore = averageFreelancerRating * freelancerReviews + rating;
        freelancerReviews += 1;
        averageFreelancerRating = totalScore / freelancerReviews;
    }

    public double getAverageFreelancerRating() {
        return averageFreelancerRating;
    }

    ///  Component Scores
    // Getting the full score
    public double getSkillScore(ServiceType service) {
        double dotProduct = (double) T * service.t + (double) C * service.c + (double) R * service.r + (double) E * service.e + (double) A * service.a;

        double requiredSum = (double) service.t + service.c + service.r + service.e + service.a;
        if (requiredSum == 0.0) {
            return 0.0;
        } else {
            double divider = (100.0 * requiredSum);
            return dotProduct / divider;
        }
    }

    // Getting the reliability score of the freelancer (for future employments)
    public double getReliabilityScore() {
        int totalJobs = completedJobs + cancelledJobs;
        if (totalJobs == 0) {
            return 1.0;
        } else {
            return 1.0 - ((double) cancelledJobs / totalJobs);
        }
    }

    // Very Crucial: Handling the composite score calculation
    public int getCompositeScore(ServiceType service) {
        final double ws = 0.55;
        final double wr = 0.25;
        final double wl = 0.20;

        double ratingScore = averageFreelancerRating / 5.0;
        double s = getSkillScore(service);
        double rel = getReliabilityScore();

        double burnoutPenalty = isBurnout ? 0.45 : 0.0;

        double raw = 10000.0 * (ws * s + wr * ratingScore + wl * rel - burnoutPenalty);
        double floored = Math.floor(raw);

        if (floored < 0.0) floored = 0.0;
        if (floored > 10000.0) floored = 10000.0;

        return (int) floored;
    }

    public void increaseCompleted() {
        completedJobs++;
    }

    public void increaseCancelled() {
        cancelledJobs++;
    }

    public void increaseMonthlyCompleted() {
        monthlyCompletedJobs++;
    }

    public void increaseMonthlyCancelled() {
        monthlyCancelledJobs++;
    }

    public void resetCountersMonthly() {
        monthlyCompletedJobs = 0;
        monthlyCancelledJobs = 0;
    }

    // Marking the employment process as started
    public void employmentHasStarted(String customerId) {
        employerId = customerId;
        isNotEmployed = false;
    }

    public void employmentHasEnded() {
        employerId = null;
        isNotEmployed = true;
    }


    // Setters
    public void setJobPrice(int jobPrice) {
        this.jobPrice = jobPrice;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public void setBurnout(boolean burnout) {
        this.isBurnout = burnout;
    }

    public void setBlacklisted(boolean blacklisted) {
        this.isBlacklisted = blacklisted;
    }

    // Getters
    public String getFreelancerId() {
        return freelancerId;
    }

    public String getServiceType() {
        return serviceType;
    }

    public int getJobPrice() {
        return jobPrice;
    }

    public int getT() {
        return T;
    }

    public int getC() {
        return C;
    }

    public int getR() {
        return R;
    }

    public int getE() {
        return E;
    }

    public int getA() {
        return A;
    }

    public int getCompletedJobCount() {
        return completedJobs;
    }

    public int getCancelledJobCount() {
        return cancelledJobs;
    }

    public int getMonthlyCompletedJobs() {
        return monthlyCompletedJobs;
    }

    public int getMonthlyCancelledJobs() {
        return monthlyCancelledJobs;
    }

    public String getCurrentCustomer() {
        return employerId;
    }
    public boolean isBlacklisted() {
        return isBlacklisted;
    }

    public boolean isBurnout() {
        return isBurnout;
    }

    public boolean isNotEmployed() {
        return isNotEmployed;
    }

}
