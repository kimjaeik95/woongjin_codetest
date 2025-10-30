package com.wjc.codetest.product.service;

import com.wjc.codetest.product.model.request.CreateProductRequest;
import com.wjc.codetest.product.model.request.GetProductListRequest;
import com.wjc.codetest.product.model.domain.Product;
import com.wjc.codetest.product.model.request.UpdateProductRequest;
import com.wjc.codetest.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
//  인터페이스를 만들면 확장성, 테스트 편의성, 유지보수성 향상이 있습니다.
//  단일 구현체만 존재하는 작은 프로젝트에서는 과도한 추상화가 될 수 있어 상황에 맞춰 팀 상황에서 맞춰 선택 하는게 좋다고 판단 됩니다.
public class ProductService {

    private final ProductRepository productRepository;

    /*
       단순한 생성이라 직관적이고 좋다고 생각합니다.
       하지만 필드가 많아지거나 선택적 필드가 있을 경우 Builder 패턴으로 적용을 고려할 수 있습니다.
       서비스단을 코드를 깔끔하게 유지하고싶으면 requestDto에 builder 메서드를 두어 변환하도록 하고
       직관적으로 보이고싶으면 서비스 단에 Builder 를 사용해 객체를생성해도 됩니다.
       결국 팀 내 코드 스타일과 필드 구조에 따라 정하는 문제라고 생각합니다
    */
    public Product create(CreateProductRequest dto) {
        Product product = new Product(dto.getCategory(), dto.getName());
        return productRepository.save(product);
    }

    /*
       서비스 단에서 Optional을 확인하고 다시 예외를 처리하고 있습니다. 이로 인해 서비스 단의 책임이 애매해지고, 한번 더확인하는 예외처리가 불필요합니다.
       서비스 단에서 DB 조회 결과(Optional)를 직접 다루면서 존재 여부를 중복으로 확인하고 예외를 던지는 설계 때문입니다.
       또한 지금처럼 일반 예외처리로 받게되면 클라이언트가 정확한 오류의 원인을 알 수 없습니다.
       개선안: Optional은 Repository 계층에서 반환하도록 하고, 서비스 단에서는
       orElseThrow(() -> new CustomException("product not found")를 사용해 즉시 예외를 처리합니다. 이 방식은 가독성을 높이고, 계층간 책임을 명확히 하며, 불필요한 코드를 막아줍니다.
       또 커스텀 예외 클래스를 작성해서 오류 코드와, 명확한 오류 메시지를 받을 수 있게되면 프론트 엔드와의 협업에서 상황별 UI 처리가 가능해집니다.

       트레이드오프로는 커스텀 예외 클래스를 작성하면 번거로움이 생깁니다. 따라서 작은 규모 프로젝트나 풀스택 환경에서는 작성할 필요가 없다고 생각하며,
       커스텀 예외 작성 여부는 프로젝트 규모와 협업 필요성에 따라 결정하는 것이 좋다고 생각합니다.
     */
    public Product getProductById(Long productId) {
        Optional<Product> productOptional = productRepository.findById(productId);
        if (!productOptional.isPresent()) {
            throw new RuntimeException("product not found");
        }
        return productOptional.get();
    }

    /*
      setter를 남발하고 있어 코드 가독성이 떨어지고, 불변성이 깨질 수 있습니다. 또한 의도치 않은 필드까지 변경될 가능성이 있습니다.
      개선안: 변경이 필요한 필드만 업데이트하는 update 메서드를 만들어 사용하는 것이 좋다고 생각합니다.
      예 : product.updateCategory(dto.getCategory(), dto.getName());
      이렇게 하면 원하는 필드만 변경 할 수 있게 되며, 가독성과 유지보수성이 향상 된다고 생각이 듭니다.
      트레이드오프 : 추가로 update 메서드를 작성해야 하는 번거로움이 생깁니다.
     */
    public Product update(UpdateProductRequest dto) {
        Product product = getProductById(dto.getId());
        product.setCategory(dto.getCategory());
        product.setName(dto.getName());
        Product updatedProduct = productRepository.save(product);
        return updatedProduct;

    }

    /*
       불필요하게 서비스 조회 메서드를 사용하고 있어 메서드를 타고 확인해야해 코드 가독성이 떨어지고, 서비스 책임이 불분명해집니다.
       개선안: 서비스 조회 메서드를 거치지 않고, Repository의 findById()를 사용하여 Optional 처리 후 조회된 Id 값으로 삭제하거나,
       deleteById()를 활용하여 한 줄로 삭제 처리합니다.
     */
    public void deleteById(Long productId) {
        Product product = getProductById(productId);
        productRepository.delete(product);
    }

    /*
       페이징네이션 정보를 클라이언트가 전부 결정하고 있습니다. 사용자가 임의로 큰 페이지 사이즈를 보내면 DB 조회가 느려질 수 있고, 서버 부하가 일어날수 있습니다.
       현재 PageRequest 생성 시 dto.getPage()와 dto.getSize()를 그대로 사용하고 있어, 클라이언트가 page와 size를 마음대로 조정할 수 있음.
       개선안 : page는 클라이언트에게 받아 유연하게 처리하되, 음수 값이 들어오지않게 예외처리를 하거나,  Validation 체크해 잘못된 값을 방지하고
       size는 서버에서 조회성능을 비교해 고정 값으로 설정하여 안정성을 유지하는 방식이 좋은거 같습니다.
       트레이드오프로는 클라이언트의 유연성이 제한되며, 서버에서 예외처리나 Validation 활용법을 이해해야합니다.
     */
    public Page<Product> getListByCategory(GetProductListRequest dto) {
        PageRequest pageRequest = PageRequest.of(dto.getPage(), dto.getSize(), Sort.by(Sort.Direction.ASC, "category"));
        return productRepository.findAllByCategory(dto.getCategory(), pageRequest);
    }

    /*
       메서드네이밍만 보면 Unique 하나만 있는 카테고리를 찾는건지 헷갈립니다. 중복을 제거하는거라면 네이밍 변경이 필요할거 같습니다.
     */
    public List<String> getUniqueCategories() {
        return productRepository.findDistinctCategories();
    }
}