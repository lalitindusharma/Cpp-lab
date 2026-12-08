// 1. Employee Salary Management System //
abstract class Employee {
    String name;
    int employeeId;

    public Employee (String n , int e) {
        name  = n;
        employeeId = e;
    }

    abstract public double calculateSalary() ;

    public void displayDetails() {
        System.out.println("Employee Name : " + name);
        System.out.println("Employee ID : " + employeeId );
        System.out.println("Salary : Rs " + calculateSalary());
    }
}

class PermanentEmployee extends Employee {
    double basicSalary;
    double hra; 
    double da;

    PermanentEmployee(String n , int e , double b , double h , double d) {
        super(n,e);
        basicSalary = b;
        hra = h;
        da = d;
    }

    @Override 
    public double calculateSalary() {
        return basicSalary + hra + da;
    }
}

class ContractEmployee extends Employee {
    int workHours;
    int rate; 
    
    ContractEmployee(String n , int e , int w, int r ) {
        super(n,e);
        workHours = w;
        rate = r;
    }

    @Override 
    public double calculateSalary() {
        return workHours * rate;
    }
}


class EmployeeMain {
    public static void main(String[] args) {
        Employee emp1 = new PermanentEmployee("Rohit", 101 , 40000, 12000, 8000);
        Employee emp2 = new ContractEmployee("Mohit", 102 , 70, 300);

        System.out.println("Permanent Employee Deatils: ");
        emp1.displayDetails();

        System.out.println("Contract Employee Deatils: ");
        emp2.displayDetails();

    }
}