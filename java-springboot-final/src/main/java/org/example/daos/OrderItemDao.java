package org.example.daos;

import org.example.models.OrderItem;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Component
public class OrderItemDao {

    // jdbcTemplate field
    private final JdbcTemplate jdbcTemplate;

    // constructor
    public OrderItemDao(DataSource dataSource){
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    // DAO methods
    public List<OrderItem> getAll(){
        String sqlQuery = "SELECT * FROM order_items";
        return jdbcTemplate.query(sqlQuery, this::mapToOrderItem);
    }

    // querying for specific id could return no rows (ie row doesn't exist)
    // this doesn't return the null that would be needed for the controller's if condition
    // instead throws a different error entirely
    // so we need to catch that error and just tell it to return null to the controller,
    // and let the controller be the one that returns the 404 error
    public OrderItem getById(int id){
        String sqlQuery = "SELECT * FROM order_items WHERE id = ?";
        try {
            return jdbcTemplate.queryForObject(sqlQuery, this::mapToOrderItem, id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }

    }

    public OrderItem create(OrderItem orderItem){
        String sqlQuery = "INSERT INTO order_items (order_id, product_id, quantity) VALUES (?, ?, ?)";
        jdbcTemplate.update(sqlQuery, orderItem.getOrderId(), orderItem.getProductId(), orderItem.getQuantity());
        int newId = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID();", Integer.class);
        return getById(newId);
    }

    public OrderItem update(OrderItem orderItem){
        String sqlQuery = "UPDATE order_items SET order_id = ?, product_id = ?, quantity = ? WHERE id = ?";
        jdbcTemplate.update(sqlQuery, orderItem.getOrderId(), orderItem.getProductId(), orderItem.getQuantity(), orderItem.getId());
        return getById(orderItem.getId());
    }

    public int delete(int id){
        String sqlQuery = "DELETE FROM order_items WHERE id = ?";
        return jdbcTemplate.update(sqlQuery, id);
    }

    // mapper
    private OrderItem mapToOrderItem(ResultSet rs, int rowNum) throws SQLException {
        OrderItem orderItem = new OrderItem();
        orderItem.setId(rs.getInt("id"));
        orderItem.setOrderId(rs.getInt("order_id"));
        orderItem.setProductId(rs.getInt("product_id"));
        orderItem.setQuantity(rs.getInt("quantity"));
        return orderItem;
    }
}
