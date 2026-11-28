package com.partpicker.db;

import com.partpicker.model.Category;
import com.partpicker.model.Part;
import com.partpicker.model.Status;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Data access for the {@code parts} table. */
public class PartDao {

    private final Connection connection;

    public PartDao(Connection connection) {
        this.connection = connection;
    }

    public List<Part> findAll() throws SQLException {
        List<Part> result = new ArrayList<>();
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM parts ORDER BY purchase_date DESC, id DESC")) {
            while (rs.next()) {
                result.add(map(rs));
            }
        }
        return result;
    }

    /** Inserts the part and sets the generated id on it. */
    public void insert(Part p) throws SQLException {
        String sql = """
                INSERT INTO parts (name, category, status, buy_price, sell_price,
                                   item_condition, purchase_date, sold_date, notes)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, p);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    p.setId(keys.getLong(1));
                }
            }
        }
    }

    public void update(Part p) throws SQLException {
        String sql = """
                UPDATE parts SET name = ?, category = ?, status = ?, buy_price = ?, sell_price = ?,
                                 item_condition = ?, purchase_date = ?, sold_date = ?, notes = ?
                WHERE id = ?
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            bind(ps, p);
            ps.setLong(10, p.getId());
            ps.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM parts WHERE id = ?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private static void bind(PreparedStatement ps, Part p) throws SQLException {
        ps.setString(1, p.getName());
        ps.setString(2, p.getCategory().name());
        ps.setString(3, p.getStatus().name());
        ps.setDouble(4, p.getBuyPrice().doubleValue());
        if (p.getSellPrice() == null) {
            ps.setNull(5, Types.REAL);
        } else {
            ps.setDouble(5, p.getSellPrice().doubleValue());
        }
        ps.setString(6, p.getCondition());
        ps.setString(7, p.getPurchaseDate().toString());
        ps.setString(8, p.getSoldDate() == null ? null : p.getSoldDate().toString());
        ps.setString(9, p.getNotes());
    }

    private static Part map(ResultSet rs) throws SQLException {
        double sell = rs.getDouble("sell_price");
        BigDecimal sellPrice = rs.wasNull() ? null : BigDecimal.valueOf(sell);
        String sold = rs.getString("sold_date");
        return new Part(
                rs.getLong("id"),
                rs.getString("name"),
                Category.valueOf(rs.getString("category")),
                Status.valueOf(rs.getString("status")),
                BigDecimal.valueOf(rs.getDouble("buy_price")),
                sellPrice,
                rs.getString("item_condition"),
                LocalDate.parse(rs.getString("purchase_date")),
                sold == null ? null : LocalDate.parse(sold),
                rs.getString("notes"));
    }
}
