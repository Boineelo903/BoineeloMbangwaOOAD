package banking.session;

import banking.model.Customer;

public class AppSession {
    private static Customer currentCustomer;

    public static Customer getCurrentCustomer() {
        return currentCustomer;
    }

    public static void setCurrentCustomer(Customer customer) {
        currentCustomer = customer;
    }

    public static void clear() {
        currentCustomer = null;
    }
}
