// 3. Shape Calculation using Abstract Class and Interface // 
interface Drawable {
    void draw() ;
}

abstract class Shape {
    abstract void calculateArea();
    void display() {
        System.out.println("Displaying Shape Information:");
    }
}

class Circle extends Shape implements Drawable {
    double radius ;

    Circle(double r) {
        radius = r;
    }

    void calculateArea() {
        double area = 3.14*radius*radius;
        System.out.println("Area of Circle: " + area);
    }

    public void draw() {
        System.out.println("Drawing a Circle.");
    }
}

class Rectangle extends Shape implements Drawable {
    double length,width;

    Rectangle(double l, double w) {
        length = l;
        width = w; 
    }

    void calculateArea() {
        double area = length*width;
        System.out.println("Area of Rectangle: " + area);
    }

    public void draw() {
        System.out.println("Drawing a Rectangle.");
    }
}

class DrawableMain {
    public static void main(String[] args) {
        Circle c = new Circle(5.0);
        c.display();
        c.draw();
        c.calculateArea();

        System.out.println();
        
        Rectangle r = new Rectangle(6.0,4.0);
        r.display();
        r.draw();
        r.calculateArea();
    }
}