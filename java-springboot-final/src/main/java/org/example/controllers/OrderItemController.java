package org.example.controllers;

import org.example.daos.OrderItemDao;
import org.example.models.OrderItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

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

    // get orderitem by id
    @GetMapping(path = "/{id}")
    public OrderItem get(@PathVariable int id){ return orderItemDao.getById(id); }

    // create new orderitem
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderItem create(@RequestBody OrderItem orderItem){
        return orderItemDao.create(orderItem);
    }

    // update existing orderitem
    @PutMapping(path = "/{id}")
    public OrderItem update(@PathVariable int id, @RequestBody OrderItem orderItem){
        orderItem.setId(id);
        return orderItemDao.update(orderItem);
    }

    // delete orderitem
    @DeleteMapping(path = "/{id}")
    public int delete(@PathVariable int id){
        return orderItemDao.delete(id);
    }
}
