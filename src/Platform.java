// The file where everything happens...the core logic of everything
import java.util.ArrayList;

public class Platform {
    private final HashMap<String, Freelancer> freelancers;
    private final HashMap<String, Customer> customers;
    private final ServiceManager serviceManager;
    private HashMap<String, String> pendingServiceChanges;
    private HashMap<String, Integer> pendingPriceChanges;
    // One ranking tree per service type
    private final HashMap<String, AVLTree> serviceTrees;

    // Main constructor
    public Platform() {
        this.customers = new HashMap<>();
        this.freelancers = new HashMap<>();
        this.serviceManager = new ServiceManager();
        this.serviceManager.serviceRequirements();

        this.pendingServiceChanges = new HashMap<>();
        this.pendingPriceChanges = new HashMap<>();
        this.serviceTrees = new HashMap<>();
    }

    // Helper methods
    private AVLTree findTree(String serviceType) {
        return serviceTrees.getValue(serviceType);
    }

    private AVLTree ensureTree(String serviceType) {
        AVLTree tree = serviceTrees.getValue(serviceType);
        if (tree == null) {
            ServiceType profile = serviceManager.getService(serviceType);
            if (profile == null) {
                return null;
            }
            tree = new AVLTree(profile);
            serviceTrees.put(serviceType, tree);
        }
        return tree;
    }

    private int calcCustomerPayment(Customer customer, int basePrice) {
        String tier = customer.getLoyaltyTierCustomer();
        double discountRatio;

        if ("PLATINUM".equals(tier)) {
            discountRatio = 0.15;
        } else if ("GOLD".equals(tier)) {
            discountRatio = 0.10;
        } else if ("SILVER".equals(tier)) {
            discountRatio = 0.05;
        } else {
            discountRatio = 0.0;
        }

        double raw = basePrice * (1.0 - discountRatio);
        return (int) Math.floor(raw);
    }

    private void grantSkillGains(Freelancer freelancer, ServiceType service) {
        int[] req = {service.t, service.c, service.r, service.e, service.a};
        int[] order = {0, 1, 2, 3, 4};

        // Sort indices by requirements descending, with T,C,R,E,A tie-break ordering
        for (int i = 0; i < req.length - 1; i++) {
            for (int j = i + 1; j < req.length; j++) {
                if (req[i] < req[j] || (req[i] == req[j] && order[i] > order[j])) {
                    int tmpVal = req[i];
                    req[i] = req[j];
                    req[j] = tmpVal;

                    int tmpIdx = order[i];
                    order[i] = order[j];
                    order[j] = tmpIdx;
                }
            }
        }

        int[] delta = new int[5];
        delta[order[0]] = 2;
        delta[order[1]] = 1;
        delta[order[2]] = 1;

        freelancer.skillIncrease(delta[0], delta[1], delta[2], delta[3], delta[4]);
    }

    private boolean isValidSkill(int v) {
        return v >= 0 && v <= 100;
    }

    public String customerRegistration(String id) {
        if (customers.containsKey(id) || freelancers.containsKey(id)) {
            return "Some error occurred in register_customer.";
        }
        customers.put(id, new Customer(id));
        return "registered customer " + id;
    }

    public String freelancerRegistration(String id, String serviceType, int price, int t, int c, int r, int e, int a) {
        if (freelancers.containsKey(id) || customers.containsKey(id)) {
            return "Some error occurred in register_freelancer.";
        }

        if (!serviceManager.isExistingService(serviceType)) {
            return "Some error occurred in register_freelancer.";
        }
        if (price <= 0 ||
                !isValidSkill(t) || !isValidSkill(c) || !isValidSkill(r) ||
                !isValidSkill(e) || !isValidSkill(a)) {
            return "Some error occurred in register_freelancer.";
        }

        Freelancer newFreelancer = new Freelancer(id, serviceType, price, t, c, r, e, a);
        freelancers.put(id, newFreelancer);

        if (newFreelancer.isNotEmployed() && !newFreelancer.isBlacklisted()) {
            AVLTree tree = ensureTree(serviceType);
            if (tree != null) {
                tree.addOrUpdate(newFreelancer);
            }
        }

        return "registered freelancer " + id;
    }

    public String employFreelancerForCustomer(String customerId, String freelancerId) {
        Freelancer freelancer = freelancers.getValue(freelancerId);
        Customer customer = customers.getValue(customerId);

        if (customer == null || freelancer == null || freelancer.isBlacklisted() || !freelancer.isNotEmployed() || customer.isBlacklisted(freelancerId)) {
            return "Some error occurred in employ.";
        }

        // Update states as when the customer employs a freelancer both of their attributes change
        freelancer.employmentHasStarted(customerId);
        customer.addEmloymentToCustomer(freelancerId);
        customer.increaseEmployment();

        AVLTree tree = findTree(freelancer.getServiceType());
        if (tree != null) {
            tree.removeItem(freelancer);
        }

        return customerId + " employed " + freelancerId + " for " + freelancer.getServiceType();
    }

    public String FinishAndRate(String freelancerId, int rating) {
        Freelancer freelancer = freelancers.getValue(freelancerId);
        if (freelancer == null || rating < 0 || rating > 5) {
            return "Some error occurred in complete_and_rate.";
        }
        if (freelancer.isNotEmployed()) {
            return "Some error occurred in complete_and_rate.";
        }

        String custId = freelancer.getCurrentCustomer();
        if (custId == null) {
            return "Some error occurred in complete_and_rate.";
        }

        Customer customer = customers.getValue(custId);
        if (customer == null) {
            return "Some error occurred in complete_and_rate.";
        }

        freelancer.incrementRating(rating);
        freelancer.increaseCompleted();
        freelancer.increaseMonthlyCompleted();

        // Apply gains to freelancer as they've done an adequate job
        if (rating >= 4) {
            ServiceType serviceProfile = serviceManager.getService(freelancer.getServiceType());
            if (serviceProfile != null) {
                grantSkillGains(freelancer, serviceProfile);
            }
        }

        // Dealing with the payment done by the customer (their spending will increase)
        int payment = calcCustomerPayment(customer, freelancer.getJobPrice());
        customer.increaseSpending(payment);

        // End employment
        freelancer.employmentHasEnded();
        customer.removeExistingEmployment(freelancerId);

        AVLTree tree = findTree(freelancer.getServiceType());
        if (tree != null && !freelancer.isBlacklisted() && freelancer.isNotEmployed()) {
            tree.addOrUpdate(freelancer);
        }

        return freelancerId + " completed job for " + custId + " with rating " + rating;
    }

    // If the job hasn't ended but freelancer has cancelled
    public String cancelByFreelancer(String freelancerId) {
        Freelancer freelancer = freelancers.getValue(freelancerId);
        if (freelancer == null || freelancer.isNotEmployed()) {
            return "Some error occurred in cancel_by_freelancer.";
        }

        String custId = freelancer.getCurrentCustomer();
        if (custId == null) {
            return "Some error occurred in cancel_by_freelancer.";
        }

        Customer customer = customers.getValue(custId);
        if (customer == null) {
            return "Some error occurred in cancel_by_freelancer.";
        }

        // Apply penalties
        freelancer.incrementRating(0);
        freelancer.increaseCancelled();
        freelancer.increaseMonthlyCancelled();
        freelancer.skillDamage();

        freelancer.employmentHasEnded();
        customer.removeExistingEmployment(freelancerId);

        StringBuilder output = new StringBuilder();
        output.append("cancelled by freelancer: ")
                .append(freelancerId)
                .append(" cancelled ")
                .append(custId);

        // Check ban condition
        if (freelancer.getMonthlyCancelledJobs() >= 5) {
            freelancer.setBlacklisted(true);
            output.append("\nplatform banned freelancer: ").append(freelancerId);
        }

        AVLTree tree = findTree(freelancer.getServiceType());
        if (tree != null) {
            if (freelancer.isNotEmployed() && !freelancer.isBlacklisted()) {
                tree.addOrUpdate(freelancer);
            } else {
                tree.removeItem(freelancer);
            }
        }

        return output.toString();
    }

    // Dealing with the possibility that the job is ended before the normal time, by the customer
    public String cancelByCustomer(String customerId, String freelancerId) {
        Customer customer = customers.getValue(customerId);
        Freelancer freelancer = freelancers.getValue(freelancerId);

        // If customer and freelancer aren't in an employment relation, log an error
        if (customer == null || freelancer == null || !customer.employeeOf(freelancerId)) {
            return "Some error occurred in cancel_by_customer.";
        }

        customer.removeExistingEmployment(freelancerId);
        customer.incrementCancellationPenalty();
        freelancer.employmentHasEnded();

        AVLTree tree = findTree(freelancer.getServiceType());
        if (tree != null && freelancer.isNotEmployed() && !freelancer.isBlacklisted()) {
            tree.addOrUpdate(freelancer);
        }

        return "cancelled by customer: " + customerId + " cancelled " + freelancerId;
    }

    public String changeService(String freelancerId, String newService, int newPrice) {
        Freelancer freelancer = freelancers.getValue(freelancerId);
        if (freelancer == null || !serviceManager.isExistingService(newService) || newPrice <= 0) {
            return "Some error occurred in change_service.";
        }

        pendingServiceChanges.put(freelancerId, newService);
        pendingPriceChanges.put(freelancerId, newPrice);

        String oldService = freelancer.getServiceType();
        return "service change for " + freelancerId + " queued from " + oldService + " to " + newService;
    }

    public String queryFreelancer(String freelancerId) {
        Freelancer freelancer = freelancers.getValue(freelancerId);
        if (freelancer == null) {
            return "Some error occurred in query_freelancer.";
        }

        String availableStr = freelancer.isNotEmployed() ? "yes" : "no";
        String burnoutStr = freelancer.isBurnout() ? "yes" : "no";

        return String.format(
                "%s: %s, price: %d, rating: %.1f, completed: %d, cancelled: %d, skills: (%d,%d,%d,%d,%d), available: %s, burnout: %s",
                freelancer.getFreelancerId(),
                freelancer.getServiceType(),
                freelancer.getJobPrice(),
                freelancer.getAverageFreelancerRating(),
                freelancer.getCompletedJobCount(),
                freelancer.getCancelledJobCount(),
                freelancer.getT(), freelancer.getC(), freelancer.getR(),
                freelancer.getE(), freelancer.getA(),
                availableStr, burnoutStr
        );
    }

    public String queryCustomer(String customerId) {
        Customer customer = customers.getValue(customerId);
        if (customer == null) {
            return "Some error occurred in query_customer.";
        }

        return String.format(
                "%s: total spent: $%d, loyalty tier: %s, blacklisted freelancer count: %d, total employment count: %d",
                customer.getCustomerId(),
                customer.getMoneySpent(),
                customer.getLoyaltyTierCustomer(),
                customer.getBlackListSize(),
                customer.getTotalEmployment()
        );
    }
    // When a customer blacklists a freelancer
    public String blackList(String customerId, String freelancerId) {
        Customer customer = customers.getValue(customerId);
        Freelancer freelancer = freelancers.getValue(freelancerId);

        if (customer == null || freelancer == null || customer.isBlacklisted(freelancerId)) {
            return "Some error occurred in blacklist.";
        }

        customer.isToBeBlacklisted(freelancerId);
        return customerId + " blacklisted " + freelancerId;
    }

    // When a customer unblacklists a freelancer
    public String unblacklist(String customerId, String freelancerId) {
        Customer customer = customers.getValue(customerId);
        Freelancer freelancer = freelancers.getValue(freelancerId);

        if (customer == null || freelancer == null || !customer.isBlacklisted(freelancerId)) {
            return "Some error occurred in unblacklist.";
        }

        customer.toBeRemovedFromBlacklist(freelancerId);
        return customerId + " unblacklisted " + freelancerId;
    }


    public String updateSkill(String freelancerId, int t, int c, int r, int e, int a) {
        Freelancer freelancer = freelancers.getValue(freelancerId);
        if (freelancer == null ||
                !isValidSkill(t) || !isValidSkill(c) || !isValidSkill(r) ||
                !isValidSkill(e) || !isValidSkill(a)) {
            return "Some error occurred in update_skill.";
        }

        freelancer.setSkillToInit(t, c, r, e, a);

        AVLTree tree = findTree(freelancer.getServiceType());
        if (tree != null) {
            if (freelancer.isNotEmployed() && !freelancer.isBlacklisted()) {
                tree.addOrUpdate(freelancer);
            } else {
                tree.removeItem(freelancer);
            }
        }

        return "updated skills of " + freelancerId + " for " + freelancer.getServiceType();
    }

    public String requestJob(String customerId, String serviceType, int topK) {
        Customer customer = customers.getValue(customerId);
        if (customer == null || !serviceManager.isExistingService(serviceType) || topK <= 0) {
            return "Some error occurred in request_job.";
        }

        AVLTree tree = findTree(serviceType);
        if (tree == null || tree.getSize() == 0) {
            return "no freelancers available";
        }

        ArrayList<Freelancer> ranked = tree.getKeyOfTop(topK, customer);
        if (ranked.isEmpty()) {
            return "no freelancers available";
        }

        ServiceType profile = serviceManager.getService(serviceType);
        int numListed = ranked.size();

        StringBuilder out = new StringBuilder();
        out.append("available freelancers for ").append(serviceType).append(" (top ").append(numListed).append("):\n");

        for (int i = 0; i < numListed; i++) {
            Freelancer f = ranked.get(i);
            out.append(String.format("%s - composite: %d, price: %d, rating: %.1f\n", f.getFreelancerId(), f.getCompositeScore(profile), f.getJobPrice(), f.getAverageFreelancerRating()));
        }

        // Employ the best option (first one)
        Freelancer chosen = ranked.get(0);

        AVLTree chosenTree = findTree(chosen.getServiceType());
        if (chosenTree != null) {
            chosenTree.removeItem(chosen);
        }

        // Start the employment (necessary operations that should be done in that case)
        chosen.employmentHasStarted(customerId);
        customer.addEmloymentToCustomer(chosen.getFreelancerId());
        customer.increaseEmployment();

        out.append("auto-employed best freelancer: ")
                .append(chosen.getFreelancerId())
                .append(" for customer ")
                .append(customerId);

        return out.toString();
    }

    public String simulateMonth() {

        // Burnout update, monthly counters reset, and tree sync
        for (Freelancer f : freelancers.values()) {
            int monthCompleted = f.getMonthlyCompletedJobs();

            if (f.isBurnout()) {
                if (monthCompleted <= 2) {
                    f.setBurnout(false);
                }
            } else {
                if (monthCompleted >= 5) {
                    f.setBurnout(true);
                }
            }

            f.resetCountersMonthly();

            AVLTree tree = findTree(f.getServiceType());
            if (tree != null) {
                if (f.isNotEmployed() && !f.isBlacklisted()) {
                    tree.addOrUpdate(f);
                } else {
                    tree.removeItem(f);
                }
            }
        }

        // Loyalty tiers
        for (Customer c : customers.values()) {
            c.updateLoyaltyTier();
        }

        // Apply queued service changes
        for (String freelancerId : pendingServiceChanges.keys()) {
            Freelancer freelancer = freelancers.getValue(freelancerId);
            String newService = pendingServiceChanges.getValue(freelancerId);
            if (freelancer == null || newService == null) {
                continue;
            }

            String oldService = freelancer.getServiceType();
            if (!newService.equals(oldService)) {
                AVLTree oldTree = findTree(oldService);
                if (oldTree != null) {
                    oldTree.removeItem(freelancer);
                }

                freelancer.setServiceType(newService);

                AVLTree newTree = ensureTree(newService);
                if (newTree != null && freelancer.isNotEmployed() && !freelancer.isBlacklisted()) {
                    newTree.addOrUpdate(freelancer);
                }
            }
        }

        // Apply queued price changes
        for (String freelancerId : pendingPriceChanges.keys()) {
            Freelancer freelancer = freelancers.getValue(freelancerId);
            Integer newPrice = pendingPriceChanges.getValue(freelancerId);

            if (freelancer != null && newPrice != null) {
                freelancer.setJobPrice(newPrice);
            }
        }

        // Reset queues (as they're emptied and will be defined again for the new case)
        pendingServiceChanges = new HashMap<>();
        pendingPriceChanges = new HashMap<>();

        return "month complete";
    }
}

