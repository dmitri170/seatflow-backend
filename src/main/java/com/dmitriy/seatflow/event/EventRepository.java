package com.dmitriy.seatflow.event;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface EventRepository
        extends JpaRepository<Event, UUID>,
        JpaSpecificationExecutor<Event> {

    List<Event> findAllByHallIdOrderByStartsAtAsc(UUID hallId);

    /*
     * Загружаем зал и площадку вместе с событиями.
     * Это предотвращает дополнительные запросы при преобразовании
     * Event в EventCatalogItemResponse.
     */
    @Override
    @EntityGraph(attributePaths = {
            "hall",
            "hall.venue"
    })
    Page<Event> findAll(
            Specification<Event> specification,
            Pageable pageable
    );
}