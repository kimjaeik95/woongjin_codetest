package com.wjc.codetest.product.model.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateProductRequest {
    /* Dto 폴더를 따로 만드는게 좋다고 생각합니다.
       Request DTO에 값 수정이 필요 없는데도 @Setter를 사용하고 있고, 생성자 오버로딩으로 필드 값을 초기화하고 있어 코드 가독성이 낮고 불변성이 보장되지 않고 있습니다.
       개선안: Request DTO를 불변 객체로 만들고, Setter를 제거하며, 생성자 오버로딩 대신 Lombok @Builder 사용하여 필요한 필드만 선택적으로 초기화하도록 하는게 좋다고 생각합니다.
       DTO는 읽기 전용 데이터 전달용 객체이므로 외부에서 필드를 변경할 수 없게 만드는 것이 안전하며, 생성자 오버로딩이 많아질수록 가독성과 유지보수성이 떨어지므로
       Builder 패턴으로 원하는 필드와, 불변객체, 가독성 향상, 유지보수성의 장점이 있습니다.
       트레이드오프: Builder 사용 시 Lombok 추가 메서드 작성과 Builder 패턴 학습이 필요합니다.
       현재같은 상황처럼 필드가 적으면 오히려 더 복잡해질 수 있어 팀 내 코드스타일에 맞춰 선택적으로 사용하는 부분이라고생각이 듭니다.
   */
    private String category;
    private String name;

    public CreateProductRequest(String category) {
        this.category = category;
    }

    public CreateProductRequest(String category, String name) {
        this.category = category;
        this.name = name;
    }
}

