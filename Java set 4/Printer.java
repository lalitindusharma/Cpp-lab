// 4. Multiple Inheritance using Interfaces //
interface Printable {
    void print();
}

interface Scannable {
    void scan();
}

class MultiFunctionPrinter implements Printable,Scannable {
    public void print() {
        System.out.println("Printing through a MultiFunction Printer.");
    }

    public void scan() {
        System.out.println("Scanning through a MultiFunction Printer.");
    }
}

class BasicFunctionPrinter implements Printable {
    public void print() {
        System.out.println("Printing through a BasicFunction Printer.");
    }
}

public class Printer {
    public static void main(String[] args) {
        MultiFunctionPrinter m = new MultiFunctionPrinter();
        m.print();
        m.scan();

        System.out.println();

        BasicFunctionPrinter b = new BasicFunctionPrinter();
        b.print();
    }
}


