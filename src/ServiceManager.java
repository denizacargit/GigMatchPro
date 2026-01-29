// The class that stores the default service attributes
public class ServiceManager {

    // Store the predefined service requirements in the custom hashmap
    private final HashMap<String, ServiceType> requiredServices;

    // Main constructor of the class
    public ServiceManager() {
        this.requiredServices = new HashMap<>();
    }

    // Predefined skill requirements
    public void serviceRequirements() {
        newServiceAddition("paint",           70, 60, 50, 85, 90);
        newServiceAddition("web_dev",         95, 75, 85, 80, 90);
        newServiceAddition("graphic_design",  75, 85, 95, 70, 85);
        newServiceAddition("data_entry",      50, 50, 30, 95, 95);
        newServiceAddition("tutoring",        80, 95, 70, 90, 75);
        newServiceAddition("cleaning",        40, 60, 40, 90, 85);
        newServiceAddition("writing",         70, 85, 90, 80, 95);
        newServiceAddition("photography",     85, 80, 90, 75, 90);
        newServiceAddition("plumbing",        85, 65, 60, 90, 85);
        newServiceAddition("electrical",      90, 65, 70, 95, 95);
    }

    // adding the new services to the system
    private void newServiceAddition(String name, int t, int c, int r, int e, int a) {
        requiredServices.put(name, new ServiceType(name, t, c, r, e, a));
    }

    public ServiceType getService(String name) {
        return requiredServices.getValue(name);
    }

    // Checks whether the service is already in the hashmap (if not we'll add it)
    public boolean isExistingService(String serviceName) {
        return requiredServices.containsKey(serviceName);
    }
}

