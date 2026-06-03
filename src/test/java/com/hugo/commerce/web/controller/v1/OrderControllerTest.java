package com.hugo.commerce.web.controller.v1;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hugo.commerce.domain.application.OrderService;
import com.hugo.commerce.domain.fixture.OrderFixture;
import com.hugo.commerce.domain.model.OrderDetail;
import com.hugo.commerce.domain.model.OrderItem;
import com.hugo.commerce.support.Page;
import com.hugo.commerce.support.auth.UserArgumentResolver;
import com.hugo.commerce.support.error.CoreException;
import com.hugo.commerce.support.error.ErrorType;
import com.hugo.commerce.web.controller.RestDocsSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.*;
import static org.springframework.restdocs.payload.PayloadDocumentation.*;
import static org.springframework.restdocs.request.RequestDocumentation.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OrderControllerTest extends RestDocsSupport {

    private final OrderService orderService = mock(OrderService.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected Object initController() {
        return new OrderController(orderService);
    }

    @Override
    protected List<HandlerMethodArgumentResolver> argumentResolvers() {
        return List.of(new UserArgumentResolver());
    }

    @Nested
    @DisplayName("GET /api/v1/orders")
    class GetOrders {

        @Test
        @DisplayName("주문 목록 조회 성공")
        void returnsOrders_whenUserExists() throws Exception {
            // given
            var orders = List.of(OrderFixture.create(1L, 1L), OrderFixture.create(2L, 1L));
            when(orderService.getOrders(eq(1L), any())).thenReturn(new Page<>(orders, false));

            // when
            var result = mockMvc.perform(get("/api/v1/orders")
                .header(UserArgumentResolver.USER_ID_HEADER, "1"));

            // then
            result.andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("SUCCESS"))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.content.length()").value(2))
                .andExpect(jsonPath("$.data.hasNext").value(false))
                .andDo(document("orders/list",
                    queryParameters(
                        parameterWithName("cursor").optional().description("커서 (마지막 주문 ID)"),
                        parameterWithName("size").optional().description("페이지 크기 (기본값: 10, 최대: 100)")
                    ),
                    responseFields(
                        fieldWithPath("result").description("결과 유형"),
                        fieldWithPath("data.content[]").description("주문 목록"),
                        fieldWithPath("data.content[].id").description("주문 ID"),
                        fieldWithPath("data.content[].name").description("주문명"),
                        fieldWithPath("data.content[].totalPrice").description("총 금액"),
                        fieldWithPath("data.content[].status").description("주문 상태 (CREATED, PAID, SHIPPING, DELIVERED, CANCELLED)"),
                        fieldWithPath("data.hasNext").description("다음 페이지 존재 여부"),
                        fieldWithPath("error").optional().ignored()
                    )
                ));
        }

        @Test
        @DisplayName("주문이 없으면 빈 목록 반환")
        void returnsEmptyList_whenNoOrders() throws Exception {
            // given
            when(orderService.getOrders(eq(1L), any())).thenReturn(new Page<>(List.of(), false));

            // when & then
            mockMvc.perform(get("/api/v1/orders")
                    .header(UserArgumentResolver.USER_ID_HEADER, "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").isEmpty());
        }

        @Test
        @DisplayName("인증 헤더 없으면 401 반환")
        void returnsUnauthorized_whenUserHeaderMissing() throws Exception {
            // when & then
            mockMvc.perform(get("/api/v1/orders"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
        }

    }

    @Nested
    @DisplayName("GET /api/v1/orders/{orderId}")
    class GetOrderDetail {

        @Test
        @DisplayName("주문 상세 조회 성공")
        void returnsOrderDetail_whenValidOrderId() throws Exception {
            // given
            var order = OrderFixture.create(1L, 1L);
            var item = new OrderItem(10L, 1L, 100L, "상품 1", "https://example.com/img.jpg", "짧은 설명",
                200L, "옵션 1", 2, BigDecimal.valueOf(5000), BigDecimal.valueOf(10000));
            var orderDetail = new OrderDetail(order, List.of(item));
            when(orderService.getOrderDetail(1L, 1L)).thenReturn(orderDetail);

            // when
            var result = mockMvc.perform(get("/api/v1/orders/{orderId}", 1L)
                .header(UserArgumentResolver.USER_ID_HEADER, "1"));

            // then
            result.andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("SUCCESS"))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.items").isArray())
                .andExpect(jsonPath("$.data.items.length()").value(1))
                .andDo(document("orders/detail",
                    pathParameters(
                        parameterWithName("orderId").description("주문 ID")
                    ),
                    responseFields(
                        fieldWithPath("result").description("결과 유형"),
                        fieldWithPath("data.id").description("주문 ID"),
                        fieldWithPath("data.name").description("주문명"),
                        fieldWithPath("data.totalPrice").description("총 금액"),
                        fieldWithPath("data.status").description("주문 상태"),
                        fieldWithPath("data.shippingAddress.recipientName").description("수령인 이름"),
                        fieldWithPath("data.shippingAddress.phoneNumber").description("연락처"),
                        fieldWithPath("data.shippingAddress.zipCode").description("우편번호"),
                        fieldWithPath("data.shippingAddress.address").description("주소"),
                        fieldWithPath("data.shippingAddress.addressDetail").description("상세 주소"),
                        fieldWithPath("data.items[]").description("주문 아이템 목록"),
                        fieldWithPath("data.items[].id").description("주문 아이템 ID"),
                        fieldWithPath("data.items[].productId").description("상품 ID"),
                        fieldWithPath("data.items[].productName").description("상품명"),
                        fieldWithPath("data.items[].thumbnailUrl").description("썸네일 URL"),
                        fieldWithPath("data.items[].shortDescription").description("짧은 설명"),
                        fieldWithPath("data.items[].productOptionId").description("상품 옵션 ID"),
                        fieldWithPath("data.items[].productOptionName").description("상품 옵션명"),
                        fieldWithPath("data.items[].quantity").description("수량"),
                        fieldWithPath("data.items[].unitPrice").description("단가"),
                        fieldWithPath("data.items[].totalPrice").description("합계 금액"),
                        fieldWithPath("error").optional().ignored()
                    )
                ));
        }

        @Test
        @DisplayName("존재하지 않는 주문 ID로 404 반환")
        void returnsNotFound_whenOrderDoesNotExist() throws Exception {
            // given
            when(orderService.getOrderDetail(1L, 999L)).thenThrow(new CoreException(ErrorType.NOT_FOUND));

            // when & then
            mockMvc.perform(get("/api/v1/orders/{orderId}", 999L)
                    .header(UserArgumentResolver.USER_ID_HEADER, "1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("NOT_FOUND"));
        }

    }

    @Nested
    @DisplayName("POST /api/v1/orders")
    class CreateOrder {

        @Test
        @DisplayName("주문 생성 성공")
        void createsOrder_whenValidRequest() throws Exception {
            // given
            var address = Map.of(
                "recipientName", "홍길동",
                "phoneNumber", "010-1234-5678",
                "zipCode", "12345",
                "address", "서울시 강남구",
                "addressDetail", "101호"
            );
            var body = Map.of("cartItemIds", List.of(1, 2), "shippingAddress", address);
            when(orderService.createOrder(eq(1L), any())).thenReturn(100L);

            // when
            var result = mockMvc.perform(post("/api/v1/orders")
                .header(UserArgumentResolver.USER_ID_HEADER, "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)));

            // then
            result.andExpect(status().isCreated())
                .andExpect(jsonPath("$.result").value("SUCCESS"))
                .andExpect(jsonPath("$.data.orderId").value(100))
                .andDo(document("orders/create",
                    requestFields(
                        fieldWithPath("cartItemIds").description("장바구니 아이템 ID 목록"),
                        fieldWithPath("shippingAddress.recipientName").description("수령인 이름"),
                        fieldWithPath("shippingAddress.phoneNumber").description("연락처"),
                        fieldWithPath("shippingAddress.zipCode").description("우편번호"),
                        fieldWithPath("shippingAddress.address").description("주소"),
                        fieldWithPath("shippingAddress.addressDetail").description("상세 주소")
                    ),
                    responseFields(
                        fieldWithPath("result").description("결과 유형"),
                        fieldWithPath("data.orderId").description("생성된 주문 ID"),
                        fieldWithPath("error").optional().ignored()
                    )
                ));
            verify(orderService).createOrder(eq(1L), any());
        }

        @Test
        @DisplayName("cartItemIds 없이 요청 시 400 반환")
        void returnsBadRequest_whenCartItemIdsEmpty() throws Exception {
            // given
            var address = Map.of(
                "recipientName", "홍길동",
                "phoneNumber", "010-1234-5678",
                "zipCode", "12345",
                "address", "서울시 강남구",
                "addressDetail", "101호"
            );
            var body = Map.of("cartItemIds", List.of(), "shippingAddress", address);

            // when & then
            mockMvc.perform(post("/api/v1/orders")
                    .header(UserArgumentResolver.USER_ID_HEADER, "1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("BAD_REQUEST"));
        }

        @Test
        @DisplayName("shippingAddress 없이 요청 시 400 반환")
        void returnsBadRequest_whenShippingAddressMissing() throws Exception {
            // given
            var body = Map.of("cartItemIds", List.of(1, 2));

            // when & then
            mockMvc.perform(post("/api/v1/orders")
                    .header(UserArgumentResolver.USER_ID_HEADER, "1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("BAD_REQUEST"));
        }

    }

    @Nested
    @DisplayName("POST /api/v1/orders/{orderId}/cancel")
    class CancelOrder {

        @Test
        @DisplayName("주문 취소 성공")
        void cancelsOrder_whenValidRequest() throws Exception {
            // when
            var result = mockMvc.perform(post("/api/v1/orders/{orderId}/cancel", 1L)
                .header(UserArgumentResolver.USER_ID_HEADER, "1"));

            // then
            result.andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("SUCCESS"))
                .andDo(document("orders/cancel",
                    pathParameters(
                        parameterWithName("orderId").description("주문 ID")
                    ),
                    responseFields(
                        fieldWithPath("result").description("결과 유형"),
                        fieldWithPath("data").optional().ignored(),
                        fieldWithPath("error").optional().ignored()
                    )
                ));
            verify(orderService).cancelOrder(1L, 1L);
        }

        @Test
        @DisplayName("존재하지 않는 주문 취소 시 404 반환")
        void returnsNotFound_whenOrderDoesNotExist() throws Exception {
            // given
            doThrow(new CoreException(ErrorType.NOT_FOUND))
                .when(orderService).cancelOrder(1L, 999L);

            // when & then
            mockMvc.perform(post("/api/v1/orders/{orderId}/cancel", 999L)
                    .header(UserArgumentResolver.USER_ID_HEADER, "1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("NOT_FOUND"));
        }

        @Test
        @DisplayName("CREATED 이외 상태의 주문 취소 시 409 반환")
        void returnsConflict_whenOrderIsNotCancellable() throws Exception {
            // given
            doThrow(new CoreException(ErrorType.ORDER_NOT_CANCELLABLE))
                .when(orderService).cancelOrder(1L, 1L);

            // when & then
            mockMvc.perform(post("/api/v1/orders/{orderId}/cancel", 1L)
                    .header(UserArgumentResolver.USER_ID_HEADER, "1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("ORDER_NOT_CANCELLABLE"));
        }

    }

}
