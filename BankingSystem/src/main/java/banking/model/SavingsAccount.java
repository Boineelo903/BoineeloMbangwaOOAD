package banking.model;

public class SavingsAccount extends Account implements InterestBearing {
    private static final double MIN_BALANCE = 100.0;
    private static final double RATE = 0.035;

    public SavingsAccount(int id, int customerId, String accountNumber, double balance) {
        super(id, customerId, accountNumber, "SAVINGS", balance);
    }

    @Override
    public void withdraw(double amount) {
        if (amount <= 0 || balance - amount < MIN_BALANCE) {
            throw new IllegalArgumentException("Withdrawal violates savings minimum balance ($" + MIN_BALANCE + ").");
        }
        balance -= amount;
    }

    @Override
    public double getInterestRate() { return RATE; }

    @Override
    public double calculateProjectedInterest() { return balance * RATE; }
}
