package lab;

public final class CustomerEdit {
    private final String displayName;
    private final String contact;
    private final String customerNumber;

    public CustomerEdit(String displayName, String contact, String customerNumber) {
        this.displayName = displayName;
        this.contact = contact;
        this.customerNumber = customerNumber;
    }

    public String getDisplayName() { return displayName; }
    public String getContact() { return contact; }
    public String getCustomerNumber() { return customerNumber; }
}
