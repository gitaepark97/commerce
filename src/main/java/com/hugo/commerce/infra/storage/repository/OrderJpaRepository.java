package com.hugo.commerce.infra.storage.repository;

import com.hugo.commerce.infra.storage.entity.OrderEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrderJpaRepository extends JpaRepository<OrderEntity, Long> {

    @Query("SELECT o FROM OrderEntity o WHERE o.userId = :userId ORDER BY o.id DESC")
    List<OrderEntity> findByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT o FROM OrderEntity o WHERE o.userId = :userId AND o.id < :cursor ORDER BY o.id DESC")
    List<OrderEntity> findByUserIdAndIdLessThan(@Param("userId") Long userId, @Param("cursor") Long cursor, Pageable pageable);

}
