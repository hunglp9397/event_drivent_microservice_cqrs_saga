package com.ecommerce.ordersourcing.eventstore;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderEventRepository extends JpaRepository<OrderEventEntity, Long> {

    List<OrderEventEntity> findByAggregateIdOrderBySequenceAsc(Long aggregateId);

    @Query("SELECT MAX(e.sequence) FROM OrderEventEntity e WHERE e.aggregateId = :aggregateId")
    Optional<Long> findMaxSequence(@Param("aggregateId") Long aggregateId);
}
