package com.hugo.commerce.domain.application;

import com.hugo.commerce.domain.application.command.CreateOrder;
import com.hugo.commerce.domain.fake.FakeCartItemRepository;
import com.hugo.commerce.domain.fake.FakeOrderItemRepository;
import com.hugo.commerce.domain.fake.FakeOrderRepository;
import com.hugo.commerce.domain.fake.FakeProductCategoryRepository;
import com.hugo.commerce.domain.fake.FakeProductOptionRepository;
import com.hugo.commerce.domain.fake.FakeProductRepository;
import com.hugo.commerce.domain.fake.FakeProductSectionRepository;
import com.hugo.commerce.domain.fixture.OrderFixture;
import com.hugo.commerce.domain.fixture.ProductFixture;
import com.hugo.commerce.domain.fixture.ProductOptionFixture;
import com.hugo.commerce.domain.model.CartItem;
import com.hugo.commerce.domain.model.OrderStatus;
import com.hugo.commerce.support.PageParam;
import com.hugo.commerce.support.error.CoreException;
import com.hugo.commerce.support.error.ErrorType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderServiceTest {

    private OrderService orderService;
    private FakeCartItemRepository cartItemRepository;
    private FakeOrderRepository orderRepository;
    private FakeOrderItemRepository orderItemRepository;
    private FakeProductRepository productRepository;
    private FakeProductOptionRepository productOptionRepository;

    @BeforeEach
    void setUp() {
        cartItemRepository = new FakeCartItemRepository();
        orderRepository = new FakeOrderRepository();
        orderItemRepository = new FakeOrderItemRepository();
        productRepository = new FakeProductRepository();
        productOptionRepository = new FakeProductOptionRepository();
        AtomicLong idSequence = new AtomicLong(100);

        var productFinder = new ProductFinder(
            productRepository,
            new FakeProductCategoryRepository(),
            productOptionRepository,
            new FakeProductSectionRepository()
        );
        var cartFinder = new CartFinder(cartItemRepository, productFinder);
        var cartManager = new CartManager(idSequence::getAndIncrement, cartItemRepository);
        var orderFinder = new OrderFinder(orderRepository, orderItemRepository);
        var orderManager = new OrderManager(idSequence::getAndIncrement, orderRepository, orderItemRepository, cartManager);
        orderService = new OrderService(cartFinder, orderFinder, orderManager);
    }

    @Nested
    @DisplayName("getOrders")
    class GetOrders {

        @Test
        @DisplayName("유저의 주문 목록 반환")
        void returnsOrders_whenUserHasOrders() {
            // given
            orderRepository.save(OrderFixture.create(1L, 42L));
            orderRepository.save(OrderFixture.create(2L, 42L));

            // when
            var result = orderService.getOrders(42L, new PageParam(null, 10));

            // then
            assertThat(result.content()).hasSize(2);
        }

        @Test
        @DisplayName("주문이 없으면 빈 목록 반환")
        void returnsEmptyList_whenNoOrders() {
            // when
            var result = orderService.getOrders(42L, new PageParam(null, 10));

            // then
            assertThat(result.content()).isEmpty();
        }

    }

    @Nested
    @DisplayName("getOrderDetail")
    class GetOrderDetail {

        @Test
        @DisplayName("주문 상세 반환")
        void returnsOrderDetail_whenOrderExists() {
            // given
            orderRepository.save(OrderFixture.create(1L, 42L));

            // when
            var result = orderService.getOrderDetail(42L, 1L);

            // then
            assertThat(result.id()).isEqualTo(1L);
        }

        @Test
        @DisplayName("다른 유저의 주문 조회 시 NOT_FOUND 예외 발생")
        void throwsNotFound_whenOrderBelongsToAnotherUser() {
            // given
            orderRepository.save(OrderFixture.create(1L, 99L));

            // when & then
            assertThatThrownBy(() -> orderService.getOrderDetail(42L, 1L))
                .isInstanceOf(CoreException.class)
                .satisfies(e -> assertThat(((CoreException) e).getErrorType()).isEqualTo(ErrorType.NOT_FOUND));
        }

    }

    @Nested
    @DisplayName("createOrder")
    class CreateOrder {

        @Test
        @DisplayName("주문 생성 성공 시 장바구니 아이템 삭제")
        void createsOrderAndRemovesCartItems() {
            // given
            productRepository.save(ProductFixture.create(1L));
            productOptionRepository.save(1L, ProductOptionFixture.create(10L, 1L));
            cartItemRepository.save(new CartItem(1L, 42L, 1L, 10L, 2));
            var command = new com.hugo.commerce.domain.application.command.CreateOrder(List.of(1L), OrderFixture.defaultAddress());

            // when
            var orderId = orderService.createOrder(42L, command);

            // then
            assertThat(orderRepository.findById(orderId)).isPresent();
            assertThat(cartItemRepository.findByUserId(42L)).isEmpty();
        }

        @Test
        @DisplayName("선택한 아이템의 상품이 비활성화되면 PRODUCT_UNAVAILABLE 예외 발생")
        void throwsProductUnavailable_whenProductIsInactive() {
            // given
            cartItemRepository.save(new CartItem(1L, 42L, 1L, 999L, 2)); // 존재하지 않는 옵션 → assembleCart에서 필터링
            var command = new com.hugo.commerce.domain.application.command.CreateOrder(List.of(1L), OrderFixture.defaultAddress());

            // when & then
            assertThatThrownBy(() -> orderService.createOrder(42L, command))
                .isInstanceOf(CoreException.class)
                .satisfies(e -> assertThat(((CoreException) e).getErrorType()).isEqualTo(ErrorType.PRODUCT_UNAVAILABLE));
        }

        @Test
        @DisplayName("재고 부족 시 INSUFFICIENT_STOCK 예외 발생")
        void throwsInsufficientStock_whenStockIsInsufficient() {
            // given
            productRepository.save(ProductFixture.create(1L));
            productOptionRepository.save(1L, ProductOptionFixture.create(10L, 1L)); // stockQuantity = 100
            cartItemRepository.save(new CartItem(1L, 42L, 1L, 10L, 999));
            var command = new com.hugo.commerce.domain.application.command.CreateOrder(List.of(1L), OrderFixture.defaultAddress());

            // when & then
            assertThatThrownBy(() -> orderService.createOrder(42L, command))
                .isInstanceOf(CoreException.class)
                .satisfies(e -> assertThat(((CoreException) e).getErrorType()).isEqualTo(ErrorType.INSUFFICIENT_STOCK));
        }

    }

    @Nested
    @DisplayName("cancelOrder")
    class CancelOrder {

        @Test
        @DisplayName("CREATED 상태의 주문 취소 성공")
        void cancelsOrder_whenStatusIsCreated() {
            // given
            orderRepository.save(OrderFixture.create(1L, 42L));

            // when
            orderService.cancelOrder(42L, 1L);

            // then
            assertThat(orderRepository.findById(1L).get().status()).isEqualTo(OrderStatus.CANCELLED);
        }

        @Test
        @DisplayName("CREATED 이후 상태에서는 ORDER_NOT_CANCELLABLE 예외 발생")
        void throwsOrderNotCancellable_whenOrderIsNotCancellable() {
            // given
            orderRepository.save(OrderFixture.paid(1L, 42L));

            // when & then
            assertThatThrownBy(() -> orderService.cancelOrder(42L, 1L))
                .isInstanceOf(CoreException.class)
                .satisfies(e -> assertThat(((CoreException) e).getErrorType()).isEqualTo(ErrorType.ORDER_NOT_CANCELLABLE));
        }

        @Test
        @DisplayName("다른 유저의 주문 취소 시 NOT_FOUND 예외 발생")
        void throwsNotFound_whenOrderBelongsToAnotherUser() {
            // given
            orderRepository.save(OrderFixture.create(1L, 99L));

            // when & then
            assertThatThrownBy(() -> orderService.cancelOrder(42L, 1L))
                .isInstanceOf(CoreException.class)
                .satisfies(e -> assertThat(((CoreException) e).getErrorType()).isEqualTo(ErrorType.NOT_FOUND));
        }

    }

}
