import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Консольное меню для оформления подписок. */
public class ConsoleApp {
  private static final double BASE_PRICE = 100.0;
  private static final double BACKUP_PRICE = 10.0;

  public static void run() {
    Scanner input = new Scanner(System.in);
    System.out.println("Облачное хранилище. Расчет за один день.");
    try {
      while (true) {
        System.out.println("\n1 — оформить подписку");
        System.out.println("2 — показать общую статистику");
        System.out.println("0 — выход");
        int choice = readChoice(input, "Ваш выбор: ", 0, 2);
        if (choice == 0) {
          break;
        } else if (choice == 1) {
          createSubscription(input);
        } else if (choice == 2) {
          CloudManager.printGlobalStats();
        }
      }
    } catch (NoSuchElementException e) {
      System.out.println("\nВвод завершен.");
    }
  }

  private static void createSubscription(Scanner input) {
    int type = readChoice(input, "Тип подписки (1 — личная, 2 — корпоративная): ", 1, 2);
    String name = readNonEmpty(input, "Название хранилища: ");
    System.out.println("Тарифы за день (для компании — цена за одну лицензию):");
    System.out.printf(Locale.ROOT, "1 — 100 ГБ: %.2f руб., с одним копированием: %.2f руб.%n",
            BASE_PRICE, BASE_PRICE + BACKUP_PRICE);
    System.out.printf(Locale.ROOT, "2 — 512 ГБ: %.2f руб., с одним копированием: %.2f руб.%n",
            BASE_PRICE * 2, BASE_PRICE * 2 + BACKUP_PRICE);
    System.out.printf(Locale.ROOT, "3 — 2 ТБ: %.2f руб., с одним копированием: %.2f руб.%n",
            BASE_PRICE * 4, BASE_PRICE * 4 + BACKUP_PRICE);
    System.out.printf(Locale.ROOT, "Каждое копирование стоит %.2f руб. за день.%n", BACKUP_PRICE);
    if (type == 2) {
      System.out.println("Для компании цена тарифа умножается на число лицензий."
              + " Стоимость копирования добавляется один раз к подписке.");
    }
    int tariffChoice = readChoice(input, "Выберите тариф: ", 1, 3);
    String tariff = switch (tariffChoice) {
      case 1 -> "100 ГБ";
      case 2 -> "512 ГБ";
      default -> "2 ТБ";
    };

    CloudStorage storage;
    if (type == 1) {
      storage = new UserSubscription(name, BASE_PRICE, tariff);
    } else {
      int licenses = readPositiveInt(input, "Количество лицензий: ");
      storage = new CorporateSubscription(name, BASE_PRICE, tariff, licenses);
    }

    try {
      double subscriptionPrice = storage.calculateBillingPrice();
      double finalPrice = subscriptionPrice;
      int backupChoice = readChoice(input, "Подключить резервное копирование (1 — да, 2 — нет): ", 1, 2);
      if (backupChoice == 1) {
        int frequency = readPositiveInt(input, "Количество копирований в день: ");
        BackupOption backup = new BackupOption("Резервное копирование", BACKUP_PRICE);
        finalPrice = storage.enableBackup(backup, frequency);
        System.out.printf(Locale.ROOT, "Подписка: %.2f руб. + копирование: %.2f × %d%n",
                subscriptionPrice, backup.getPrice(), frequency);
      } else {
        System.out.printf(Locale.ROOT, "Стоимость подписки: %.2f руб.%n", subscriptionPrice);
      }
      System.out.printf(Locale.ROOT, "Итого за день: %.2f руб.%n", finalPrice);

      int payment = readChoice(input, "Провести оплату (1 — да, 2 — нет): ", 1, 2);
      if (payment == 2) {
        System.out.println("Оплата отменена.");
        return;
      }
      int notification = readChoice(input, "Уведомление (1 — SMS, 2 — email): ", 1, 2);
      String contact;
      while (true) {
        contact = readNonEmpty(input, notification == 1
                ? "Телефон (+79991234567 или 89991234567): " : "Email: ");
        boolean valid = notification == 1
                ? SmsNotification.isValidRecipient(contact)
                : EmailNotification.isValidRecipient(contact);
        if (valid) {
          break;
        }
        System.out.println("Некорректный контакт. Попробуйте ввести еще раз.");
      }
      NotificationService service = notification == 1
              ? new SmsNotification() : new EmailNotification();
      new CloudManager(service).processPayment(storage, contact, finalPrice);
    } catch (IllegalArgumentException e) {
      System.out.println("Не удалось рассчитать стоимость: " + e.getMessage());
      System.out.println("Попробуйте оформить подписку с другими значениями.");
    }
  }

  private static String readNonEmpty(Scanner input, String prompt) {
    while (true) {
      System.out.print(prompt);
      String value = input.nextLine().trim();
      if (!value.isEmpty()) {
        return value;
      }
      System.out.println("Введите значение.");
    }
  }

  private static int readChoice(Scanner input, String prompt, int min, int max) {
    while (true) {
      String value = readNonEmpty(input, prompt);
      try {
        int number = Integer.parseInt(value);
        if (number >= min && number <= max) {
          return number;
        }
      } catch (NumberFormatException e) {
        // Повторяем ввод, если введено не целое число.
      }
      System.out.println("Введите число от " + min + " до " + max + ".");
    }
  }

  private static int readPositiveInt(Scanner input, String prompt) {
    return readChoice(input, prompt, 1, Integer.MAX_VALUE);
  }

}
