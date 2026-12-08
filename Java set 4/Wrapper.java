// 7. Wrapper Classes and Autoboxing //
import java.util.ArrayList;

public class Wrapper {
    public static void main(String[] args){

        int num = 10;
        
        Integer obj = num;
        System.out.println("Autoboxed Integer: " + obj);

        int x = obj;
        System.out.println("Unboxed Integer: " + x);

        ArrayList<Integer> numbers = new ArrayList<>();
        numbers.add(10);
        numbers.add(20);
        numbers.add(30);
        numbers.add(40);
        numbers.add(50);

        int sum = 0;
        for(int i : numbers) {
            sum += i;
        }
        double average = (double) sum / numbers.size();

        System.out.println("ArrayList Elements: " + numbers);
        System.out.println("Sum: " + sum);
        System.out.println("Average: " + average);

        System.out.println("   Utility Methods ");

        int i = Integer.parseInt("100");
        System.out.println("Integer.parseInt(\"100\"): " + i);

        double d = Double.parseDouble("55.55");
        System.out.println("Double.parseDouble(\"55.55\"): " + d);

        String s = Integer.toString(num);
        System.out.println("Integer.Tostring(25): \"" + s + "\"");
    }
}
