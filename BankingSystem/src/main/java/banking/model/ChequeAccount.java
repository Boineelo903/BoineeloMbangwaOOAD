package banking.model;

public class ChequeAccount extends Account {
    private static final double OVERDRAFT_LIMIT = 500.0;

    public ChequeAccount(int id, int customerId, String accountNumber, double balance) {
        super(id, customerId, accountNumber, "CHEQUE", balance);
    }

    @Override
    public void withdraw(double amount) {
        if (amount <= 0 || balance - amount < -OVERDRAFT_LIMIT) {
            throw new IllegalArgumentException("Withdrawal exceeds cheque overdraft limit ($" + OVERDRAFT_LIMIT + ").");
        }
        balance -= amount;
    }
}
