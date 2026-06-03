package com.hugo.commerce.infra.storage;

import com.hugo.commerce.domain.model.Order;
import com.hugo.commerce.domain.model.OrderStatus;
import com.hugo.commerce.domain.port.OrderRepository;
import com.hugo.commerce.infra.storage.fixture.OrderEntityFixture;
import com.hugo.commerce.infra.storage.repository.OrderJpaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@RepositoryTest
class OrderRepositoryImplTest {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderJpaRepository orderJpaRepository;

    @Nested
    @DisplayName("findById")
    class FindById {

        @Test
        @DisplayName("ID로 주문 단건 조회")
        void returnsOrder() {
            // given
            orderJpaRepository.save(OrderEntityFixture.created(1L, 10L));

            // when
            Optional<Order> result = orderRepository.findById(1L);

            // then
            assertThat(result).isPresent();
            assertThat(result.get().id()).isEqualTo(1L);
        }

        @Test
        @DisplayName("존재하지 않는 ID로 조회 시 빈 값 반환")
        void returnsEmpty_whenNotFound() {
            // when
            Optional<Order> result = orderRepository.findById(999L);

            // then
            assertThat(result).isEmpty();
        }

    }

    @Nested
    @DisplayName("findByUserId")
    class FindByUserId {

        @Test
        @DisplayName("유저 ID로 주문 목록 반환")
        void returnsOrders() {
            // given
            orderJpaRepository.save(OrderEntityFixture.created(1L, 10L));
            orderJpaRepository.save(OrderEntityFixture.created(2L, 10L));
            orderJpaRepository.save(OrderEntityFixture.created(3L, 99L));

            // when
            List<Order> result = orderRepository.findByUserId(10L, null, 10);

            // then
            assertThat(result).hasSize(2);
            assertThat(result).extracting(Order::userId).containsOnly(10L);
        }

        @Test
        @DisplayName("limit 초과분은 Finder에서 처리하므로 limit+1 전달 시 limit+1개 반환")
        void returnsLimitPlusOne_whenMoreOrdersExist() {
            // given
            orderJpaRepository.save(OrderEntityFixture.created(1L, 10L));
            orderJpaRepository.save(OrderEntityFixture.created(2L, 10L));
            orderJpaRepository.save(OrderEntityFixture.created(3L, 10L));

            // when — Finder가 hasNext 판단을 위해 size+1을 전달하는 방식과 동일
            List<Order> result = orderRepository.findByUserId(10L, null, 3);

            // then
            assertThat(result).hasSize(3);
        }

        @Test
        @DisplayName("커서 기반 페이지네이션 적용")
        void returnsCursorPaginatedOrders() {
            // given
            orderJpaRepository.save(OrderEntityFixture.created(1L, 10L));
            orderJpaRepository.save(OrderEntityFixture.created(2L, 10L));
            orderJpaRepository.save(OrderEntityFixture.created(3L, 10L));

            // when — cursor=3이면 id < 3인 주문만 반환
            List<Order> result = orderRepository.findByUserId(10L, 3L, 10);

            // then
            assertThat(result).hasSize(2);
            assertThat(result).extracting(Order::id).containsExactly(2L, 1L);
        }

    }

    @Nested
    @DisplayName("save")
    class Save {

        @Test
        @DisplayName("주문 저장")
        void persistsOrder() {
            // given
            orderJpaRepository.save(OrderEntityFixture.created(1L, 10L));
            var order = orderRepository.findById(1L).orElseThrow();

            // when
            Order result = orderRepository.save(order.cancel());

            // then
            assertThat(result.status()).isEqualTo(OrderStatus.CANCELLED);
            assertThat(orderRepository.findById(1L).get().status()).isEqualTo(OrderStatus.CANCELLED);
        }

    }

}
