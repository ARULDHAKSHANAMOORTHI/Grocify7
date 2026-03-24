package com.smartgrocery.controller;

import com.smartgrocery.service.ProductService;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Hidden
public class ProductController {

    private final ProductService productService;

    @GetMapping
    @ResponseBody
    public Object getAllProducts(@RequestParam(required = false) String keyword) {
        if (keyword != null) {
            return productService.searchProducts(keyword);
        }
        return productService.getAllActiveProducts();
    }

    @GetMapping("/{id}")
    @ResponseBody
    public Object getProduct(@PathVariable Long id) {
        return productService.getProductById(id);
    }
}
