import java.io.*;
import java.util.*;

// ─── Custom Exception Classes ───────────────────────────────────────────────

class InsufficientFundsException extends Exception {
    public InsufficientFundsException(String msg) { super(msg); }
}

class InvalidAmountException extends Exception {
    public InvalidAmountException(String msg) { super(msg); }
}

class InvalidCIDException extends Exception {
    public InvalidCIDException(String msg) { super(msg); }
}

class MinimumBalanceException extends Exception {
    public MinimumBalanceException(String msg) { super(msg); }
}

// ─── Customer Class ──────────────────────────────────────────────────────────

class Customer {
    int cid;
    String cname;
    double amount;

    Customer(int cid, String cname, double amount) {
        this.cid    = cid;
        this.cname  = cname;
        this.amount = amount;
    }

    // Serialize to one line: "cid,cname,amount"
    public String toFileString() {
        return cid + "," + cname + "," + amount;
    }

    // Deserialize from one line
    public static Customer fromFileString(String line) {
        String[] parts = line.split(",");
        return new Customer(
            Integer.parseInt(parts[0].trim()),
            parts[1].trim(),
            Double.parseDouble(parts[2].trim())
        );
    }

    public void display() {
        System.out.printf("| %-4d | %-15s | Rs. %10.2f |%n", cid, cname, amount);
    }
}

// ─── File Utility Methods ─────────────────────────────────────────────────────

class BankFileUtil {

    static final String FILE_NAME = "customers.txt";

    // Read all customers from file
    static List<Customer> readAll() {
        List<Customer> list = new ArrayList<>();
        File f = new File(FILE_NAME);
        if (!f.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty())
                    list.add(Customer.fromFileString(line));
            }
        } catch (IOException e) {
            System.out.println("File read error: " + e.getMessage());
        }
        return list;
    }

    // Write all customers back to file
    static void writeAll(List<Customer> list) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME, false))) {
            for (Customer c : list) {
                bw.write(c.toFileString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("File write error: " + e.getMessage());
        }
    }

    // Append a single customer (used at account creation)
    static void append(Customer c) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
            bw.write(c.toFileString());
            bw.newLine();
        } catch (IOException e) {
            System.out.println("File write error: " + e.getMessage());
        }
    }

    // Find customer by cid; returns null if not found
    static Customer findById(int cid) {
        for (Customer c : readAll())
            if (c.cid == cid) return c;
        return null;
    }

    // Check if cid already exists
    static boolean cidExists(int cid) {
        return findById(cid) != null;
    }
}

// ─── Main Banking Application ─────────────────────────────────────────────────

public class BankingSystem {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("\n========================================");
        System.out.println("   WELCOME TO JAVA BANKING SYSTEM");
        System.out.println("========================================");

        int choice;
        do {
            printMenu();
            choice = getInt("Enter choice: ");
            switch (choice) {
                case 1 -> createAccount();
                case 2 -> deposit();
                case 3 -> withdraw();
                case 4 -> displayAll();
                case 5 -> System.out.println("Thank you for using Banking System. Goodbye!");
                default -> System.out.println("Invalid choice. Please try again.");
            }
        } while (choice != 5);
    }

    // ── Menu ──────────────────────────────────────────────────────────────────

    static void printMenu() {
        System.out.println("\n+-------- MENU --------+");
        System.out.println("| 1. Create Account    |");
        System.out.println("| 2. Deposit Amount    |");
        System.out.println("| 3. Withdraw Amount   |");
        System.out.println("| 4. Display All       |");
        System.out.println("| 5. Exit              |");
        System.out.println("+----------------------+");
    }

    // ── Create Account ────────────────────────────────────────────────────────

    static void createAccount() {
        System.out.println("\n--- Create New Account ---");
        try {
            int cid = getInt("Enter Customer ID (1-20): ");
            // Validate CID range
            if (cid < 1 || cid > 20)
                throw new InvalidCIDException(
                    "CID must be between 1 and 20. Given: " + cid);

            // Check duplicate
            if (BankFileUtil.cidExists(cid))
                throw new InvalidCIDException(
                    "Account with CID " + cid + " already exists.");

            System.out.print("Enter Customer Name   : ");
            String cname = sc.next();

            double amount = getDouble("Enter Initial Deposit: Rs. ");

            // Validate amount is positive
            if (amount < 0)
                throw new InvalidAmountException(
                    "Amount cannot be negative. Given: " + amount);

            // Validate minimum balance
            if (amount < 1000)
                throw new MinimumBalanceException(
                    "Minimum opening balance is Rs. 1000. Given: Rs. " + amount);

            Customer c = new Customer(cid, cname, amount);
            BankFileUtil.append(c);
            System.out.println("\nAccount created successfully!");
            c.display();

        } catch (InvalidCIDException | InvalidAmountException | MinimumBalanceException e) {
            System.out.println("[Error] " + e.getMessage());
        }
    }

    // ── Deposit ───────────────────────────────────────────────────────────────

    static void deposit() {
        System.out.println("\n--- Deposit Amount ---");
        try {
            int cid = getInt("Enter Customer ID: ");
            Customer c = BankFileUtil.findById(cid);
            if (c == null) {
                System.out.println("[Error] No account found with CID " + cid);
                return;
            }

            double dep = getDouble("Enter Deposit Amount: Rs. ");
            if (dep <= 0)
                throw new InvalidAmountException(
                    "Deposit amount must be positive. Given: Rs. " + dep);

            c.amount += dep;

            List<Customer> list = BankFileUtil.readAll();
            list.replaceAll(x -> x.cid == cid ? c : x);
            BankFileUtil.writeAll(list);

            System.out.printf("Deposit successful! New balance: Rs. %.2f%n", c.amount);

        } catch (InvalidAmountException e) {
            System.out.println("[Error] " + e.getMessage());
        }
    }

    // ── Withdraw ──────────────────────────────────────────────────────────────

    static void withdraw() {
        System.out.println("\n--- Withdraw Amount ---");
        try {
            int cid = getInt("Enter Customer ID: ");
            Customer c = BankFileUtil.findById(cid);
            if (c == null) {
                System.out.println("[Error] No account found with CID " + cid);
                return;
            }

            double wth = getDouble("Enter Withdrawal Amount: Rs. ");
            if (wth <= 0)
                throw new InvalidAmountException(
                    "Withdrawal amount must be positive. Given: Rs. " + wth);

            if (wth > c.amount)
                throw new InsufficientFundsException(
                    String.format("Insufficient funds! Available: Rs. %.2f, Requested: Rs. %.2f",
                                  c.amount, wth));

            c.amount -= wth;

            List<Customer> list = BankFileUtil.readAll();
            list.replaceAll(x -> x.cid == cid ? c : x);
            BankFileUtil.writeAll(list);

            System.out.printf("Withdrawal successful! Remaining balance: Rs. %.2f%n", c.amount);

        } catch (InvalidAmountException | InsufficientFundsException e) {
            System.out.println("[Error] " + e.getMessage());
        }
    }

    // ── Display All ───────────────────────────────────────────────────────────

    static void displayAll() {
        System.out.println("\n--- All Customer Records ---");
        List<Customer> list = BankFileUtil.readAll();
        if (list.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        System.out.println("+------+-----------------+--------------+");
        System.out.println("| CID  | Name            | Balance      |");
        System.out.println("+------+-----------------+--------------+");
        for (Customer c : list) c.display();
        System.out.println("+------+-----------------+--------------+");
    }

    // ── Input Helpers ─────────────────────────────────────────────────────────

    static int getInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return Integer.parseInt(sc.next()); }
            catch (NumberFormatException e) { System.out.println("Please enter a valid integer."); }
        }
    }

    static double getDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return Double.parseDouble(sc.next()); }
            catch (NumberFormatException e) { System.out.println("Please enter a valid number."); }
        }
    }
}