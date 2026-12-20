package org.example.daos;

import org.example.models.Product;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Component
public class ProductDao {
    // jdbcTemplate field
    private final JdbcTemplate jdbcTemplate;

    // Constructor
    public ProductDao(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    // DAO methods

    // query/queryForObject returns either List<Order> or Order,
    // so we return jdbctemplate because that's what the method's return type is

    public List<Product> getAll(){
        String sqlQuery = "SELECT * FROM products";
        return jdbcTemplate.query(sqlQuery, this::mapToProduct);
    }

    // querying for specific id could return no rows (ie row doesn't exist)
    // this doesn't return the null that would be needed for the controller's if condition
    // instead throws a different error entirely
    // so we need to catch that error and just tell it to return null to the controller,
    // and let the controller be the one that returns the 404 error
    public Product getById(int id){
        String sqlQuery = "SELECT * FROM products WHERE id = ?";
        try {
            return jdbcTemplate.queryForObject(sqlQuery, this::mapToProduct, id);
        } catch (EmptyResultDataAccessException e) {
            return null; // return null to the Controller method which will actually return the 404
        }

    }

    // jdbcTemplate.update() returns NUMBER OF ROWS AFFECTED, which is not what the method's return type is
    // so in that case, we DO NOT return jdbcTemplate, we just call it and then return something else instead

    // Product PARAMETER is what user submitted before any db queries have taken place
    // RETURNED Product is the complete Order object/row now that it has been added to the db
    public Product create(Product product){
        String sqlQuery = "INSERT INTO products (name, price) VALUES (?, ?)";
        jdbcTemplate.update(sqlQuery, product.getName(), product.getPrice());
        // now the db has been updated, and jdbcTemplate returns num of rows affected,
        // but that's NOT what this method returns, instead we need to return the finished product
        // which has now been added to the db
        // so we have to query the db to get the new object/row that was just added
        int newId = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID();", Integer.class);
        return getById(newId);
    }

    public Product update(Product product){
        String sqlQuery = "UPDATE products SET name = ?, price = ? WHERE id = ?";
        // returns num of rows affected, NOT Product object, so we don't return jbcTemplate, just call it
        jdbcTemplate.update(sqlQuery, product.getName(), product.getPrice(), product.getId());
        // now we need to return the newly updated db row/object
        return getById(product.getId());
    }

    public int delete(int id){
        String sqlQuery = "DELETE FROM products WHERE id = ?";
        return jdbcTemplate.update(sqlQuery, id);
    }

    // mapper
    private Product mapToProduct(ResultSet rs, int rowNum) throws SQLException {
        Product product = new Product();
        product.setId(rs.getInt("id"));
        product.setName(rs.getString("name"));
        product.setPrice(rs.getBigDecimal("price"));
        return product;
    }
}
