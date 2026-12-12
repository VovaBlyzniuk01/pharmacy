public class PharmacyApp {
    public static void main(String[] args) {
        System.out.println("=== Імітаційна система аптечної мережі ===");

        Customer customer = new Customer("Олена");
        Pharmacist pharmacist = new Pharmacist("Марія");
        Provisor provisor = new Provisor("Ірина");
        EPrescriptionVerificationService verification = new EPrescriptionVerificationService();

        PharmacyOrder emptyOrder = customer.createReservation();
        System.out.println("\n1. Сценарій порожнього замовлення");
        if (!emptyOrder.confirm(verification, false)) {
            System.out.println("Підтвердження неможливе: замовлення не містить позицій.");
        }

        System.out.println("\n2. Сценарій рецептурного ліку");
        PharmacyOrder invalidOrder = customer.createReservation();
        invalidOrder.addItem(new OrderItem("Амоксицилін", true));
        if (!invalidOrder.confirm(verification, false)) {
            System.out.println("Підтвердження неможливе: електронний рецепт не чинний.");
            System.out.println("Поточний стан: " + invalidOrder.getState());
        }

        PharmacyOrder validOrder = customer.createReservation();
        validOrder.addItem(new OrderItem("Амоксицилін", true));
        if (validOrder.confirm(verification, true)) {
            System.out.println("Електронний рецепт чинний. Замовлення підтверджено.");
        }

        System.out.println("\n3. Сценарій безрецептурного ліку");
        PharmacyOrder otcOrder = customer.createReservation();
        otcOrder.addItem(new OrderItem("Вітамін C", false));
        if (otcOrder.confirm(verification, false)) {
            System.out.println("Рецепт не потрібен. Замовлення підтверджено.");
        }

        System.out.println("\n4. Сценарій опрацювання фармацевтом");
        if (pharmacist.fulfillOrder(validOrder)) {
            System.out.println("Фармацевт " + pharmacist.getName()
                    + " видав замовлення. Поточний стан: " + validOrder.getState());
        }
        if (!pharmacist.cancelOrder(validOrder)) {
            System.out.println("Скасування неможливе: замовлення вже виконано.");
        }

        PharmacyOrder cancellableOrder = customer.createReservation();
        cancellableOrder.addItem(new OrderItem("Парацетамол", false));
        cancellableOrder.confirm(verification, false);
        if (pharmacist.cancelOrder(cancellableOrder)) {
            System.out.println("Фармацевт скасував замовлення. Поточний стан: "
                    + cancellableOrder.getState());
        }

        System.out.println("\n5. Сценарій нагадування");
        OrderItem reminderItem = validOrder.getItems().isEmpty()
                ? new OrderItem("Амоксицилін", true)
                : validOrder.getItems().get(0);
        MedicationReminder reminder = new MedicationReminder(reminderItem);
        customer.receiveReminder(reminder);
        System.out.println(customer.getName() + ": " + customer.getReminder().getMessage());

        System.out.println("\n6. Сценарій професійного огляду");
        System.out.println(provisor.review(reminderItem));

        System.out.println("\nДемонстрацію завершено.");
    }
}
