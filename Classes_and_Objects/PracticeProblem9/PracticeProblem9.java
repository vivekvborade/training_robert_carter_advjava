// Create a BankAccount class with deposit and withdraw that rejects negative amounts.
package Classes_and_Objects.PracticeProblem9;

public class PracticeProblem9 {
    public static void main(String[] args) {
        BankAccount account = new BankAccount();
        account.deposit(100);
        account.withdraw(30);
        account.deposit(-10);
        account.withdraw(-20);
        account.printBalance();
    }
}

class BankAccount {
    private double balance;

    void deposit(double amount) {
        if (amount < 0) {
            System.out.println("Cannot deposit a negative amount.");
        } else {
            balance += amount;
        }
    }

    void withdraw(double amount) {
        if (amount < 0) {
            System.out.println("Cannot withdraw a negative amount.");
        } else {
            balance -= amount;
        }
    }

    void printBalance() {
        System.out.println("Balance: " + balance);
    }
}
