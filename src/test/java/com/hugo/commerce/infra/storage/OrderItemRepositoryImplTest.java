package com.hugo.commerce.infra.storage;

import com.hugo.commerce.domain.model.OrderItem;
import com.hugo.commerce.domain.port.OrderItemRepository;
import com.hugo.commerce.infra.storage.fixture.OrderEntityFixture;
import com.hugo.commerce.infra.storage.fixture.OrderItemEntityFixture;
import com.hugo.commerce.infra.storage.repository.OrderJpaRepository;
import com.hugo.commerce.infra.storage.repository.OrderItemJpaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@RepositoryTest
class OrderItemRepositoryImplTest {

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private OrderItemJpaRepository orderItemJpaRepository;

    @Autowired
    private OrderJpaRepository orderJpaRepository;

    @Nested
    @DisplayName("findByOrderId")
    class FindByOrderId {

        @Test
        @DisplayName("주문 ID로 주문 아이템 목록 반환")
        void returnsItemsForOrder() {
            // given
            orderJpaRepository.save(OrderEntityFixture.created(1L, 10L));
            orderItemJpaRepository.save(OrderItemEntityFixture.create(1L, 1L));
            orderItemJpaRepository.save(OrderItemEntityFixture.create(2L, 1L));

            // when
            List<OrderItem> result = orderItemRepository.findByOrderId(1L);

            // then
            assertThat(result).hasSize(2);
            assertThat(result).extracting(OrderItem::orderId).containsOnly(1L);
        }

        @Test
        @DisplayName("다른 주문의 아이템은 조회 제외")
        void excludesItemsFromOtherOrders() {
            // given
            orderJpaRepository.save(OrderEntityFixture.created(1L, 10L));
            orderJpaRepository.save(OrderEntityFixture.created(2L, 10L));
            orderItemJpaRepository.save(OrderItemEntityFixture.create(1L, 1L));
            orderItemJpaRepository.save(OrderItemEntityFixture.create(2L, 2L));

            // when
            List<OrderItem> result = orderItemRepository.findByOrderId(1L);

            // then
            assertThat(result).hasSize(1);
            assertThat(result.getFirst().id()).isEqualTo(1L);
        }

    }

    @Nested
    @DisplayName("saveAll")
    class SaveAll {

        @Test
        @DisplayName("주문 아이템 일괄 저장")
        void persistsAllItems() {
            // given
            orderJpaRepository.save(OrderEntityFixture.created(1L, 10L));
            var item1 = OrderItemEntityFixture.create(1L, 1L).toDomain();
            var item2 = OrderItemEntityFixture.create(2L, 1L).toDomain();

            // when
            List<OrderItem> result = orderItemRepository.saveAll(List.of(item1, item2));

            // then
            assertThat(result).hasSize(2);
            assertThat(orderItemRepository.findByOrderId(1L)).hasSize(2);
        }

    }

}
