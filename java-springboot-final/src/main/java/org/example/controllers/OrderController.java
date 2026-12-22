package org.example.controllers;

import org.example.daos.OrderDao;
import org.example.models.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/api/orders")
@PreAuthorize("hasAuthority('ADMIN')")
public class OrderController {

    // connect controller to corresponding DAO
    @Autowired
    private OrderDao orderDao;

    // get all orders
    @GetMapping
    public List<Order> getAll() { return orderDao.getAll();}

    // get specific order by id
    @GetMapping(path = "/{id}")
    public Order get(@PathVariable int id){
        // query for product based on provided id
        Order order = orderDao.getById(id);
        // check if product actually exists, throw exception if it doesn't
        if (order == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }
        // return order only if valid
        return order;
    }

    // create new order
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order create(@RequestBody Order order){
        return orderDao.create(order);
    }

    // update existing order
    @PutMapping(path = "/{id}")
    public Order update(@PathVariable int id, @RequestBody Order order){
        order.setId(id); // make sure we're selecting the correct order
        // attempt to update db based on "new" product, but could return null if id doesn't exist
        // null potentially comes from getById method in DAO
        Order updated = orderDao.update(order);
        if (updated == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }
        // return update order only if valid
        return updated;
    }

    // delete order
    @DeleteMapping(path = "/{id}")
    public int delete(@PathVariable int id){
        int rowsAffected = orderDao.delete(id);
        if (rowsAffected == 0){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }
        // return only if 1 or more rows were affected
        return rowsAffected;
    }
}
