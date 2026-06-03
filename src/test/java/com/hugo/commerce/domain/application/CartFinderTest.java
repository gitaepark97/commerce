package com.hugo.commerce.domain.application;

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

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CartFinderTest {

    private CartFinder cartFinder;
    private FakeCartItemRepository cartItemRepository;
    private FakeProductRepository productRepository;
    private FakeProductOptionRepository productOptionRepository;

    @BeforeEach
    void setUp() {
        cartItemRepository = new FakeCartItemRepository();
        productRepository = new FakeProductRepository();
        productOptionRepository = new FakeProductOptionRepository();
        var productFinder = new ProductFinder(
            productRepository,
            new FakeProductCategoryRepository(),
            productOptionRepository,
            new FakeProductSectionRepository()
        );
        cartFinder = new CartFinder(cartItemRepository, productFinder);
    }

    @Nested
    @DisplayName("findCartItem")
    class FindCartItem {

        @Test
        @DisplayName("ID와 유저 ID로 장바구니 아이템 단건 반환")
        void returnsCartItem_whenExists() {
            // given
            cartItemRepository.save(new CartItem(1L, 10L, 100L, 200L, 3));

            // when
            CartItem result = cartFinder.findCartItem(10L, 1L);

            // then
            assertThat(result.id()).isEqualTo(1L);
            assertThat(result.userId()).isEqualTo(10L);
        }

        @Test
        @DisplayName("다른 유저의 아이템 조회 시 NOT_FOUND 예외 발생")
        void throwsNotFound_whenCartItemBelongsToAnotherUser() {
            // given
            cartItemRepository.save(new CartItem(1L, 10L, 100L, 200L, 3));

            // when & then
            assertThatThrownBy(() -> cartFinder.findCartItem(99L, 1L))
                .isInstanceOf(CoreException.class)
                .satisfies(e -> assertThat(((CoreException) e).getErrorType()).isEqualTo(ErrorType.NOT_FOUND));
        }

        @Test
        @DisplayName("존재하지 않는 아이템 ID로 조회 시 NOT_FOUND 예외 발생")
        void throwsNotFound_whenCartItemDoesNotExist() {
            // when & then
            assertThatThrownBy(() -> cartFinder.findCartItem(10L, 999L))
                .isInstanceOf(CoreException.class)
                .satisfies(e -> assertThat(((CoreException) e).getErrorType()).isEqualTo(ErrorType.NOT_FOUND));
        }

    }

    @Nested
    @DisplayName("findCart")
    class FindCart {

        @Test
        @DisplayName("유저 ID로 장바구니 조회 시 활성 옵션 아이템만 포함")
        void returnsCart_withActiveOptionsOnly() {
            // given
            productRepository.save(ProductFixture.create(100L));
            productOptionRepository.save(100L, ProductOptionFixture.create(200L, 100L));
            cartItemRepository.save(new CartItem(1L, 10L, 100L, 200L, 1));
            cartItemRepository.save(new CartItem(2L, 10L, 100L, 999L, 1)); // 삭제된 옵션

            // when
            var result = cartFinder.findCart(10L);

            // then
            assertThat(result.items()).hasSize(1);
            assertThat(result.items().getFirst().id()).isEqualTo(1L);
        }

        @Test
        @DisplayName("장바구니가 비어있으면 빈 목록 반환")
        void returnsEmptyCart_whenCartIsEmpty() {
            // when
            var result = cartFinder.findCart(10L);

            // then
            assertThat(result.items()).isEmpty();
        }

    }

    @Nested
    @DisplayName("findCartItems")
    class FindCartItems {

        @Test
        @DisplayName("ID 목록으로 해당 아이템만 반환")
        void returnsCartItems_whenCartItemIdsProvided() {
            // given
            productRepository.save(ProductFixture.create(100L));
            productOptionRepository.save(100L, ProductOptionFixture.create(200L, 100L));
            productOptionRepository.save(100L, ProductOptionFixture.create(201L, 100L));
            cartItemRepository.save(new CartItem(1L, 10L, 100L, 200L, 1));
            cartItemRepository.save(new CartItem(2L, 10L, 100L, 201L, 2));

            // when
            var result = cartFinder.findCartItems(10L, List.of(1L, 2L));

            // then
            assertThat(result).hasSize(2);
        }

        @Test
        @DisplayName("다른 유저의 아이템이 포함되면 NOT_FOUND 예외 발생")
        void throwsNotFound_whenAnyItemBelongsToAnotherUser() {
            // given
            cartItemRepository.save(new CartItem(1L, 10L, 100L, 200L, 1));
            cartItemRepository.save(new CartItem(2L, 99L, 100L, 201L, 2));

            // when & then
            assertThatThrownBy(() -> cartFinder.findCartItems(10L, List.of(1L, 2L)))
                .isInstanceOf(CoreException.class)
                .satisfies(e -> assertThat(((CoreException) e).getErrorType()).isEqualTo(ErrorType.NOT_FOUND));
        }

    }

}
