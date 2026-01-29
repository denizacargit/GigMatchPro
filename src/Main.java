import java.io.*;
import java.util.Locale;

/**
 * Main entry point for GigMatch Pro platform.
 */
public class Main {

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);

        if (args.length != 2) {
            System.err.println("Usage: java Main <input_file> <output_file>");
            return;
        }

        String inputPath = args[0];
        String outputPath = args[1];

        Platform platform = new Platform();

        try (BufferedReader reader = new BufferedReader(new FileReader(inputPath));
             BufferedWriter writer = new BufferedWriter(new FileWriter(outputPath))) {

            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                String response = handleCommand(line, platform);
                writer.write(response);
                writer.newLine();
            }

        } catch (IOException ioe) {
            System.err.println("Error: " + ioe.getMessage());
        }
    }

    private static String handleCommand(String commandLine, Platform platform) {
        String[] parts = commandLine.split("\\s+");
        String op = parts[0];

        switch (op) {
            case "register_customer":
                return platform.customerRegistration(parts[1]);

            case "register_freelancer":
                return platform.freelancerRegistration(
                        parts[1],
                        parts[2],
                        Integer.parseInt(parts[3]),
                        Integer.parseInt(parts[4]),
                        Integer.parseInt(parts[5]),
                        Integer.parseInt(parts[6]),
                        Integer.parseInt(parts[7]),
                        Integer.parseInt(parts[8])
                );

            case "employ_freelancer":
                return platform.employFreelancerForCustomer(parts[1], parts[2]);

            case "complete_and_rate":
                return platform.FinishAndRate(parts[1], Integer.parseInt(parts[2]));

            case "cancel_by_customer":
                return platform.cancelByCustomer(parts[1], parts[2]);

            case "cancel_by_freelancer":
                return platform.cancelByFreelancer(parts[1]);

            case "blacklist":
                return platform.blackList(parts[1], parts[2]);

            case "unblacklist":
                return platform.unblacklist(parts[1], parts[2]);

            case "query_freelancer":
                return platform.queryFreelancer(parts[1]);

            case "query_customer":
                return platform.queryCustomer(parts[1]);

            case "change_service":
                return platform.changeService(parts[1], parts[2], Integer.parseInt(parts[3]));

            case "request_job":
                return platform.requestJob(parts[1], parts[2], Integer.parseInt(parts[3]));

            case "simulate_month":
                return platform.simulateMonth();

            case "update_skill":
                return platform.updateSkill(
                        parts[1],
                        Integer.parseInt(parts[2]),
                        Integer.parseInt(parts[3]),
                        Integer.parseInt(parts[4]),
                        Integer.parseInt(parts[5]),
                        Integer.parseInt(parts[6])
                );

            default:
                // Not expected by testcases, but return empty line to avoid null.
                return "";
        }
    }
}
