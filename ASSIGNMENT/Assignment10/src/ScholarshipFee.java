public class ScholarshipFee implements FeeStrategy {
    public double apply(double fee) { return fee * 0.5; }
}
