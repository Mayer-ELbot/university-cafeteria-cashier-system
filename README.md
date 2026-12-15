# University Cafeteria Cashier

A Java console app for Resto Cafe. The cashier takes orders, collects payment and prints a receipt. The kitchen queue keeps paid orders in the order they came in.

## Run locally

Use JDK 17 and Maven. Open the folder containing `pom.xml` in NetBeans, or run this command from that folder:

```sh
mvn compile exec:java
```

On the first run, the app loads 54 items from [the sample menu](sample-data/products.csv). Prices are in Egyptian pounds.

| Demo account | Password | What you can do |
| --- | --- | --- |
| `cashier` | `cashier123` | Take orders, accept cash or simulate a card payment, and update the queue |
| `admin` | `admin123` | Edit the menu, update the queue and view the sales report |

## Try a cash order

1. Log in as `cashier` and choose **2) New order**.
2. Enter `SW-01` for Egyptian Falafel and a quantity of `2`. Add one bottle of water with `CD-04` and quantity `1`.
3. Type `DONE`, choose **No discount**, then **Cash**. Enter `30` as the amount received.

Two sandwiches at EGP 10 each plus water at EGP 8 come to **EGP 28**. The change is **EGP 2**.

Choose **4) Update queue** to start the next waiting order. When the food is ready, mark the order ready using its number. Complete it when the customer collects it.

```text
QUEUED  ->  PREPARING  ->  READY  ->  COMPLETED
```

## Saved data

The app saves the working menu in `data/products.csv`. Paid orders and their items go into `data/orders.csv` and `data/order-items.csv`. Changing a menu price leaves past receipts unchanged.

Run `mvn test` to run the JUnit tests.
