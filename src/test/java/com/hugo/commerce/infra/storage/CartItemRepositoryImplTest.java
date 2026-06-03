package com.hugo.commerce.infra.storage;

import com.hugo.commerce.domain.model.CartItem;
import com.hugo.commerce.domain.port.CartItemRepository;
import com.hugo.commerce.infra.storage.entity.BaseEntity;
import com.hugo.commerce.infra.storage.entity.EntityStatus;
import com.hugo.commerce.infra.storage.fixture.CartItemEntityFixture;
import com.hugo.commerce.infra.storage.repository.CartItemJpaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@RepositoryTest
class CartItemRepositoryImplTest {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private CartItemJpaRepository cartItemJpaRepository;

    @Nested
    @DisplayName("findById")
    class FindById {

        @Test
        @DisplayName("ID로 ACTIVE 아이템 단건 조회")
        void returnsActiveItem() {
            // given
            cartItemJpaRepository.save(CartItemEntityFixture.active(1L, 10L, 200L));

            // when
            Optional<CartItem> result = cartItemRepository.findById(1L);

            // then
            assertThat(result).isPresent();
            assertThat(result.get().id()).isEqualTo(1L);
        }

        @Test
        @DisplayName("DELETED 아이템은 단건 조회에서 제외")
        void returnsEmpty_whenDeleted() {
            // given
            cartItemJpaRepository.save(CartItemEntityFixture.deleted(1L, 10L));

            // when
            Optional<CartItem> result = cartItemRepository.findById(1L);

            // then
            assertThat(result).isEmpty();
        }

    }

    @Nested
    @DisplayName("findByIds")
    class FindByIds {

        @Test
        @DisplayName("ID 목록으로 ACTIVE 아이템 목록 조회")
        void returnsActiveItems() {
            // given
            cartItemJpaRepository.save(CartItemEntityFixture.active(1L, 10L, 200L));
            cartItemJpaRepository.save(CartItemEntityFixture.active(2L, 10L, 201L));
            cartItemJpaRepository.save(CartItemEntityFixture.deleted(3L, 10L));

            // when
            List<CartItem> result = cartItemRepository.findByIds(List.of(1L, 2L, 3L));

            // then
            assertThat(result).hasSize(2);
            assertThat(result).extracting(CartItem::id).containsExactlyInAnyOrder(1L, 2L);
        }

    }

    @Nested
    @DisplayName("findByUserId")
    class FindByUserId {

        @Test
        @DisplayName("유저 ID로 ACTIVE 아이템 목록 반환")
        void returnsActiveItems() {
            // given
            cartItemJpaRepository.save(CartItemEntityFixture.active(1L, 10L, 200L));
            cartItemJpaRepository.save(CartItemEntityFixture.active(2L, 10L, 201L));
            cartItemJpaRepository.save(CartItemEntityFixture.active(3L, 99L, 200L));

            // when
            List<CartItem> result = cartItemRepository.findByUserId(10L);

            // then
            assertThat(result).hasSize(2);
            assertThat(result).extracting(CartItem::userId).containsOnly(10L);
        }

        @Test
        @DisplayName("DELETED 아이템은 목록 조회에서 제외")
        void excludesDeletedItems() {
            // given
            cartItemJpaRepository.save(CartItemEntityFixture.active(1L, 10L, 200L));
            cartItemJpaRepository.save(CartItemEntityFixture.deleted(2L, 10L));

            // when
            List<CartItem> result = cartItemRepository.findByUserId(10L);

            // then
            assertThat(result).hasSize(1);
            assertThat(result.getFirst().id()).isEqualTo(1L);
        }

    }

    @Nested
    @DisplayName("findByUserIdAndProductOptionId")
    class FindByUserIdAndProductOptionId {

        @Test
        @DisplayName("유저 ID와 옵션 ID로 ACTIVE 아이템 단건 조회")
        void returnsActiveItem() {
            // given
            cartItemJpaRepository.save(CartItemEntityFixture.active(1L, 10L, 200L));

            // when
            Optional<CartItem> result = cartItemRepository.findByUserIdAndProductOptionId(10L, 200L);

            // then
            assertThat(result).isPresent();
            assertThat(result.get().productOptionId()).isEqualTo(200L);
        }

    }

    @Nested
    @DisplayName("save")
    class Save {

        @Test
        @DisplayName("장바구니 아이템 저장")
        void persistsCartItem() {
            // given
            var cartItem = new CartItem(1L, 10L, 100L, 200L, 3);

            // when
            CartItem result = cartItemRepository.save(cartItem);

            // then
            assertThat(result.id()).isEqualTo(1L);
            assertThat(cartItemRepository.findById(1L)).isPresent();
        }

    }

    @Nested
    @DisplayName("deleteById")
    class DeleteById {

        @Test
        @DisplayName("단건 삭제 시 DELETED 상태로 변경")
        void softDeletesItem() {
            // given
            cartItemJpaRepository.save(CartItemEntityFixture.active(1L, 10L, 200L));

            // when
            cartItemRepository.deleteById(1L);

            // then
            assertThat(cartItemRepository.findById(1L)).isEmpty();
            assertThat(cartItemJpaRepository.findById(1L))
                .isPresent()
                .get()
                .extracting(BaseEntity::getStatus)
                .isEqualTo(EntityStatus.DELETED);
        }

    }

    @Nested
    @DisplayName("deleteByIds")
    class DeleteByIds {

        @Test
        @DisplayName("복수 삭제 시 DELETED 상태로 변경")
        void softDeletesItems() {
            // given
            cartItemJpaRepository.save(CartItemEntityFixture.active(1L, 10L, 200L));
            cartItemJpaRepository.save(CartItemEntityFixture.active(2L, 10L, 201L));

            // when
            cartItemRepository.deleteByIds(List.of(1L, 2L));

            // then
            assertThat(cartItemRepository.findByUserId(10L)).isEmpty();
            assertThat(cartItemJpaRepository.findById(1L))
                .isPresent().get()
                .extracting(BaseEntity::getStatus).isEqualTo(EntityStatus.DELETED);
            assertThat(cartItemJpaRepository.findById(2L))
                .isPresent().get()
                .extracting(BaseEntity::getStatus).isEqualTo(EntityStatus.DELETED);
        }

    }

}
