package com.wjc.codetest.product.repository;

import com.wjc.codetest.product.model.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Page<Product> findAllByCategory(String name, Pageable pageable);

    /*
       쿼리가 테이블 전체를 풀스캔하는 방식으로 실행됩니다. 데이터가 많으면 조회 속도가 느려질 수 있습니다.
       DISTINCT 연산으로 모든 row를 확인해야 하기 때문입니다.
       개선안: 만약 데이터가 많다면 따로 category 테이블 분리하여 중복이 발생하지 않도록 설계하거나,
       현 구조 유지 시 category 컬럼에 인덱스를 생성하여, 필요한 컬럼만 스캔하도록 합니다. 풀스캔 방식보다 속도가 빨라 질거라 예상 됩니다.
       또 구조화된 데이터로 반환하려면 List<Dto 타입> 으로 변경하는게 좋다고 생각합니다.
       트레이드오프로는 인덱스 생성으로 테이블에 추가 공간이 필요하고, INSERT/UPDATE 시 인덱스 유지 비용이 발생하며,
       서비스 운영 중에 DB 구조를 변경하는 것은 큰 부담이 될 수 있으므로, 설계 단계에서 적절한 DB 구조를 미리 고민하고 설계하는 것이 중요하다고 생각합니다.
     */
    @Query("SELECT DISTINCT p.category FROM Product p")
    List<String> findDistinctCategories();
}
