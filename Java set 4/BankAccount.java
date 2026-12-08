// 8. Bank Account Withdrawal System //
class BankAccount {
    private String AccNo;
    private double balance;

    BankAccount(String a, double b) {
        AccNo = a;
        balance = b;
    }

    public void withdraw(double amount) throws Exception {
        if(amount <= 0) {
            throw new Exception("Withdrawal amount must be gretaer than zero.");  
        }
        else if (amount >balance) {
            throw new Exception("Insufficient balance.");
        }
        else {
            balance -= amount;
            System.out.println("Withdrawal Successful! Remaining balance: Rs " + balance);
        }
    }

    public static void main(String[] args) {
        BankAccount b = new BankAccount("ACC123",5000.0);
        try {
            b.withdraw(1500.0);
            b.withdraw(4000.0);
        }
        catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        finally {
            System.out.println("Transaction process completed.");
        }

    }
}
