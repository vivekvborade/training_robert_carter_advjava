package com.coursework;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class AppTest {
    @Test
    public void restockAndSellProduct() {
        InventoryService service = new InventoryService(new InMemoryProductRepository());
        service.add(ProductFactory.create(1, "Notebook", "Stationery", 2.50, 5));

        assertEquals(8, service.restock(1, 3).getQuantity());
        assertEquals(6, service.sell(1, 2).getQuantity());
    }

    @Test
    public void sellingMoreThanAvailableThrows() {
        InventoryService service = new InventoryService(new InMemoryProductRepository());
        service.add(ProductFactory.create(1, "Notebook", "Stationery", 2.50, 1));

        assertThrows(InsfficientStockException.class, () -> service.sell(1, 2));
    }

    @Test
    public void productValidationRejectsNegativeQuantity() {
        assertThrows(IllegalArgumentException.class,
                () -> ProductFactory.create(1, "Notebook", "Stationery", 2.50, -1));
    }
}
