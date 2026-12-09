import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Objects;

public class CloudManager {

  private static int totalOrdersCount = 0;
  private static double totalRevenue = 0.0;

  private final NotificationService notificationService;

  public CloudManager(NotificationService notificationService) {
    this.notificationService = Objects.requireNonNull(
            notificationService, "Сервис уведомлений не должен быть null.");
  }

  public void processPayment(
          CloudStorage storage, String contact, double finalPrice) {

    if (storage == null) {
      System.out.println(
              "[ПРЕДУПРЕЖДЕНИЕ] Хранилище не указано. Оплата отменена.");
      return;
    }

    if (!Double.isFinite(finalPrice) || finalPrice <= 0) {
      System.out.println(
              "[ПРЕДУПРЕЖДЕНИЕ] Некорректная сумма. Оплата отменена.");
      return;
    }

    double paymentAmount = roundMoney(finalPrice);

    if (paymentAmount <= 0) {
      System.out.println(
              "[ПРЕДУПРЕЖДЕНИЕ] Сумма после округления равна нулю. "
                      + "Оплата отменена.");
      return;
    }

    double newRevenue = BigDecimal.valueOf(totalRevenue)
            .add(BigDecimal.valueOf(paymentAmount))
            .setScale(2, RoundingMode.HALF_UP)
            .doubleValue();

    if (!Double.isFinite(newRevenue)
            || totalOrdersCount == Integer.MAX_VALUE) {
      System.out.println(
              "[ПРЕДУПРЕЖДЕНИЕ] Превышен предел статистики. Оплата отменена.");
      return;
    }

    totalRevenue = newRevenue;
    totalOrdersCount++;

    System.out.printf(
            Locale.ROOT,
            "Оплата хранилища «%s»: %.2f руб.%n",
            storage.getName(),
            paymentAmount);

    String message = String.format(
            Locale.ROOT,
            "Оплата хранилища «%s» получена. Сумма: %.2f руб.",
            storage.getName(),
            paymentAmount);

    notificationService.sendNotification(message, contact);
  }

  private static double roundMoney(double amount) {
    return BigDecimal.valueOf(amount)
            .setScale(2, RoundingMode.HALF_UP)
            .doubleValue();
  }

  public static int getTotalOrdersCount() {
    return totalOrdersCount;
  }

  public static double getTotalRevenue() {
    return totalRevenue;
  }

  public static void printGlobalStats() {
    System.out.println("\n=== Общая статистика ===");
    System.out.println("Оплаченных заказов: " + totalOrdersCount);

    System.out.printf(
            Locale.ROOT,
            "Суммарная выручка: %.2f руб.%n",
            totalRevenue);
  }

  public static void main(String[] args) {
    if (args.length > 0 && "--demo".equals(args[0])) {
      ConsoleApp.runDemo();
    } else {
      ConsoleApp.run();
    }
  }
}
