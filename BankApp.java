import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

class Transaction {
    String time, type;
    double amount, balanceAfter;

    Transaction(String time, String type, double amount, double balanceAfter) {
        this.time = time;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
    }
}

class Account {
    String accNo, name;
    double balance;
    List<Transaction> history = new ArrayList<>();
    static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    Account(String accNo, String name, double balance) {
        this.accNo = accNo;
        this.name = name;
        this.balance = balance;
    }

    void deposit(double amt) {
        if (amt <= 0) throw new IllegalArgumentException("Amount must be positive.");
        balance += amt;
        log("DEPOSIT", amt);
    }

    void withdraw(double amt) {
        if (amt <= 0) throw new IllegalArgumentException("Amount must be positive.");
        if (amt > balance) throw new IllegalStateException("Insufficient balance. Available: " + balance);
        balance -= amt;
        log("WITHDRAW", amt);
    }

    private void log(String type, double amt) {
        history.add(new Transaction(LocalDateTime.now().format(FMT), type, amt, balance));
    }

    void printHistory() {
        System.out.println("\nHistory for " + accNo + " (" + name + ")");
        System.out.printf("%-20s %-10s %12s %14s%n", "Time", "Type", "Amount", "Balance After");
        System.out.println("-------------------------------------------------------------");
        if (history.isEmpty()) System.out.println("No transactions yet.");
        for (Transaction t : history)
            System.out.printf("%-20s %-10s %12.2f %14.2f%n", t.time, t.type, t.amount, t.balanceAfter);
        System.out.printf("Current balance: %.2f%n", balance);
    }
}

class Bank {
    static final String FILE = "bank_data.txt";
    Map<String, Account> accounts = new LinkedHashMap<>();

    Bank() { load(); }

    // File format:
    // ACC|accNo|name|balance
    // TXN|accNo|time|type|amount|balanceAfter
    void save() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE))) {
            for (Account a : accounts.values()) {
                pw.println("ACC|" + a.accNo + "|" + a.name + "|" + a.balance);
                for (Transaction t : a.history)
                    pw.println("TXN|" + a.accNo + "|" + t.time + "|" + t.type + "|" + t.amount + "|" + t.balanceAfter);
            }
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }

    void load() {
        File f = new File(FILE);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p[0].equals("ACC")) {
                    accounts.put(p[1], new Account(p[1], p[2], Double.parseDouble(p[3])));
                } else if (p[0].equals("TXN")) {
                    Account a = accounts.get(p[1]);
                    if (a != null)
                        a.history.add(new Transaction(p[2], p[3], Double.parseDouble(p[4]), Double.parseDouble(p[5])));
                }
            }
        } catch (Exception e) {
            System.out.println("Could not read data file: " + e.getMessage());
        }
    }

    Account find(String accNo) {
        Account a = accounts.get(accNo);
        if (a == null) throw new NoSuchElementException("Account not found.");
        return a;
    }
}

public class BankApp {
    public static void main(String[] args) {
        Bank bank = new Bank();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== BANK MENU ===");
            System.out.println("1. Create account");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Check balance");
            System.out.println("5. Balance history");
            System.out.println("6. Exit");
            System.out.print("Choice: ");
            String choice = sc.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        System.out.print("Account no: ");
                        String no = sc.nextLine().trim();
                        if (bank.accounts.containsKey(no)) throw new IllegalStateException("Account already exists.");
                        System.out.print("Name: ");
                        String name = sc.nextLine().trim();
                        System.out.print("Opening deposit: ");
                        double open = Double.parseDouble(sc.nextLine());
                        Account a = new Account(no, name, 0);
                        a.deposit(open);
                        bank.accounts.put(no, a);
                        System.out.println("Account created.");
                        break;
                    case "2":
                        System.out.print("Account no: ");
                        Account d = bank.find(sc.nextLine().trim());
                        System.out.print("Amount: ");
                        d.deposit(Double.parseDouble(sc.nextLine()));
                        System.out.println("Deposited. Balance: " + d.balance);
                        break;
                    case "3":
                        System.out.print("Account no: ");
                        Account w = bank.find(sc.nextLine().trim());
                        System.out.print("Amount: ");
                        w.withdraw(Double.parseDouble(sc.nextLine()));
                        System.out.println("Withdrawn. Balance: " + w.balance);
                        break;
                    case "4":
                        System.out.print("Account no: ");
                        System.out.println("Balance: " + bank.find(sc.nextLine().trim()).balance);
                        break;
                    case "5":
                        System.out.print("Account no: ");
                        bank.find(sc.nextLine().trim()).printHistory();
                        break;
                    case "6":
                        bank.save();
                        System.out.println("Saved. Goodbye!");
                        return;
                    default:
                        System.out.println("Invalid choice.");
                }
                bank.save(); // persist after every operation
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
