package com.bhargav.ecom_proj.Controller;

import com.bhargav.ecom_proj.Model.Product;
import com.bhargav.ecom_proj.Service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class ProductController {

    @Autowired
    ProductService service;

    @RequestMapping("/")
    public String greet(){
        return "Hello World !";
    }

    @RequestMapping("/products")
    public ResponseEntity< List<Product> >getAllProducts(){
        return new ResponseEntity<>(service.getAllProducts(), HttpStatus.OK) ;
    }

    @RequestMapping("/product/{id}")
    public ResponseEntity<Product> getProductByID(@PathVariable int id){
        Product prod=service.getProductByID(id);
        if (prod!=null){
            return new ResponseEntity<>(prod,HttpStatus.OK);
        }else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/product")
    public ResponseEntity<?> addProduct(@RequestPart Product product,
                                        @RequestPart MultipartFile imageFile){
        System.out.println(product);
        try{
            Product product1= service.addProduct(product,imageFile);
            return new ResponseEntity<>(product1,HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/product/{productId}/image")
    public ResponseEntity<byte[]> getImageByProductId(@PathVariable int productId){
        Product product=service.getProductByID(productId);
        byte[] imageFile=product.getImageData();

        return ResponseEntity.ok().contentType(MediaType.valueOf(product.getImageType())).body(imageFile);
    }

    @PutMapping("/product/{id}")
    public ResponseEntity<String> updateProductById( @PathVariable int id,@RequestPart Product product,
                                                     @RequestPart MultipartFile imageFile){
        Product product1= null;
        try {
            product1 = service.updateProductById(id,product,imageFile);
        } catch (IOException e) {
            return new ResponseEntity<>("Failed To Update",HttpStatus.BAD_REQUEST);
        }
        if (product1!=null){
            return new ResponseEntity<>("Product Updated Succesfully",HttpStatus.OK);
        }else {
            return new ResponseEntity<>("Failed To Update",HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/product/{id}")
    public ResponseEntity<String> deleteProductById(@PathVariable int id){
        Product product=service.getProductByID(id);

        if (product!= null){
            service.deleteProductById(id);
            return new ResponseEntity<>("Deleted Successfully",HttpStatus.OK);
        }else {
            return new ResponseEntity<>("Product Not Found",HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/products/search")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam String keyword){
        System.out.println("Searching with "+keyword);
            List<Product> products = service.searchProducts(keyword);

            return new ResponseEntity<>(products,HttpStatus.OK);
    }
}
