import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class LifeLink {
    // Data containers
    static List<Donor> donors = new ArrayList<>();
    static List<Patient> patients = new ArrayList<>();
    static List<BloodBank> banks = new ArrayList<>();
    static List<Request> requests = new ArrayList<>();

    // Counters for IDs
    static int donorCounter = 0;
    static int patientCounter = 0;
    static int bankCounter = 0;
    static int requestCounter = 0;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        mainMenu(sc);
        sc.close();
    }

    // ---------------------------
    // MAIN MENU
    // ---------------------------
    static void mainMenu(Scanner sc) {
        while (true) {
            System.out.println("\n=^=^=^=^=^= LifeLink Blood Portal =^=^=^=^=^=");
            System.out.println("---------------------------------------------");
            System.out.println("[1] Register");
            System.out.println("[2] Login");
            System.out.println("[3] Guideline");
            System.out.println("[4] Exit");
            System.out.print("Choice: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1": register(sc); break;
                case "2":
                    if (donors.isEmpty() && patients.isEmpty() && banks.isEmpty()) {
                        System.out.println("! No accounts registered yet. Please register first.");
                    } else login(sc);
                    break;
                case "3": showGuideline(); break;
                case "4": System.out.println("<< Thank you for using LifeLink. Goodbye. >>"); return;
                default: System.out.println("! Invalid choice. Enter 1, 2, 3, or 4.");
            }
        }
    }

    // ---------------------------
    // REGISTRATION
    // ---------------------------
    static void register(Scanner sc) {
        System.out.println("\n---- Registration ----");
        String typeChoice;
        while (true) {
            System.out.println("- Account type -");
            System.out.println("[1] Donor");
            System.out.println("[2] Patient");
            System.out.println("[3] Blood Bank");
            System.out.print("Select 1-3: ");
            typeChoice = sc.nextLine().trim();
            if (!typeChoice.matches("[1-3]")) System.out.println("! Invalid choice. Try again.");
            else break;
        }

        String name = "";
        int age = 0;
        float weight = 0;
        String bloodGroup = "";

        if (typeChoice.equals("1") || typeChoice.equals("2")) { // Donor or Patient
            while (true) {
                System.out.print("Full name: ");
                name = sc.nextLine().trim();
                if (name.isEmpty()) System.out.println("! Name cannot be empty.");
                else if (!name.matches("[a-zA-Z ]+")) System.out.println("! Name must contain only letters and spaces.");
                else break;
            }

            age = readInt(sc, "Age (years): ");
            if (typeChoice.equals("1") && age < 18) { System.out.println("! Donor must be at least 18. Registration cancelled."); return; }

            while (true) {
                System.out.print("Blood group (A+, O-, B+, AB-, etc.): ");
                bloodGroup = sc.nextLine().trim().toUpperCase();
                if (!validBloodGroup(bloodGroup)) System.out.println("! Invalid blood group.");
                else break;
            }
        } else { // Blood Bank
            while (true) {
                System.out.print("Blood bank name: ");
                name = sc.nextLine().trim();
                if (name.isEmpty()) System.out.println("! Name cannot be empty.");
                else break;
            }
        }

        System.out.print("Address: ");
        String address = sc.nextLine().trim();

        String phone;
        while (true) {
            System.out.print("Phone number: ");
            phone = sc.nextLine().trim();
            if (!phone.matches("\\d{7,15}")) System.out.println("! Phone must be 7–15 digits.");
            else break;
        }

        String emergency;
        while (true) {
            System.out.print("Emergency contact: ");
            emergency = sc.nextLine().trim();
            if (!emergency.matches("\\d{7,15}")) System.out.println("! Emergency contact must be 7–15 digits.");
            else break;
        }

        // password check (at least 6 characters)
        String password;
        while (true) {
            System.out.print("Create a password (min 6 letters/digits): ");
            password = sc.nextLine();
            if (password.length() < 6) {
                System.out.println("! Password must be at least 6 characters.");
            } else break;
        }

        switch (typeChoice) {
            case "1": // Donor
                weight = readFloat(sc, "Weight (kg): ");
                if (weight < 50) { System.out.println("! Donor must weigh at least 50kg. Registration cancelled."); return; }
                donorCounter++;
                String did = String.format("BD%03d", donorCounter);
                donors.add(new Donor(did, name, password, bloodGroup, address, phone, emergency, age, weight));
                System.out.println("! Registered as Donor. Your ID: " + did);
                break;
            case "2": // Patient
                patientCounter++;
                String pid = String.format("P%03d", patientCounter);
                patients.add(new Patient(pid, name, password, bloodGroup, address, phone, emergency, age));
                System.out.println("! Registered as Patient. Your ID: " + pid);
                break;
            case "3": // Blood Bank
                bankCounter++;
                String bbid = String.format("BB%03d", bankCounter);
                banks.add(new BloodBank(bbid, name, password, address, phone, emergency));
                System.out.println("! Registered as Blood Bank. Your ID: " + bbid);
                break;
        }
    }

    // ---------------------------
    // LOGIN
    // ---------------------------
    static void login(Scanner sc) {
        System.out.println("\n---- Login ----");
        System.out.print("LifeLink ID: ");
        String id = sc.nextLine().trim().toUpperCase();
        System.out.print("Password: ");
        String pass = sc.nextLine();

        for (Donor d : donors)
            if (d.id.equalsIgnoreCase(id) && d.password.equals(pass)) { System.out.println(">> Donor login successful: " + d.id); donorMenu(sc, d); return; }
        for (Patient p : patients)
            if (p.id.equalsIgnoreCase(id) && p.password.equals(pass)) { System.out.println(">> Patient login successful: " + p.id); patientMenu(sc, p); return; }
        for (BloodBank b : banks)
            if (b.id.equalsIgnoreCase(id) && b.password.equals(pass)) { System.out.println(">> Blood Bank login successful: " + b.id); bankMenu(sc, b); return; }
        System.out.println("! Login failed. Wrong ID/Password.");
    }

    // ---------------------------
    // DONOR MENU
    // ---------------------------
    static void donorMenu(Scanner sc, Donor d) {
        while (true) {
            System.out.println("\n---- Donor Panel (" + d.id + ") ----");
            System.out.println("[1] Donate blood");
            System.out.println("[2] Cancel donation");
            System.out.println("[3] View profile");
            System.out.println("[4] Logout");
            System.out.print("Choice: ");
            String c = sc.nextLine().trim();
            switch (c) {
                case "1": donateFlow(sc, d); break;
                case "2": cancelDonation(sc, d); break;
                case "3": showDonorProfile(d); break;
                case "4": return;
                default: System.out.println("! Invalid input. Use 1–4.");
            }
        }
    }

    static void donateFlow(Scanner sc, Donor d) {
        if (d.weight < 50) { System.out.println("! Not eligible. Minimum weight is 50kg."); return; }

        if (d.available) {
            System.out.println("! You have already donated recently.\n Please wait 30 days before donating again.");
            return;
        }

        int days = readInt(sc, "How many days since your last donation: ");
        if (days < 30) {
            System.out.println("! You must wait " + (30 - days) + " more day(s).");
            return;
        }

        System.out.print("Are you sure you can donate now? (yes/no): ");
        String sure = sc.nextLine().trim().toLowerCase();
        if (!sure.equals("yes")) {
            System.out.println("Donation cancelled by donor. Thank you — stay healthy!");
            return;
        }

        System.out.print("Any health complication right now you are facing? (yes/no): ");
        String health = sc.nextLine().trim().toLowerCase();
        if (health.equals("yes")) {
            System.out.println("! You are not eligible to donate right now due to health complications.\n Please consult a health professional and try later.");
            return;
        }

        d.available = true;
        d.daysSinceLastDonation = 0;
        System.out.println("\n<><><><><><><><><><><><><><><><>");
        System.out.println("   Thank you, " + d.name + "!");
        System.out.println("   You are eligible and in good health. \n Your donation can link a life to this world.");
        System.out.println("   LifeLink will contact you soon.");
        System.out.println("<><><><><><><><><><><><><><><><>\n");
    }

    static void cancelDonation(Scanner sc, Donor d) {
        System.out.print("Reason for cancelling donation: ");
        String reason = sc.nextLine().trim();
        d.available = false;
        d.daysSinceLastDonation = 999;
        System.out.println("Donation cancelled. Thank you! Hope to see you next time.");
    }

    static void showDonorProfile(Donor d) {
        System.out.println("ID: " + d.id + " | Name: " + d.name + " | Age: " + d.age + " | Weight: " + d.weight);
        System.out.println("Blood: " + d.bloodGroup + " | Available: " + (d.available ? "Yes" : "No"));
    }

    // ---------------------------
    // PATIENT MENU
    // ---------------------------
    static void patientMenu(Scanner sc, Patient p) {
        while (true) {
            System.out.println("\n---- Patient Panel (" + p.id + ") ----");
            System.out.println("[1] Search blood");
            System.out.println("[2] Request blood");
            System.out.println("[3] View profile");
            System.out.println("[4] View my requests");
            System.out.println("[5] Logout");
            System.out.print("Choice: ");
            String c = sc.nextLine().trim();
            switch (c) {
                case "1": searchBlood(sc, p); break;
                case "2": requestBlood(sc, p); break;
                case "3": showPatientProfile(p); break;
                case "4": showPatientRequests(p); break;
                case "5": return;
                default: System.out.println("! Invalid input. Use 1–5.");
            }
        }
    }

    static void searchBlood(Scanner sc, Patient p) {
        System.out.print("Enter blood group: ");
        String bg = sc.nextLine().trim().toUpperCase();
        if (!validBloodGroup(bg)) { System.out.println("! Invalid input."); return; }

        List<Donor> availableDonors = new ArrayList<>();
        for (Donor d : donors) if (d.available && d.bloodGroup.equalsIgnoreCase(bg)) availableDonors.add(d);

        if (availableDonors.isEmpty()) { System.out.println("! No donors available for " + bg); return; }

        System.out.println("Available donors:");
        for (Donor d : availableDonors) System.out.println(d.id + " - " + d.name + " - " + d.phone);

        System.out.print("Do you want to reserve one of these? (yes/no): ");
        String reserve = sc.nextLine().trim().toLowerCase();
        if (reserve.equals("yes")) {
            System.out.print("Enter donor ID to reserve: ");
            String did = sc.nextLine().trim().toUpperCase();
            Donor selected = null;
            for (Donor d : availableDonors) if (d.id.equalsIgnoreCase(did)) selected = d;
            if (selected != null) {
                selected.available = false;
                selected.daysSinceLastDonation = 0;
                System.out.println("Blood reserved from donor " + selected.name + " (ID: " + selected.id + ")");

                for (Request r : requests) {
                    if (r.patientId.equals(p.id) && r.bloodGroup.equalsIgnoreCase(bg) && r.donorId == null) {
                        r.donorId = selected.id;
                        break;
                    }
                }
            } else System.out.println("! Invalid donor ID.");
        }
    }

    static void requestBlood(Scanner sc, Patient p) {
        System.out.print("Enter needed blood group: ");
        String bg = sc.nextLine().trim().toUpperCase();
        if (!validBloodGroup(bg)) { System.out.println("! Invalid input."); return; }

        requestCounter++;
        requests.add(new Request("R" + String.format("%03d", requestCounter), p.id, p.name, bg, p.phone, null));
        System.out.println("Request recorded. Blood Bank will process it when available.");
    }

    static void showPatientProfile(Patient p) {
        System.out.println("ID: " + p.id + " | Name: " + p.name + " | Age: " + p.age + " | Blood: " + p.bloodGroup);
    }

    static void showPatientRequests(Patient p) {
        boolean found = false;
        for (Request r : requests) {
            if (r.patientId.equals(p.id)) {
                found = true;
                if (r.donorId == null) {
                    System.out.println(r.requestId + " | Blood Needed: " + r.bloodGroup + " | Status: Pending approval");
                } else {
                    System.out.println(r.requestId + " | Blood Needed: " + r.bloodGroup + " | Status: " + r.donorId);
                }
            }
        }
        if (!found) System.out.println("! No requests made.");
    }

    // ---------------------------
    // BLOOD BANK MENU (updated)
    // ---------------------------
    static void bankMenu(Scanner sc, BloodBank b) {
        while (true) {
            System.out.println("\n---- Blood Bank Panel (" + b.id + ") ----");
            System.out.println("[1] View donors");
            System.out.println("[2] View requests");
            System.out.println("[3] Approve a request");
            System.out.println("[4] Search blood in system");
            System.out.println("[5] Logout");
            System.out.print("Choice: ");
            String c = sc.nextLine().trim();
            switch (c) {
                case "1": showAllDonors(); break;
                case "2": showAllRequests(); break;
                case "3": approveRequest(sc); break;
                case "4": searchBloodBank(sc); break;
                case "5": return;
                default: System.out.println("! Invalid input. Use 1–5.");
            }
        }
    }

    static void showAllDonors() {
        if (donors.isEmpty()) {
            System.out.println("! No donors registered.");
            return;
        }
        for (Donor d : donors) {
            String status;
            if (d.available) status = "Yes";
            else if (!d.available && d.daysSinceLastDonation < 30) status = "Booked";
            else status = "Cancelled";
            System.out.println(d.id + " - " + d.name + " - " + d.bloodGroup + " | Available: " + status);
        }
    }

    static void showAllRequests() {
        boolean hasRequest = false;
        for (Request r : requests) {
            if (r.donorId == null || r.donorId.startsWith("Approved") || r.donorId.startsWith("Cancelled")) {
                if (!hasRequest) { System.out.println("Patient Blood Requests:"); hasRequest = true; }
                System.out.println(r.requestId + " - Patient ID: " + r.patientId
                        + " | Name: " + r.patientName
                        + " | Blood Needed: " + r.bloodGroup
                        + " | Patient Phone: " + r.patientPhone
                        + " | Donor ID: " + (r.donorId == null ? "Not assigned" : r.donorId));
            }
        }
        if (!hasRequest) System.out.println("! No requests till now.");
    }

    // ---------------------------
    // BLOOD BANK BLOOD SEARCH
    // ---------------------------
    static void searchBloodBank(Scanner sc) {
        System.out.print("Enter blood group to search: ");
        String bg = sc.nextLine().trim().toUpperCase();
        if (!validBloodGroup(bg)) { System.out.println("! Invalid input."); return; }

        List<Donor> availableDonors = new ArrayList<>();
        for (Donor d : donors) if (d.available && d.bloodGroup.equalsIgnoreCase(bg)) availableDonors.add(d);

        if (availableDonors.isEmpty()) { System.out.println("! No donors available for " + bg); return; }

        System.out.println("Available donors in system:");
        for (Donor d : availableDonors) System.out.println(d.id + " - " + d.name + " - " + d.phone);
    }

    // ---------------------------
    // APPROVE OR CANCEL REQUEST
    // ---------------------------
    static void approveRequest(Scanner sc) {
        if (requests.isEmpty()) { 
            System.out.println("! No patient requests available."); 
            return; 
        }

        System.out.println("Pending patient requests:");
        for (Request r : requests) {
            if (r.donorId == null)
                System.out.println(r.requestId + " | Patient: " + r.patientName + " | Blood Needed: " + r.bloodGroup);
        }

        System.out.print("Enter Request ID to handle: ");
        String rid = sc.nextLine().trim().toUpperCase();
        Request req = null;
        for (Request r : requests) if (r.requestId.equalsIgnoreCase(rid)) req = r;

        if (req == null) { System.out.println("! Invalid request ID."); return; }

        System.out.print("Do you have " + req.bloodGroup + " for " + req.patientName + "? (yes/no, 0 to cancel): ");
        String hasBlood = sc.nextLine().trim().toLowerCase();

        if (hasBlood.equals("yes")) {
            req.donorId = "Approved by Bank"; // mark approved by real-life blood bank
            System.out.println("Request approved for patient " + req.patientName);

            // if the blood exists in system, mark a donor as booked
            for (Donor d : donors) {
                if (d.available && d.bloodGroup.equalsIgnoreCase(req.bloodGroup)) {
                    d.available = false;
                    req.donorId = d.id; // booked from system
                    break;
                }
            }
        } else if (hasBlood.equals("0")) {
            req.donorId = "Cancelled by Bank";
            System.out.println("Request canceled for patient " + req.patientName);
        } else {
            System.out.println("! Invalid input. Enter yes or 0 to cancel.");
        }
    }

    // ---------------------------
    // GUIDELINES
    // ---------------------------
    static void showGuideline() {
        System.out.println("\n---- Blood Donation Guidelines ----");
        System.out.println("1. Donors must be at least 18 years old and weigh 50kg or more.");
        System.out.println("2. Maintain good health before donating.");
        System.out.println("3. Wait at least 30 days between donations.");
        System.out.println("4. Contact emergency services if you experience any side effects.");
        System.out.println("5. All personal info is confidential and only for LifeLink usage.");
    }

    // ---------------------------
    // UTILITIES
    // ---------------------------
    static int readInt(Scanner sc, String msg) {
        int val = 0;
        while (true) {
            System.out.print(msg);
            try { val = Integer.parseInt(sc.nextLine().trim()); break; } 
            catch (Exception e) { System.out.println("! Invalid integer. Try again."); }
        }
        return val;
    }

    static float readFloat(Scanner sc, String msg) {
        float val = 0;
        while (true) {
            System.out.print(msg);
            try { val = Float.parseFloat(sc.nextLine().trim()); break; } 
            catch (Exception e) { System.out.println("! Invalid number. Try again."); }
        }
        return val;
    }

    static boolean validBloodGroup(String bg) {
        return bg.matches("A\\+|A-|B\\+|B-|AB\\+|AB-|O\\+|O-");
    }

    // ---------------------------
    // CLASSES
    // ---------------------------
    static class Donor {
        String id, name, password, bloodGroup, address, phone, emergency;
        int age, daysSinceLastDonation;
        float weight;
        boolean available;
        Donor(String id, String name, String password, String bg, String addr, String ph, String emer, int age, float w) {
            this.id = id; this.name = name; this.password = password; this.bloodGroup = bg; this.address = addr;
            this.phone = ph; this.emergency = emer; this.age = age; this.weight = w; this.available = true; this.daysSinceLastDonation = 999;
        }
    }

    static class Patient {
        String id, name, password, bloodGroup, address, phone, emergency;
        int age;
        Patient(String id, String name, String password, String bg, String addr, String ph, String emer, int age) {
            this.id = id; this.name = name; this.password = password; this.bloodGroup = bg; this.address = addr;
            this.phone = ph; this.emergency = emer; this.age = age;
        }
    }

    static class BloodBank {
        String id, name, password, address, phone, emergency;
        BloodBank(String id, String name, String password, String addr, String ph, String emer) {
            this.id = id; this.name = name; this.password = password; this.address = addr; this.phone = ph; this.emergency = emer;
        }
    }

    static class Request {
        String requestId, patientId, patientName, bloodGroup, patientPhone, donorId;
        Request(String rid, String pid, String pname, String bg, String phone, String did) {
            this.requestId = rid; this.patientId = pid; this.patientName = pname; this.bloodGroup = bg; this.patientPhone = phone; this.donorId = did;
        }
    }
}
