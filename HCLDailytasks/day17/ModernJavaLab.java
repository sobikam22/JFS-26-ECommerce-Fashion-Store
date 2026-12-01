import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public class ModernJavaLab {

    public sealed interface Shape permits Circle, Rectangle, Triangle {
        double area();
    }

    public record Circle(double radius) implements Shape {
        public Circle {
            if (radius <= 0.0 || Double.isNaN(radius) || Double.isInfinite(radius)) {
                throw new IllegalArgumentException("Circle radius must be positive");
            }
        }

        @Override
        public double area() {
            return Math.PI * radius * radius;
        }
    }

    public record Rectangle(double width, double height) implements Shape {
        public Rectangle {
            if (width <= 0.0 || height <= 0.0
                    || Double.isNaN(width) || Double.isNaN(height)
                    || Double.isInfinite(width) || Double.isInfinite(height)) {
                throw new IllegalArgumentException("Rectangle width and height must be positive");
            }
        }

        @Override
        public double area() {
            return width * height;
        }
    }

    public record Triangle(double base, double height) implements Shape {
        public Triangle {
            if (base <= 0.0 || height <= 0.0
                    || Double.isNaN(base) || Double.isNaN(height)
                    || Double.isInfinite(base) || Double.isInfinite(height)) {
                throw new IllegalArgumentException("Triangle base and height must be positive");
            }
        }

        @Override
        public double area() {
            return 0.5 * base * height;
        }
    }

    public record InvoiceSummary(
            String invoiceId,
            String customerName,
            String customerEmail,
            BigDecimal subtotal,
            LocalDate issuedDate
    ) {
        public InvoiceSummary {
            Objects.requireNonNull(invoiceId, "invoiceId must not be null");
            Objects.requireNonNull(customerName, "customerName must not be null");
            Objects.requireNonNull(customerEmail, "customerEmail must not be null");
            Objects.requireNonNull(subtotal, "subtotal must not be null");
            Objects.requireNonNull(issuedDate, "issuedDate must not be null");

            invoiceId = invoiceId.strip();
            customerName = customerName.strip();
            customerEmail = customerEmail.strip();

            if (invoiceId.isBlank()) {
                throw new IllegalArgumentException("invoiceId cannot be blank");
            }
            if (customerName.isBlank()) {
                throw new IllegalArgumentException("customerName cannot be blank");
            }
            if (customerEmail.isBlank() || !customerEmail.contains("@")) {
                throw new IllegalArgumentException("customerEmail must be a valid email address");
            }
            if (subtotal.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("subtotal cannot be negative");
            }
            subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        }
    }

    public sealed interface DeliveryState permits Scheduled, Dispatched, Delivered {
        String code();
    }

    public record Scheduled(LocalDate windowStart) implements DeliveryState {
        public Scheduled {
            Objects.requireNonNull(windowStart, "windowStart must not be null");
        }

        @Override
        public String code() {
            return "SCHEDULED";
        }
    }

    public record Dispatched(String trackingCode) implements DeliveryState {
        public Dispatched {
            Objects.requireNonNull(trackingCode, "trackingCode must not be null");
            trackingCode = trackingCode.strip();
            if (trackingCode.isBlank()) {
                throw new IllegalArgumentException("trackingCode cannot be blank");
            }
        }

        @Override
        public String code() {
            return "DISPATCHED";
        }
    }

    public record Delivered(LocalDate deliveredDate) implements DeliveryState {
        public Delivered {
            Objects.requireNonNull(deliveredDate, "deliveredDate must not be null");
        }

        @Override
        public String code() {
            return "DELIVERED";
        }
    }

    public static double describeAndComputeArea(Shape shape) {
        Objects.requireNonNull(shape, "shape must not be null");
        return switch (shape) {
            case Circle(double r) -> {
                double computed = Math.PI * r * r;
                System.out.printf("Circle (r=%.2f) -> area=%.4f%n", r, computed);
                yield computed;
            }
            case Rectangle(double w, double h) -> {
                double computed = w * h;
                System.out.printf("Rectangle (%.2f x %.2f) -> area=%.4f%n", w, h, computed);
                yield computed;
            }
            case Triangle(double b, double h) -> {
                double computed = 0.5 * b * h;
                System.out.printf("Triangle (base=%.2f, h=%.2f) -> area=%.4f%n", b, h, computed);
                yield computed;
            }
        };
    }

    public static String statusBanner(DeliveryState state) {
        Objects.requireNonNull(state, "state must not be null");
        return switch (state) {
            case Scheduled(LocalDate date) -> "Order scheduled starting " + date;
            case Dispatched(String code) -> "Order dispatched with tracking " + code;
            case Delivered(LocalDate date) -> "Order delivered on " + date;
        };
    }

    public static String buildInvoiceEmail(InvoiceSummary invoice, DeliveryState state) {
        Objects.requireNonNull(invoice, "invoice must not be null");
        Objects.requireNonNull(state, "state must not be null");
        String divider = "-".repeat(40);
        return """
                To: %s
                Subject: Invoice %s Confirmation

                Hello %s,

                %s
                Thank you for your order issued on %s.
                Invoice ID : %s
                Amount Due : %s
                %s
                """.formatted(
                invoice.customerEmail(),
                invoice.invoiceId(),
                invoice.customerName(),
                statusBanner(state),
                invoice.issuedDate(),
                invoice.invoiceId(),
                invoice.subtotal().toPlainString(),
                divider
        );
    }

    public static Optional<String> sanitizeInput(String raw) {
        if (raw == null) {
            return Optional.empty();
        }
        String cleaned = raw.strip();
        return cleaned.isBlank() ? Optional.empty() : Optional.of(cleaned);
    }

    public static void main(String[] args) {
        System.out.println("=== 1. Sealed Shapes & Pattern Matching Switch ===");
        var shapes = List.<Shape>of(
                new Circle(3.0),
                new Rectangle(4.0, 5.0),
                new Triangle(6.0, 2.5)
        );
        double totalArea = 0.0;
        for (var shape : shapes) {
            totalArea += describeAndComputeArea(shape);
        }
        System.out.printf("Total Area: %.4f%n%n", totalArea);

        System.out.println("=== 2. Input Cleaning (strip / isBlank / Optional) ===");
        List<String> rawInputs = List.of("   INV-2026-104   ", "   \t\n  ", "  buyer@example.com ");
        for (var raw : rawInputs) {
            var cleaned = sanitizeInput(raw);
            System.out.println("Raw [" + raw.replace("\n", "\\n").replace("\t", "\\t") + "] -> "
                    + cleaned.map(v -> "VALID: '" + v + "'").orElse("BLANK/EMPTY"));
        }
        System.out.println();

        System.out.println("=== 3. Invoice Email Text Block & Sealed Status ===");
        var invoice = new InvoiceSummary(
                "  INV-2026-104 ",
                "  Ananya Rao ",
                " ananya.rao@example.com ",
                new BigDecimal("2499.5"),
                LocalDate.of(2026, 12, 1)
        );
        var state = new Dispatched("  TRK-88921  ");
        String email = buildInvoiceEmail(invoice, state);
        System.out.println(email);

        System.out.println("=== 4. String.lines() Preview ===");
        email.lines().limit(4).forEach(line -> System.out.println("Line: " + line));
        System.out.println();

        System.out.println("=== 5. Immutable Collections (List.of / Set.of / Map.of) ===");
        var immutableTags = List.of("NEW_ARRIVAL", "COTTON", "FESTIVE");
        var supportedCurrencies = Set.of("INR", "USD");
        var taxRates = Map.of("INR", "18%", "USD", "0%");
        System.out.println("Tags: " + immutableTags + " | Currencies: " + supportedCurrencies + " | Tax: " + taxRates);

        try {
            immutableTags.add("SALE");
        } catch (UnsupportedOperationException ex) {
            System.out.println("Caught expected UnsupportedOperationException on List.of mutation");
        }
    }
}