class InsufficientBalanceException extends Exception {

    InsufficientBalanceException(String message) {
        super(message);
    }
}

class BankAccount {

    int acno;
    String Aname;
    double balance;

    BankAccount(int acno, String Aname, double balance) {
        this.acno = acno;
        this.Aname = Aname;
        this.balance = balance;
    }

    void deposit(double amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException(
                "Invalid deposit amount");
        }

        balance = balance + amount;
        System.out.println("Deposit successful: " + amount);
    }

    void withdraw(double amount)
            throws InsufficientBalanceException {

        if (amount <= 0) {
            throw new IllegalArgumentException(
                "Invalid withdrawal amount");
        }

        if (amount > balance) {
            throw new InsufficientBalanceException(
                "Insufficient balance");
        }

        balance = balance - amount;
        System.out.println("Withdrawal successful: " + amount);
    }

    void displayDetails() {
        System.out.println("Account Number: " + acno);
        System.out.println("Account Holder: " + Aname);
        System.out.println("Current Balance: " + balance);
    }
}

class Main {
    public static void main(String[] args) {

        BankAccount b1 = new BankAccount(101, "Rahul", 5000);

        try {
            b1.deposit(2000);
            b1.withdraw(3000);
        }
        catch (InsufficientBalanceException |
               IllegalArgumentException e) {
            System.out.println("Exception: " + e.getMessage());
        }

        try {
            b1.withdraw(6000);
        }
        catch (InsufficientBalanceException |
               IllegalArgumentException e) {
            System.out.println("Exception: " + e.getMessage());
        }

        try {
            b1.deposit(-500);
        }
        catch (IllegalArgumentException e) {
            System.out.println("Exception: " + e.getMessage());
        }
        finally {
            System.out.println("\n----- ACCOUNT DETAILS -----");
            b1.displayDetails();

            System.out.println("\nTransaction Processing Completed");
        }
    }
}