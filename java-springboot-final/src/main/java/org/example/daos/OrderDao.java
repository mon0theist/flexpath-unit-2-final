package org.example.daos;

import org.example.models.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Component
public class OrderDao {

    // JDBC field
    private final JdbcTemplate jdbcTemplate;

    // Constructor
    public OrderDao(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    // DAO methods
    public List<Order> getAll(){
        String sqlQuery = "SELECT * FROM orders";
        return jdbcTemplate.query(sqlQuery, this::mapToOrder);
    }

    public Order getById(int id){
        String sqlQuery = "SELECT * FROM orders WHERE id = ?";
        return jdbcTemplate.queryForObject(sqlQuery, this::mapToOrder, id);
    }

    public Order create(Order order){
        String sqlQuery = "INSERT INTO orders (username) VALUES (?)";
        jdbcTemplate.update(sqlQuery, order.getUsername());
        int newId = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID();", Integer.class);
        return getById(newId);
    }

    public Order update(Order order){
        String sqlQuery = "UPDATE orders SET username = ? WHERE id = ?";
        jdbcTemplate.update(sqlQuery, order.getUsername(), order.getId());
        return getById(order.getId());
    }

    public int delete(int id){
        String sqlQuery = "DELETE FROM orders WHERE id = ?";
        return jdbcTemplate.update(sqlQuery, id);
    }

    //  manual mapping (instead of BeanPropertyRowManager)
    private Order mapToOrder(ResultSet rs, int rowNum) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setUsername(rs.getString("username"));
        return order;
    }

}
