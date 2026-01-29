public class Customer {

    private final String customerId;

    private int moneySpent;
    private int loyaltyPenalty;
    private int totalEmployment;
    private String loyaltyTierCustomer;

    private final HashMap<String, Boolean> employments;           // Stores the employments of the customer
    private final HashMap<String, Boolean> customerBlacklist;     // Deals with the personal blacklist of the customer


    // Main constructor of the class
    public Customer(String id) {
        this.customerId = id;
        this.moneySpent = 0;
        this.loyaltyPenalty = 0;

        this.employments = new HashMap<>();
        this.customerBlacklist = new HashMap<>();

        // Defining the loyalty tier as bronze initially
        this.loyaltyTierCustomer = "BRONZE";
        this.totalEmployment = 0;
    }

    // Adding new employment to the customer's employments hashmap
    public void addEmloymentToCustomer(String freelancerId) {
        employments.put(freelancerId, Boolean.TRUE);
    }

    public void increaseSpending(int amount) {
        moneySpent += amount;
    }

    public void incrementCancellationPenalty() {
        loyaltyPenalty += 250;
    }

    // Employment operations
    public void increaseEmployment() {
        totalEmployment++;
    }

    public void removeExistingEmployment(String freelancerId) {
        employments.remove(freelancerId);
    }


    // Blacklist operations
    public void isToBeBlacklisted(String freelancerId) {
        customerBlacklist.put(freelancerId, Boolean.TRUE);
    }

    public void toBeRemovedFromBlacklist(String freelancerId) {
        customerBlacklist.remove(freelancerId);
    }

    // Deals with the employed of the employer (customer)
    public boolean employeeOf(String freelancerId) {
        // Checks whether the customer has the freelancer as employer
        return employments.containsKey(freelancerId);
    }

    // Customer can also be blacklisted
    public boolean isBlacklisted(String freelancerId) {
        return customerBlacklist.containsKey(freelancerId);
    }

    // Getters
    public int getBlackListSize() {
        return customerBlacklist.getSize();
    }

    public int getTotalEmployment() {
        return totalEmployment;
    }

    public String getLoyaltyTierCustomer() {
        return loyaltyTierCustomer;
    }

    public String getCustomerId() {
        return customerId;
    }

    public int getMoneySpent() {
        return moneySpent;
    }

    // Dealing with loyalty tiers
    public void updateLoyaltyTier() {
        int valueToBeCompared = moneySpent - loyaltyPenalty;
        int effectiveSpending = Math.max(0, valueToBeCompared);

        if (effectiveSpending >= 5000) {
            loyaltyTierCustomer = "PLATINUM";
        } else if (effectiveSpending >= 2000) {
            loyaltyTierCustomer = "GOLD";
        } else if (effectiveSpending >= 500) {
            loyaltyTierCustomer = "SILVER";
        } else {
            loyaltyTierCustomer = "BRONZE";
        }
    }
}
