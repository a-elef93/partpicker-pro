package com.partpicker;

import com.partpicker.db.Database;
import com.partpicker.db.PartDao;
import com.partpicker.model.Category;
import com.partpicker.model.Part;
import com.partpicker.model.Status;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PartDaoTest {

    private Connection connection;
    private PartDao dao;

    @BeforeEach
    void setUp() throws Exception {
        connection = Database.openInMemory();
        dao = new PartDao(connection);
    }

    @AfterEach
    void tearDown() throws Exception {
        connection.close();
    }

    private static Part newPart(String name) {
        return new Part(null, name, Category.GPU, Status.IN_STOCK,
                new BigDecimal("120.50"), null, "Used", LocalDate.of(2026, 11, 1), null, "notes");
    }

    @Test
    void insertAssignsIdAndPersists() throws Exception {
        Part p = newPart("GTX 1070");
        dao.insert(p);

        assertNotNull(p.getId());
        List<Part> all = dao.findAll();
        assertEquals(1, all.size());
        assertEquals("GTX 1070", all.get(0).getName());
        assertEquals(0, new BigDecimal("120.50").compareTo(all.get(0).getBuyPrice()));
        assertNull(all.get(0).getSellPrice());
    }

    @Test
    void updateChangesStoredValues() throws Exception {
        Part p = newPart("Ryzen 5 3600");
        dao.insert(p);

        p.setStatus(Status.SOLD);
        p.setSellPrice(new BigDecimal("95.00"));
        p.setSoldDate(LocalDate.of(2026, 11, 20));
        dao.update(p);

        Part loaded = dao.findAll().get(0);
        assertEquals(Status.SOLD, loaded.getStatus());
        assertEquals(0, new BigDecimal("95").compareTo(loaded.getSellPrice()));
        assertEquals(LocalDate.of(2026, 11, 20), loaded.getSoldDate());
    }

    @Test
    void deleteRemovesRow() throws Exception {
        Part a = newPart("A");
        Part b = newPart("B");
        dao.insert(a);
        dao.insert(b);

        dao.delete(a.getId());

        List<Part> all = dao.findAll();
        assertEquals(1, all.size());
        assertEquals("B", all.get(0).getName());
    }
}
