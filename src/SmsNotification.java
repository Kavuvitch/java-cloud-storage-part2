public class SmsNotification implements NotificationService {

    public static boolean isValidRecipient(String recipient) {
        return recipient != null
                && (recipient.matches("\\+7\\d{10}") || recipient.matches("8\\d{10}"));
    }

    @Override
    public void sendNotification(String message, String recipient) {
        if (recipient == null) {
            System.out.println(
                    "[ПРЕДУПРЕЖДЕНИЕ] Номер телефона не указан. SMS не отправлено.");
            return;
        }

        if (isValidRecipient(recipient)) {
            System.out.println(
                    "[SMS] На номер " + recipient + " отправлено сообщение: " + message);
        } else {
            System.out.println(
                    "[ПРЕДУПРЕЖДЕНИЕ] Некорректный телефон. "
                            + "Используйте формат +79991234567 или 89991234567.");
        }
    }
}
