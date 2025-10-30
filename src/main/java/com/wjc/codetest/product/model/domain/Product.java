package com.wjc.codetest.product.model.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Product {
    /* JPA 사용 시, domain 네이밍보다 entity 네이밍으로 JPA 엔티티임을 명확히 구분하는 것이 좋다고 생각합니다.
     Lombok 을 사용하고 있음에도 getter 메서드와 빈생성자, 생성자를 수동으로 작성하여 코드 중복과 가독성 저하 발생하며
     @Getter 와 getter 메서드는 중복이되고 , @NoArgsConstructor, @AllArgsConstructor 사용을 활용하지 않았습니다.
     또한 @Setter 사용했지만 가급적 지향해주는게 좋다고 생각합니다. 외부에서 의도치 않게 필드 값을 수정할 수 있고 객체상태 관리가 어려워지고 불변성을 해칠 수 있기 때문입니다.
     개선안 : 코드 중복과 가독성 저하를 줄이고 유지보수성을 높이기 위해, Lombok 어노테이션(@Getter, @NoArgsConstructor, @AllArgsConstructor)을 활용하는 것이 적절하다고 판단했습니다.
     또한, 객체 상태 관리와 불변성을 위해 모든 필드에 setter를 두기보다는, 필요한 필드만 Update 메서드로 작성하는 방식이 바람직하다고 생각합니다.
     트레이드오프로는 Lombok 에대하여 알아야하며, 기존 코드 작성에대해 까먹을 수 있다고 생각합니다.
    */

    @Id
    @Column(name = "product_id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(name = "category")
    private String category;

    @Column(name = "name")
    private String name;

    protected Product() {
    }

    public Product(String category, String name) {
        this.category = category;
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public String getName() {
        return name;
    }
}
