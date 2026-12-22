package org.example.controllers;

import org.apache.coyote.Response;
import org.example.daos.ProductDao;
import org.example.models.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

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
        // query for product based on provided id
        Product product = productDao.getById(id);
        // check if product actually exists, throw exception if it doesn't
        if (product == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }
        // return product only if valid
        return product;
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
        // attempt to update db based on "new" product, but could return null if id doesn't exist
        // null potentially comes from getById method in DAO
        Product updated = productDao.update(product);
        if (updated == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }
        return updated;
    }

    // delete product
    @DeleteMapping(path = "/{id}")
    public int delete(@PathVariable int id){
        int rowsAffected = productDao.delete(id);
        if (rowsAffected == 0){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }
        return rowsAffected; // if 1 or more rows are returned, delete was successful
    }

}
