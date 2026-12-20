package org.example.controllers;

import org.example.daos.ProductDao;
import org.example.models.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/api/products")
@PreAuthorize("hasAuthority('ADMIN')")
public class ProductController {

    // connect controller to corresponding DAO (I think)
    @Autowired
    private ProductDao productDao;

    // get all products
    // no additional path for GetMapping is required because it's already set by RequestMapping above
    @GetMapping
    @PreAuthorize("permitAll()")
    public List<Product> getAll() {
        return productDao.getAll();
    }

    // get specific product by id
    @GetMapping(path = "/{id}")
    @PreAuthorize("permitAll()")
    public Product get(@PathVariable int id){
        return productDao.getById(id);
    }

    // create new product
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@RequestBody Product product){
        return productDao.create(product);
    }

    // update existing product
    @PutMapping(path = "/{id}")
    public Product update(@PathVariable int id, @RequestBody Product product){
        product.setId(id); // make sure we're selecting the correct product
        return productDao.update(product); // then pass that product into the DAO function
    }

    // delete product
    @DeleteMapping(path = "/{id}")
    public int delete(@PathVariable int id){
        return productDao.delete(id); // then pass that product into the DAO function
    }

}
