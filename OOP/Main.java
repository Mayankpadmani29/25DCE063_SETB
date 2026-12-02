class ItemUnavailableException extends Exception {
    ItemUnavailableException(String item) {
        super(item + " is not on the menu");
    }
}

final class Menu {
    private Menu() {}

    static int price(String item) throws ItemUnavailableException {
        switch (item) {
            case "Pizza": return 300;
            case "Pasta": return 250;
            case "Soup":  return 150;
            default: throw new ItemUnavailableException(item);
        }
    }
}

class DaySales {
    private int billCount = 0;
    private int total = 0;
    synchronized int issueBill(int amount) {
        billCount++;
        total += amount;
        return billCount;
    }

    synchronized int getBillCount() { return billCount; }
    synchronized int getTotal() { return total; }
}

abstract class Counter implements Runnable {
    String name;
    String[] items;
    DaySales sales;
    int bills = 0, rejected = 0, amount = 0;

    Counter(String name, String[] items, DaySales sales) {
        this.name = name;
        this.items = items;
        this.sales = sales;
    }

    abstract int extraCharge();

    public void run() {
        for (String item : items) {
            try {
                int price = Menu.price(item) + extraCharge();
                Thread.sleep(50);
                int billNo = sales.issueBill(price);
                bills++;
                amount += price;
                System.out.printf("B%02d %s %s Rs. %d%n", billNo, name, item, price);
            } catch (ItemUnavailableException e) {
                rejected++;
                System.out.println(name + " rejected: " + e.getMessage());
            } catch (InterruptedException e) {
                return;
            }
        }
    }
}

class DineInCounter extends Counter {
    DineInCounter(String[] items, DaySales sales) { super("Dine-in", items, sales); }
    int extraCharge() { return 20; }
}

class OnlineCounter extends Counter {
    OnlineCounter(String[] items, DaySales sales) { super("Online", items, sales); }
    int extraCharge() { return 40; }
}

public class Main {
    public static void main(String[] args) throws Exception {
        DaySales sales = new DaySales();

        Counter dineIn = new DineInCounter(new String[]{"Pizza", "Soup", "Sushi", "Pasta"}, sales);
        Counter online = new OnlineCounter(new String[]{"Soup", "Pasta", "Burger", "Pizza"}, sales);

        Thread t1 = new Thread(dineIn, dineIn.name);
        Thread t2 = new Thread(online, online.name);
        t1.start();
        t2.start();
        t1.join();
        t2.join();

        System.out.println("---- Day summary ----");
        System.out.println(dineIn.name + ": " + dineIn.bills + " bill(s), " + dineIn.rejected + " rejected, Rs. " + dineIn.amount);
        System.out.println(online.name + ": " + online.bills + " bill(s), " + online.rejected + " rejected, Rs. " + online.amount);
        System.out.println("Total bills: " + sales.getBillCount());
        System.out.println("Rejected: " + (dineIn.rejected + online.rejected));
        System.out.println("Day total: Rs. " + sales.getTotal());
    }
}
