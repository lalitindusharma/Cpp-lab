// 6. Generic Method for Finding Maximum //
class Maximum <T extends Comparable<T>> {
    public T findMaximum(T a , T b, T c) {
        T max = a;

        if (b.compareTo(max) > 0) {
            max = b;
        }

        if(c.compareTo(max) > 0) {
            max = c;
        }

        return max;
    }
}


public class MaxFinder {
    public static void main(String[] args) {

        Maximum<Integer> i = new Maximum<>();
        System.out.println("Max Integer: " + i.findMaximum(40, 50, 60));

        Maximum<Double> d = new Maximum<>();
        System.out.println("Max Double: " + d.findMaximum(4.8, 5.6,9.3));

        Maximum<String> s = new Maximum<>();
        System.out.println("Max String: " + s.findMaximum("Apple", "Mamgo", "Zebra"));        
    }
}
