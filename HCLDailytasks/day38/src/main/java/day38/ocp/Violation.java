package day38.ocp;

// Violation: every new discount type requires editing this method.
class DiscountCalculator {
    double calculate(String type, double amount) {
        if ("STUDENT".equals(type)) {
            return amount * 0.90;
        }
        if ("SENIOR".equals(type)) {
            return amount * 0.80;
        }
        return amount;
    }
}
