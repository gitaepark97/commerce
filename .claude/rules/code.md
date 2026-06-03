# Code Rules

## Java 버전

**Java 25**를 기준으로 작성한다. 최신 API를 적극 활용한다.

- `List.getFirst()` / `List.getLast()` — `get(0)` / `get(size - 1)` 대신 사용
- `var` — 타입이 명확한 지역 변수에 **항상** 사용. 명시적 타입 선언과 혼용하지 않는다
- 메서드 참조(`::`) — 단일 메서드 호출 람다(`x -> x.method()`)는 메서드 참조로 작성. 체인 호출(`x -> x.a().b()`)은 람다 유지

## 메서드 네이밍

**Finder / Manager** 메서드명에 조건절(`ByXxx`)을 붙이지 않는다. 파라미터가 이미 조건을 설명한다.

```java
// ❌
findProductsByCategoryId(Long categoryId)
findCartItemsByUserId(Long userId)

// ✅
findProducts(Long categoryId)
findCartItems(Long userId)
```

### 파라미터 타입 충돌 시

같은 이름으로 오버로딩하려는 두 메서드의 파라미터 타입이 동일하면(`Long, Long` 등) Java가 구분하지 못한다.

1. **Manager 내부로 흡수** (우선) — 두 번째 조회가 write 흐름의 일부라면 외부에 노출하지 않고 Manager 안에서 처리한다.
2. **역할을 명사로 구분** — Finder에 노출이 꼭 필요하다면 `ByXxx` 대신 목적어나 역할을 이름에 추가한다.

```java
// ❌ (Long, Long) 타입 충돌로 오버로딩 불가
findCartItem(Long cartItemId, Long userId)
findCartItem(Long userId, Long productOptionId)

// ✅ 역할을 명사로 구분
findCartItem(Long userId, Long cartItemId)
findCartItemForOption(Long userId, Long productOptionId)
```

## 메서드 순서

### Service / Controller
1. 목록 조회
2. 단건 조회
3. 생성
4. 수정
5. 삭제

### Finder
1. 단건 조회
2. 목록 조회
3. `private` 메서드

### Manager
1. 생성
2. 수정
3. 삭제
4. `private` 메서드

### Repository (port)
1. 단건 조회 (`Optional` 반환)
2. 목록 조회 (`List` 반환)
3. 저장
4. 삭제

## 구현 레이어 참조

같은 패키지 내 **Finder / Manager** 클래스끼리는 서로 참조할 수 있다. 단일 트랜잭션 경계 안에서 여러 저장소를 조합해야 할 때 사용한다.

```java
// ✅ CartFinder → ProductFinder 참조 가능 (같은 구현 레이어)
class CartFinder {
    private final ProductFinder productFinder;
}

// ✅ OrderManager → CartManager 참조 가능 (단일 트랜잭션 내 삭제 포함)
class OrderManager {
    private final CartManager cartManager;
}
```

## 트랜잭션

트랜잭션은 **Finder / Manager** 클래스에 건다. Service에는 걸지 않는다.

| 클래스 유형 | 어노테이션 |
|------------|-----------|
| `*Finder` | `@Transactional(readOnly = true)` |
| `*Manager` | `@Transactional` |

## 페이지네이션

### Port 인터페이스
`cursor`와 `limit`을 원시값으로 받는다. `PageParam`은 전달하지 않는다.

```java
// ✅
List<Order> findByUserId(Long userId, Long cursor, int limit);

// ❌
Page<Order> findByUserId(Long userId, PageParam pageParam);
```

### Finder
`PageParam`을 받아 `cursor`와 `limit`을 분리해서 Repository에 전달하고, `size + 1` 패턴으로 `hasNext`를 판단해 `Page<T>`를 조립한다.

```java
Page<Order> findOrders(Long userId, PageParam pageParam) {
    var orders = orderRepository.findByUserId(userId, pageParam.cursor(), pageParam.size() + 1);
    var hasNext = orders.size() > pageParam.size();
    return new Page<>(orders.stream().limit(pageParam.size()).toList(), hasNext);
}
```

### RepositoryImpl
cursor null 여부에 따라 두 JPA 메서드로 분기한다.

```java
// ✅
var entities = cursor == null
    ? jpaRepository.findByUserId(userId, pageable)
    : jpaRepository.findByUserIdAndIdLessThan(userId, cursor, pageable);
```

## Web 레이어

### Request
- 유효성 검사 어노테이션(`@NotNull`, `@NotBlank`, `@Min` 등)을 필드에 직접 선언한다.
- 중첩 객체는 `@NotNull @Valid`를 함께 선언한다.
- `toCommand()` 또는 `toModel()` 메서드로 도메인 객체로 변환한다.

### Response
- 모든 Response 클래스는 `response/` 패키지에 별도 파일로 분리한다. Controller 내부 record 금지.
- 최상위 `from()` 메서드: `public static`
- 중첩 record의 `from()` 메서드: `static` (package-private)
- `status` 필드는 enum 타입을 직접 사용한다. `.name()`으로 String 변환하지 않는다.

```java
// ✅
public record OrderResponse(Long id, OrderStatus status) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(order.id(), order.status());
    }
}

// ❌
public record OrderResponse(Long id, String status) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(order.id(), order.status().name());
    }
}
```

## 인프라 레이어

### Entity
- `BaseEntity`를 상속한다.
- `static fromDomain()` — 도메인 객체 → 엔티티 변환
- `toDomain()` — 엔티티 → 도메인 객체 변환
- Embeddable은 `toDomain()` 메서드만 제공한다.

### RepositoryImpl
- `@Repository` + `@RequiredArgsConstructor`
- 각 메서드는 JPA 결과를 `toDomain()`으로 변환 후 반환한다.
