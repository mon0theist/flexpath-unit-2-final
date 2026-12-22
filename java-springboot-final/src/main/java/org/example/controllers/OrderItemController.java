package org.example.controllers;

import org.example.daos.OrderItemDao;
import org.example.models.OrderItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/api/order-items")
@PreAuthorize("hasAuthority('ADMIN')")
public class OrderItemController {

    // connect controller to corresponding DAO
    @Autowired
    private OrderItemDao orderItemDao;

    // get all order items
    @GetMapping
    public List<OrderItem> getAll() { return orderItemDao.getAll(); }

    // get specific orderitem by id
    @GetMapping(path = "/{id}")
    public OrderItem get(@PathVariable int id){
        // query for orderitem based on provided id
        OrderItem orderItem = orderItemDao.getById(id);
        // check if orderitem actually exists, throw exception if it doesn't
        if (orderItem == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "OrderItem not found");
        }
        // return orderitem only if valid
        return orderItem;
    }

    // create new orderitem
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderItem create(@RequestBody OrderItem orderItem){
        return orderItemDao.create(orderItem);
    }

    // update existing orderitem
    @PutMapping(path = "/{id}")
    public OrderItem update(@PathVariable int id, @RequestBody OrderItem orderItem){
        orderItem.setId(id); // make sure we're selecting the correct orderitem
        // attempt to update db based on "new" orderitem, but could return null if id doesn't exist
        // null potentially comes from getById method in DAO
        OrderItem updated = orderItemDao.update(orderItem);
        if (updated == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "OrderItem not found");
        }
        // return only if valid
        return updated;
    }

    // delete orderitem
    @DeleteMapping(path = "/{id}")
    public int delete(@PathVariable int id){
        int rowsAffected = orderItemDao.delete(id);
        if (rowsAffected == 0){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "OrderItem not found");
        }
        // if 1 or more rows are returned, delete was successful
        return rowsAffected;
    }
}
