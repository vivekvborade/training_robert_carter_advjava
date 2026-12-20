// Implement payment by Card or UPI using the Strategy pattern
public class PracticeProblem4 {
    interface PaymentStrategy {
        void pay(double amount);
    }

    static class CardPayment implements PaymentStrategy {
        private final String cardNumber;

        CardPayment(String cardNumber) {
            this.cardNumber = cardNumber;
        }

        @Override
        public void pay(double amount) {
            validateAmount(amount);
            System.out.println("Paid " + amount + " using card " + cardNumber);
        }
    }

    static class UpiPayment implements PaymentStrategy {
        private final String upiId;

        UpiPayment(String upiId) {
            this.upiId = upiId;
        }

        @Override
        public void pay(double amount) {
            validateAmount(amount);
            System.out.println("Paid " + amount + " using UPI " + upiId);
        }
    }

    static class PaymentService {
        private PaymentStrategy strategy;

        void setPaymentStrategy(PaymentStrategy strategy) {
            if (strategy == null) {
                throw new IllegalArgumentException("Payment strategy cannot be null");
            }
            this.strategy = strategy;
        }

        void pay(double amount) {
            if (strategy == null) {
                throw new IllegalStateException("Payment strategy is not set");
            }
            strategy.pay(amount);
        }
    }

    private static void validateAmount(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }
    }

    public static void main(String[] args) {
        PaymentService service = new PaymentService();

        service.setPaymentStrategy(new CardPayment("**** 1234"));
        service.pay(500);

        service.setPaymentStrategy(new UpiPayment("student@upi"));
        service.pay(250);
    }
}
