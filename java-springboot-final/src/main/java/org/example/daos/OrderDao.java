package org.example.daos;

import org.example.models.Order;
import org.springframework.dao.EmptyResultDataAccessException;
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

    // query/queryForObject returns either List<Order> or Order,
    // so we return jdbctemplate because that's what the method's return type is

    public List<Order> getAll(){
        String sqlQuery = "SELECT * FROM orders";
        return jdbcTemplate.query(sqlQuery, this::mapToOrder);
    }

    // querying for specific id could return no rows (ie row doesn't exist)
    // this doesn't return the null that would be needed for the controller's if condition
    // instead throws a different error entirely
    // so we need to catch that error and just tell it to return null to the controller,
    // and let the controller be the one that returns the 404 error
    public Order getById(int id){
        String sqlQuery = "SELECT * FROM orders WHERE id = ?";
        try {
            return jdbcTemplate.queryForObject(sqlQuery, this::mapToOrder, id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }

    }

    // jdbcTemplate.update() returns NUMBER OF ROWS AFFECTED, which is not what the method's return type is
    // so in that case, we DO NOT return jdbcTemplate, we just call it and then return something else instead

    // Order PARAMETER is what user submitted before any db queries have taken place
    // RETURNED Order is the complete Order object/row now that it has been added to the db
    public Order create(Order order){
        String sqlQuery = "INSERT INTO orders (username) VALUES (?)";
        jdbcTemplate.update(sqlQuery, order.getUsername());
        // now the db has been updated, and jdbcTemplate returns num of rows affected,
        // but that's NOT what this method returns, instead we need to return the finished order
        // which has now been added to the db
        // so we have to query the db to get the new object/row that was just added
        int newId = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID();", Integer.class);
        return getById(newId); // ie THIS class's getById method
    }

    public Order update(Order order){
        String sqlQuery = "UPDATE orders SET username = ? WHERE id = ?";
        // returns num of rows affected, NOT Order object, so we don't return jbcTemplate, just call it
        jdbcTemplate.update(sqlQuery, order.getUsername(), order.getId());
        // now we need to return the newly updated db row/object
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
