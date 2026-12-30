package day38.isp;

public class Demo {
    public static void main(String[] args) {
        Printer basicPrinter = new BasicPrinter();
        basicPrinter.print();

        MultiFunctionPrinter officePrinter = new MultiFunctionPrinter();
        officePrinter.print();
        officePrinter.scan();
        officePrinter.fax();
    }
}
