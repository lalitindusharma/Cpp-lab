// 5. Geneic Storage Class //
class Box<T> {
    T value;

    public Box(T x) {
        value = x;
    }

    void set(T x) {
        value = x;
    }

    T get() {
        return value;
    }
}

class BoxMain {
    public static void main(String[] args) {
    Box <Integer> obj1 = new Box<>(50);
    System.out.println("Integer Value: " + obj1.get());

    Box <Double> obj2 = new Box<>(100.0);
    System.out.println("Double Value: " + obj2.get());

    Box<String> obj3 = new Box<>("Hello");
    System.out.println("String Value: " + obj3.get());

}
}
