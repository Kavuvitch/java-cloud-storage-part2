public class EmailNotification implements NotificationService {

    public static boolean isValidRecipient(String recipient) {
        return recipient != null
                && recipient.matches("[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+");
    }

    @Override
    public void sendNotification(String message, String recipient) {
        if (!isValidRecipient(recipient)) {
            System.out.println(
                    "[ПРЕДУПРЕЖДЕНИЕ] Некорректный email. Письмо не отправлено.");
        } else {
            System.out.println(
                    "[EMAIL] На адрес " + recipient + " отправлено письмо: " + message);
        }
    }
}
