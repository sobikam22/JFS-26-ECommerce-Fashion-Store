package day38.isp;

// Violation: a basic printer is forced to implement scan and fax operations.
interface OfficeMachine {
    void print();
    void scan();
    void fax();
}

class BasicPrinter implements OfficeMachine {
    public void print() {
        System.out.println("Printing");
    }

    public void scan() {
        throw new UnsupportedOperationException("Scanning is not supported");
    }

    public void fax() {
        throw new UnsupportedOperationException("Faxing is not supported");
    }
}
