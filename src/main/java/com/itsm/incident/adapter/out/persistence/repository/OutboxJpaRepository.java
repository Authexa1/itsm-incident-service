package com.itsm.incident.adapter.out.persistence.repository;

import com.itsm.incident.adapter.out.persistence.entity.OutboxEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OutboxJpaRepository extends JpaRepository<OutboxEventEntity, Long> {

    List<OutboxEventEntity> findTop100ByProcessedFalseOrderByCreatedAtAsc();
}
