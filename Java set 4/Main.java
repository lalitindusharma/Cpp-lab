// 10. Custom Exception - student Eligibility //
class InvalidAgeException extends Exception {
    public InvalidAgeException(String message) {
        super(message);
    }
}

class Student {
    String name;
    int age;

    Student(String n, int a) {
        name = n;
        age = a;

    }

    public void CheckEligibility() throws InvalidAgeException {
        if (age < 18) {
            throw new InvalidAgeException("Student with age less than 18 is not eligible to vote.");
        }
        else {
            System.out.println("Student is eligible to vote");
        }
    }
}

public class Main {
    public static void main(String[] args) {
        Student s1 = new Student("Rahul", 19);

        try{
            s1.CheckEligibility();
        }
        catch(InvalidAgeException e) {
            System.out.println("Exception: " + e.getMessage());
        }
    }
}