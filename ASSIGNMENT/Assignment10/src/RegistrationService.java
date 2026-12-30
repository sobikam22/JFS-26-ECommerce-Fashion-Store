// Depends only on abstractions for storage, notification and fees
public class RegistrationService {
    private final StudentValidator validator;
    private final StudentRepository repository;
    private final Notifier notifier;
    private final FeeStrategy feeStrategy;

    public RegistrationService(StudentValidator validator, StudentRepository repository,
                               Notifier notifier, FeeStrategy feeStrategy) {
        this.validator = validator;
        this.repository = repository;
        this.notifier = notifier;
        this.feeStrategy = feeStrategy;
    }

    public double register(Student student) {
        validator.validate(student);
        repository.save(student);
        notifier.sendWelcome(student);
        return feeStrategy.apply(student.fee());
    }
}
