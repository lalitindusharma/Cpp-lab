// 9. Multiple Exception Handling //
import java.util.Scanner;
import java.util.InputMismatchException;

public class Arithmetic {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
    
    try {
        System.out.print("Enter the numerator: ");
        int num = sc.nextInt();

        System.out.print("Enter the denominator: ");
        int dem = sc.nextInt();

        int result = num/dem;
        System.out.println("Result: " + result);
    }

    catch(ArithmeticException e) {
        System.out.println("Error: Cannot divide by zero.");
    }

    catch(InputMismatchException e) {
        System.out.println("Error: Please enter valid whole numbers only.");
    }

    finally {
        System.out.println("Program executed successfully.");
        sc.close();
    }
}
}
