// 2. Payment Processing System //
interface Payment {
    void makePayment(double amount);
    void generateReceipt();
}

class CreditCardPayment implements Payment {
    double paidAmount;

    @Override 
    public void makePayment(double p) {
        paidAmount = p;
        System.out.println("  Credit Card Payment "  );
        System.out.println("Processing Credit Card payment of Rs " + p );
        System.out.println("Credit Card Payment Successful.");
    }

    @Override 
    public void generateReceipt() {
        System.out.println("Amount paid: Rs " + paidAmount);
        System.out.println("Status : Paid via Credit Card. ");
    }
}

class UpiPayment implements Payment {
    double paidAmount;

    @Override 
    public void makePayment(double p) {
        paidAmount = p;
        System.out.println("  UPI Payment "  );
        System.out.println("Processing UPI payment of Rs " + p );
        System.out.println("UPI Payment Successful.");
    }

    @Override 
    public void generateReceipt() {
        System.out.println("Amount paid: Rs " + paidAmount);
        System.out.println("Status : Paid via UPI. ");
    }
}

class CashCardPayment implements Payment {
    double paidAmount;

    @Override 
    public void makePayment(double p) {
        paidAmount = p;
        System.out.println("  Cash Payment "  );
        System.out.println("Paid Rs. " + p + " in cash.");
        System.out.println("Cash Payment Successful.");
    }

    @Override 
    public void generateReceipt() {
        System.out.println("Amount paid: Rs " + paidAmount);
        System.out.println("Status : Paid via Cash. ");
    }
}

class PaymentSystem {
    public static void main(String[] args) {
        Payment p;

        p = new CreditCardPayment();
        p.makePayment(150.0);
        p.generateReceipt();

        p = new UpiPayment();
        p.makePayment(200.0);
        p.generateReceipt();

        p = new CashCardPayment();
        p.makePayment(500.0);
        p.generateReceipt();
    }
}

