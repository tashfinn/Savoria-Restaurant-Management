package restaurant;

import java.util.ArrayList;
import java.util.List;

public class TableManager {
    private List<Table> tables;

    public TableManager() {
        tables = new ArrayList<>();
        tables.add(new Table(1, 2));
        tables.add(new Table(2, 2));
        tables.add(new Table(3, 4));
        tables.add(new Table(4, 4));
        tables.add(new Table(5, 8));
    }

    public List<Table> getAllTables() {
        return tables;
    }

    public Table getTable(int tableNumber) {
        for (Table t : tables) {
            if (t.getTableNumber() == tableNumber) {
                return t;
            }
        }
        return null;
    }

    public Table seatCustomer(int partySize, Order order) {
        if (partySize <= 0) {
            throw new IllegalArgumentException("Party size must be positive");
        }
        for (Table table : tables) {
            if (table.canAccommodate(partySize)) {
                table.seat(order);
                return table;
            }
        }
        throw new IllegalStateException("No available table for party size: " + partySize);
    }

    public void releaseTable(int tableNumber) {
        Table table = getTable(tableNumber);
        if (table != null) {
            table.release();
        }
    }
}
