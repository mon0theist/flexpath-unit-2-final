package org.example.controllers;

import org.example.daos.OrderDao;
import org.example.models.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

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
        return orderDao.getById(id);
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
        return orderDao.update(order);
    }

    // delete order
    @DeleteMapping(path = "/{id}")
    public int delete(@PathVariable int id){
        return orderDao.delete(id);
    }
}
