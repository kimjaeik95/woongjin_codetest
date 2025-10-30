package com.wjc.codetest.product.model.response;

import com.wjc.codetest.product.model.domain.Product;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * <p>
 *
 * </p>
 *
 * @author : 변영우 byw1666@wjcompass.com
 * @since : 2025-10-27
 */
@Getter
@Setter
public class ProductListResponse {
    /*
      DTO 필드에 직접적으로 Product 엔티티를 사용하고 있는점이 문제라 생각합니다.
      데이터 전달용 DTO에 영속성과 관련된 엔티티를 사용하면 계층별 책임이 불분명해지고 단일원칙의 위반되며, 보안/정보 노출에대한 위험이 있습니다.
      개선안 : ProductResponse 로 엔티티 대신 데이터 변환용 DTO 추가적으로 만들어 사용합니다.
      생성자 및 Lombok 어노테이션(@NoArgsConstructor, @AllArgsConstructor, @Builder) 활용 , Setter 지양
      트레이더오프로는 ProductResponse 만드는 추가적인 코드가 필요하며, 클래스 수가 늘어나게 됩니다.
     */
    private List<Product> products;
    private int totalPages;
    private long totalElements;
    private int page;

    public ProductListResponse(List<Product> content, int totalPages, long totalElements, int number) {
        this.products = content;
        this.totalPages = totalPages;
        this.totalElements = totalElements;
        this.page = number;
    }
}
