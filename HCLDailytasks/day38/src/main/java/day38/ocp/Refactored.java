package day38.ocp;

interface DiscountPolicy {
    double apply(double amount);
}

class StudentDiscount implements DiscountPolicy {
    public double apply(double amount) {
        return amount * 0.90;
    }
}

class SeniorDiscount implements DiscountPolicy {
    public double apply(double amount) {
        return amount * 0.80;
    }
}

class NoDiscount implements DiscountPolicy {
    public double apply(double amount) {
        return amount;
    }
}

class DiscountCalculator {
    double calculate(double amount, DiscountPolicy policy) {
        return policy.apply(amount);
    }
}
