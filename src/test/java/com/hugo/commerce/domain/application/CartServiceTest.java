package com.hugo.commerce.domain.application;

import com.hugo.commerce.domain.application.command.AddCartItem;
import com.hugo.commerce.domain.application.command.ModifyCartItem;
import com.hugo.commerce.domain.fake.FakeCartItemRepository;
import com.hugo.commerce.domain.fake.FakeProductCategoryRepository;
import com.hugo.commerce.domain.fake.FakeProductOptionRepository;
import com.hugo.commerce.domain.fake.FakeProductRepository;
import com.hugo.commerce.domain.fake.FakeProductSectionRepository;
import com.hugo.commerce.domain.fixture.ProductFixture;
import com.hugo.commerce.domain.fixture.ProductOptionFixture;
import com.hugo.commerce.domain.model.CartItem;
import com.hugo.commerce.support.error.CoreException;
import com.hugo.commerce.support.error.ErrorType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CartServiceTest {

    private CartService cartService;
    private FakeCartItemRepository cartItemRepository;
    private FakeProductRepository productRepository;
    private FakeProductOptionRepository productOptionRepository;

    @BeforeEach
    void setUp() {
        cartItemRepository = new FakeCartItemRepository();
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
        cartService = new CartService(cartFinder, cartManager, productFinder);
    }

    @Nested
    @DisplayName("getCart")
    class GetCart {

        @Test
        @DisplayName("유저의 장바구니 반환")
        void returnsCart_whenUserHasItems() {
            // given
            productRepository.save(ProductFixture.create(1L));
            productOptionRepository.save(1L, ProductOptionFixture.create(10L, 1L));
            cartItemRepository.save(new CartItem(1L, 42L, 1L, 10L, 2));

            // when
            var result = cartService.getCart(42L);

            // then
            assertThat(result.items()).hasSize(1);
            assertThat(result.items().getFirst().id()).isEqualTo(1L);
        }

        @Test
        @DisplayName("삭제된 옵션의 아이템은 제외")
        void excludesItems_whenOptionNoLongerExists() {
            // given
            cartItemRepository.save(new CartItem(1L, 42L, 1L, 999L, 2)); // 존재하지 않는 옵션

            // when
            var result = cartService.getCart(42L);

            // then
            assertThat(result.items()).isEmpty();
        }

        @Test
        @DisplayName("장바구니가 비어있으면 빈 목록 반환")
        void returnsEmptyCart_whenNoItems() {
            // when
            var result = cartService.getCart(42L);

            // then
            assertThat(result.items()).isEmpty();
        }

    }

    @Nested
    @DisplayName("addCartItem")
    class AddCartItem {

        @Test
        @DisplayName("새 아이템 추가")
        void addsNewItem_whenOptionNotInCart() {
            // given
            productRepository.save(ProductFixture.create(1L));
            productOptionRepository.save(1L, ProductOptionFixture.create(10L, 1L));

            // when
            cartService.addCartItem(42L, new com.hugo.commerce.domain.application.command.AddCartItem(10L, 3));

            // then
            assertThat(cartItemRepository.findByUserId(42L)).hasSize(1);
            assertThat(cartItemRepository.findByUserId(42L).getFirst().quantity()).isEqualTo(3);
        }

        @Test
        @DisplayName("같은 옵션이 이미 있으면 기존 수량에 합산")
        void mergesQuantity_whenSameOptionExists() {
            // given
            productRepository.save(ProductFixture.create(1L));
            productOptionRepository.save(1L, ProductOptionFixture.create(10L, 1L));
            cartItemRepository.save(new CartItem(1L, 42L, 1L, 10L, 3));

            // when
            cartService.addCartItem(42L, new com.hugo.commerce.domain.application.command.AddCartItem(10L, 2));

            // then
            assertThat(cartItemRepository.findByUserId(42L)).hasSize(1);
            assertThat(cartItemRepository.findByUserId(42L).getFirst().quantity()).isEqualTo(5);
        }

        @Test
        @DisplayName("기존 수량 포함 재고 초과 시 INSUFFICIENT_STOCK 예외 발생")
        void throwsInsufficientStock_whenTotalQuantityExceedsStock() {
            // given
            productRepository.save(ProductFixture.create(1L));
            productOptionRepository.save(1L, ProductOptionFixture.create(10L, 1L)); // stockQuantity = 100
            cartItemRepository.save(new CartItem(1L, 42L, 1L, 10L, 98));

            // when & then
            assertThatThrownBy(() -> cartService.addCartItem(42L, new com.hugo.commerce.domain.application.command.AddCartItem(10L, 5)))
                .isInstanceOf(CoreException.class)
                .satisfies(e -> assertThat(((CoreException) e).getErrorType()).isEqualTo(ErrorType.INSUFFICIENT_STOCK));
        }

        @Test
        @DisplayName("존재하지 않는 옵션 추가 시 NOT_FOUND 예외 발생")
        void throwsNotFound_whenOptionDoesNotExist() {
            // when & then
            assertThatThrownBy(() -> cartService.addCartItem(42L, new com.hugo.commerce.domain.application.command.AddCartItem(999L, 1)))
                .isInstanceOf(CoreException.class)
                .satisfies(e -> assertThat(((CoreException) e).getErrorType()).isEqualTo(ErrorType.NOT_FOUND));
        }

        @Test
        @DisplayName("INACTIVE 상품 옵션 추가 시 PRODUCT_UNAVAILABLE 예외 발생")
        void throwsProductUnavailable_whenProductIsInactive() {
            // given
            productRepository.save(ProductFixture.inactive(1L));
            productOptionRepository.save(1L, ProductOptionFixture.create(10L, 1L));

            // when & then
            assertThatThrownBy(() -> cartService.addCartItem(42L, new com.hugo.commerce.domain.application.command.AddCartItem(10L, 1)))
                .isInstanceOf(CoreException.class)
                .satisfies(e -> assertThat(((CoreException) e).getErrorType()).isEqualTo(ErrorType.PRODUCT_UNAVAILABLE));
        }

    }

    @Nested
    @DisplayName("modifyCartItem")
    class ModifyCartItem {

        @Test
        @DisplayName("장바구니 아이템 수량 수정")
        void modifiesQuantity_whenItemExists() {
            // given
            productRepository.save(ProductFixture.create(1L));
            productOptionRepository.save(1L, ProductOptionFixture.create(10L, 1L));
            cartItemRepository.save(new CartItem(1L, 42L, 1L, 10L, 2));

            // when
            cartService.modifyCartItem(42L, new com.hugo.commerce.domain.application.command.ModifyCartItem(1L, 5));

            // then
            assertThat(cartItemRepository.findByUserId(42L).getFirst().quantity()).isEqualTo(5);
        }

        @Test
        @DisplayName("재고 초과 수량으로 수정 시 INSUFFICIENT_STOCK 예외 발생")
        void throwsInsufficientStock_whenQuantityExceedsStock() {
            // given
            productRepository.save(ProductFixture.create(1L));
            productOptionRepository.save(1L, ProductOptionFixture.create(10L, 1L)); // stockQuantity = 100
            cartItemRepository.save(new CartItem(1L, 42L, 1L, 10L, 1));

            // when & then
            assertThatThrownBy(() -> cartService.modifyCartItem(42L, new com.hugo.commerce.domain.application.command.ModifyCartItem(1L, 999)))
                .isInstanceOf(CoreException.class)
                .satisfies(e -> assertThat(((CoreException) e).getErrorType()).isEqualTo(ErrorType.INSUFFICIENT_STOCK));
        }

        @Test
        @DisplayName("다른 유저의 아이템 수정 시 NOT_FOUND 예외 발생")
        void throwsNotFound_whenItemBelongsToAnotherUser() {
            // given
            cartItemRepository.save(new CartItem(1L, 99L, 1L, 10L, 2));

            // when & then
            assertThatThrownBy(() -> cartService.modifyCartItem(42L, new com.hugo.commerce.domain.application.command.ModifyCartItem(1L, 3)))
                .isInstanceOf(CoreException.class)
                .satisfies(e -> assertThat(((CoreException) e).getErrorType()).isEqualTo(ErrorType.NOT_FOUND));
        }

    }

    @Nested
    @DisplayName("removeCartItem")
    class RemoveCartItem {

        @Test
        @DisplayName("장바구니 아이템 삭제")
        void removesItem_whenItemExists() {
            // given
            cartItemRepository.save(new CartItem(1L, 42L, 1L, 10L, 2));

            // when
            cartService.removeCartItem(42L, 1L);

            // then
            assertThat(cartItemRepository.findByUserId(42L)).isEmpty();
        }

        @Test
        @DisplayName("다른 유저의 아이템 삭제 시 NOT_FOUND 예외 발생")
        void throwsNotFound_whenItemBelongsToAnotherUser() {
            // given
            cartItemRepository.save(new CartItem(1L, 99L, 1L, 10L, 2));

            // when & then
            assertThatThrownBy(() -> cartService.removeCartItem(42L, 1L))
                .isInstanceOf(CoreException.class)
                .satisfies(e -> assertThat(((CoreException) e).getErrorType()).isEqualTo(ErrorType.NOT_FOUND));
        }

    }

}
