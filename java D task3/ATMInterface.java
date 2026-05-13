import java.util.*;

public class ATMInterface {
    // Simple demo accounts (in-memory)
    private static final Map<String, Account> ACCOUNTS = new HashMap<>();

    static {
        // userId -> Account
        ACCOUNTS.put("1001", new Account("1001", "1234", 5000));
        ACCOUNTS.put("1002", new Account("1002", "4321", 2500));
        ACCOUNTS.put("1003", new Account("1003", "0000", 10000));
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("===== ATM INTERFACE (Console) =====");

        while (true) {
            System.out.print("Enter User ID: ");
            String userId = sc.nextLine().trim();

            System.out.print("Enter PIN: ");
            String pin = sc.nextLine().trim();

            Account account = ACCOUNTS.get(userId);
            if (account == null || !account.authenticate(pin)) {
                System.out.println("Authentication failed. Invalid user id or pin.\n");
                continue;
            }

            System.out.println("Authentication successful. Welcome, " + userId + "!\n");

            boolean sessionActive = true;
            while (sessionActive) {
                System.out.println("Operations:");
                System.out.println("1. Transactions History");
                System.out.println("2. Withdraw");
                System.out.println("3. Deposit");
                System.out.println("4. Transfer");
                System.out.println("5. Quit");
                System.out.print("Choose an option (1-5): ");

                String choice = sc.nextLine().trim();
                switch (choice) {
                    case "1" -> {
                        System.out.println("--- Transaction History ---");
                        List<Transaction> txs = account.getHistory();
                        if (txs.isEmpty()) {
                            System.out.println("No transactions yet.");
                        } else {
                            for (Transaction t : txs) {
                                System.out.println(t);
                            }
                        }
                        System.out.println();
                    }
                    case "2" -> {
                        System.out.print("Enter amount to withdraw: ");
                        String amtStr = sc.nextLine().trim();
                        if (!isPositiveNumber(amtStr)) {
                            System.out.println("Invalid amount. Must be a positive number.\n");
                            break;
                        }
                        long amount = Long.parseLong(amtStr);

                        boolean ok = account.withdraw(amount);
                        if (ok) {
                            System.out.println("Withdrawal successful. Current balance: " + account.getBalance() + "\n");
                        } else {
                            System.out.println("Withdrawal failed. Insufficient balance.\n");
                        }
                    }
                    case "3" -> {
                        System.out.print("Enter amount to deposit: ");
                        String amtStr = sc.nextLine().trim();
                        if (!isPositiveNumber(amtStr)) {
                            System.out.println("Invalid amount. Must be a positive number.\n");
                            break;
                        }
                        long amount = Long.parseLong(amtStr);

                        account.deposit(amount);
                        System.out.println("Deposit successful. Current balance: " + account.getBalance() + "\n");
                    }
                    case "4" -> {
                        System.out.print("Enter recipient User ID: ");
                        String toId = sc.nextLine().trim();
                        Account recipient = ACCOUNTS.get(toId);
                        if (recipient == null) {
                            System.out.println("Transfer failed. Recipient user id not found.\n");
                            break;
                        }

                        System.out.print("Enter amount to transfer: ");
                        String amtStr = sc.nextLine().trim();
                        if (!isPositiveNumber(amtStr)) {
                            System.out.println("Invalid amount. Must be a positive number.\n");
                            break;
                        }
                        long amount = Long.parseLong(amtStr);

                        boolean ok = account.transferTo(recipient, amount);
                        if (ok) {
                            System.out.println("Transfer successful.");
                            System.out.println("Your balance: " + account.getBalance());
                            System.out.println("Recipient balance: " + recipient.getBalance() + "\n");
                        } else {
                            System.out.println("Transfer failed. Insufficient balance.\n");
                        }
                    }
                    case "5" -> {
                        System.out.println("Session ended. Thank you!\n");
                        sessionActive = false;
                    }
                    default -> System.out.println("Invalid option. Please choose 1-5.\n");
                }
            }
        }
    }

    private static boolean isPositiveNumber(String s) {
        if (s == null || s.isBlank()) return false;
        try {
            long v = Long.parseLong(s);
            return v > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}

class Account {
    private final String userId;
    private final String pin;
    private long balance;
    private final List<Transaction> history = new ArrayList<>();

    public Account(String userId, String pin, long initialBalance) {
        this.userId = userId;
        this.pin = pin;
        this.balance = Math.max(0, initialBalance);
    }

    public boolean authenticate(String pin) {
        return this.pin.equals(pin);
    }

    public long getBalance() {
        return balance;
    }

    public List<Transaction> getHistory() {
        return Collections.unmodifiableList(history);
    }

    public boolean withdraw(long amount) {
        if (amount <= 0) return false;
        if (balance < amount) return false;

        balance -= amount;
        history.add(Transaction.withdraw(userId, amount, balance));
        return true;
    }

    public void deposit(long amount) {
        if (amount <= 0) return;
        balance += amount;
        history.add(Transaction.deposit(userId, amount, balance));
    }

    public boolean transferTo(Account recipient, long amount) {
        if (recipient == null || amount <= 0) return false;
        if (balance < amount) return false;

        balance -= amount;
        history.add(Transaction.transferOut(userId, recipient.userId, amount, balance));

        recipient.balance += amount;
        recipient.history.add(Transaction.transferIn(userId, recipient.userId, amount, recipient.balance));

        return true;
    }
}

class Transaction {
    private final Date time;
    private final String type;
    private final String details;
    private final long resultingBalance;

    private Transaction(String type, String details, long resultingBalance) {
        this.time = new Date();
        this.type = type;
        this.details = details;
        this.resultingBalance = resultingBalance;
    }

    public static Transaction withdraw(String userId, long amount, long resultingBalance) {
        return new Transaction("WITHDRAW", "User " + userId + " withdrew " + amount, resultingBalance);
    }

    public static Transaction deposit(String userId, long amount, long resultingBalance) {
        return new Transaction("DEPOSIT", "User " + userId + " deposited " + amount, resultingBalance);
    }

    public static Transaction transferOut(String fromId, String toId, long amount, long resultingBalance) {
        return new Transaction("TRANSFER_OUT", "User " + fromId + " sent " + amount + " to " + toId, resultingBalance);
    }

    public static Transaction transferIn(String fromId, String toId, long amount, long resultingBalance) {
        return new Transaction("TRANSFER_IN", "User " + toId + " received " + amount + " from " + fromId, resultingBalance);
    }

    @Override
    public String toString() {
        return String.format("%1$tF %1$tT | %2$s | %3$s | Balance: %4$d",
                time, type, details, resultingBalance);
    }
}

