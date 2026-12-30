package day38.ocp;

public class Demo {
    public static void main(String[] args) {
        DiscountCalculator calculator = new DiscountCalculator();
        System.out.println(calculator.calculate(1000, new StudentDiscount()));
        System.out.println(calculator.calculate(1000, new SeniorDiscount()));
    }
}
