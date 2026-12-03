package banking.model;

public class InvestmentAccount extends Account implements InterestBearing {
    private static final double RATE = 0.065;

    public InvestmentAccount(int id, int customerId, String accountNumber, double balance) {
        super(id, customerId, accountNumber, "INVESTMENT", balance);
    }

    @Override
    public void withdraw(double amount) {
        if (amount <= 0 || amount > balance) {
            throw new IllegalArgumentException("Insufficient investment funds.");
        }
        balance -= amount;
    }

    @Override
    public double getInterestRate() { return RATE; }

    @Override
    public double calculateProjectedInterest() { return balance * RATE; }
}
