package com.wjc.codetest.product.controller;

import com.wjc.codetest.product.model.request.CreateProductRequest;
import com.wjc.codetest.product.model.request.GetProductListRequest;
import com.wjc.codetest.product.model.domain.Product;
import com.wjc.codetest.product.model.request.UpdateProductRequest;
import com.wjc.codetest.product.model.response.ProductListResponse;
import com.wjc.codetest.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping // 현재처럼 공통 URI 사용하지 않는다면 제거하고 공통된 URI 필요하다면 예: @RequestMapping("/api/products") 사용하는게 좋다고 생각합니다.
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    /*
      RESTful API 설계 원칙은 URI에 행위를 명시하지 않습니다. HTTP 메서드 자체가 행위를 나타내므로 URI는 명사, 복수형 리소스 중심으로 작성합니다.
      하지만 RESTful API 설계 방식은 사람마다 이해와 해석이 달라 충돌한 경험이 있습니다.
      따라서 팀 내 클라이언트와 협업할 때는 서로 기준을 조율하며 일관성을 맞추는 것이 중요합니다.
     */


    // HTTP 메서드(Get)조회 행위를 나타내므로, URI에 /get/by 넣을 필요가 없습니다.
    @GetMapping(value = "/get/product/by/{productId}")
    public ResponseEntity<Product> getProductById(@PathVariable(name = "productId") Long productId){
        Product product = productService.getProductById(productId);
        return ResponseEntity.ok(product);
    }

    // HTTP 메서드(POST)가 생성 행위를 나타내므로, URI에 /create를 넣을 필요는 없습니다.
    @PostMapping(value = "/create/product")
    public ResponseEntity<Product> createProduct(@RequestBody CreateProductRequest dto){
        Product product = productService.create(dto);
        return ResponseEntity.ok(product);
    }

    /*
      URI에 /delete를 명시하여 RESTful API 설계 원칙에 어긋납니다.
      개선안: 하드 딜리트 라면 @DeleteMapping 사용
            소프트 딜리트 라면 @PatchMapping 사용하는게 좋다고 생각합니다.
     */
    @PostMapping(value = "/delete/product/{productId}")
    public ResponseEntity<Boolean> deleteProduct(@PathVariable(name = "productId") Long productId){
        productService.deleteById(productId);
        return ResponseEntity.ok(true);
    }

    /*
       URI에 /update를 명시하여 RESTful API 설계 원칙에 어긋납니다. 또  @PathVariable 없어 어떤 필드를 업데이트 할건지 알 수 없습니다.
       개선안: @PathVariable(name = "productId") 추가하고
             수정이라면 @PutMapping, 일부 수정이라면 @PatchMapping 좋다고 생각합니다.
     */
    @PostMapping(value = "/update/product")
    public ResponseEntity<Product> updateProduct(@RequestBody UpdateProductRequest dto){
        Product product = productService.update(dto);
        return ResponseEntity.ok(product);
    }

    /*
       전체 조회인데 POST를 사용하고 있고 URI /list 포함되어 RESTful API 설계 원칙에 어긋납니다.
       또한 GetMapping 변경하면 RequestBody 사용하지 않습니다.
       개선안: @GetMapping("/products") 리소스 중심으로 설정해야 합니다.
       또한 @RequestParam 변경하여 page/size는 선택적으로 받거나 서버에서 기본값을 설정하면 됩니다. (page 프론트 / size 서버)

     */
    @PostMapping(value = "/product/list")
    public ResponseEntity<ProductListResponse> getProductListByCategory(@RequestBody GetProductListRequest dto){
        Page<Product> productList = productService.getListByCategory(dto);
        return ResponseEntity.ok(new ProductListResponse(productList.getContent(), productList.getTotalPages(), productList.getTotalElements(), productList.getNumber()));
    }

    /*
      URI에 /list가 포함되어 있어 RESTful API 설계 원칙에 어긋납니다.
      개선안: 리소스 중심으로 /categories 복수형으로 표현하여 설계하는 것이 좋습니다.
     */
    @GetMapping(value = "/product/category/list")
    public ResponseEntity<List<String>> getProductListByCategory(){
        List<String> uniqueCategories = productService.getUniqueCategories();
        return ResponseEntity.ok(uniqueCategories);
    }
}