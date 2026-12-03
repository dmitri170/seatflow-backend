package com.dmitriy.seatflow.event;

import com.dmitriy.seatflow.common.error.RequestValidationException;
import com.dmitriy.seatflow.event.dto.CreateEventRequest;
import com.dmitriy.seatflow.event.dto.EventCatalogFilter;
import com.dmitriy.seatflow.event.dto.EventCatalogItemResponse;
import com.dmitriy.seatflow.event.dto.EventResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * REST-контроллер для работы с событиями.
 */
@Tag(
        name = "Events",
        description = "Операции для управления событиями"
)
@RestController
@RequestMapping("/api/v1")
public class EventController {

    private static final Sort CATALOG_SORT = Sort.by("startsAt", "id");
    private static final int MAX_CATALOG_PAGE_SIZE = 100;

    private final EventService eventService;
    private final EventCatalogService eventCatalogService;

    public EventController(EventService eventService, EventCatalogService eventCatalogService) {
        this.eventService = eventService;
        this.eventCatalogService = eventCatalogService;
    }

    @Operation(
            summary = "Получить каталог событий",
            description = "Поиск по названию, городу и времени начала. "
                    + "Страницы нумеруются с нуля, размер страницы — от 1 до 100."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Страница событий получена"),
            @ApiResponse(responseCode = "400", description = "Некорректные фильтры или параметры страницы")
    })
    @GetMapping("/events")
    public PagedModel<EventCatalogItemResponse> searchEvents(
            @ParameterObject @ModelAttribute EventCatalogFilter filter,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size
    ) {
        if (page < 0 || size < 1 || size > MAX_CATALOG_PAGE_SIZE) {
            throw new RequestValidationException("page must be non-negative and size must be between 1 and 100");
        }
        if ((long) page * size > Integer.MAX_VALUE) {
            throw new RequestValidationException("Page offset is too large");
        }

        // ID задаёт однозначный порядок, если время начала совпадает.
        return new PagedModel<>(eventCatalogService.search(filter, PageRequest.of(page, size, CATALOG_SORT)));
    }

    /**
     * Создает новое событие в указанном зале.
     *
     * @param hallId идентификатор зала
     * @param request данные для создания события
     * @return созданное событие
     */
    @Operation(
            summary = "Создать событие",
            description = "Создает новое событие в указанном зале"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Событие успешно создано"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректные данные запроса"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Зал не найден"
            )
    })
    @PostMapping("/halls/{hallId}/events")
    public ResponseEntity<EventResponse> createEvent(
            @PathVariable UUID hallId,
            @Valid @RequestBody CreateEventRequest request
    ) {
        EventResponse response = eventService.createEvent(hallId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Возвращает все события указанного зала.
     *
     * @param hallId идентификатор зала
     * @return список событий
     */
    @Operation(
            summary = "Получить события зала",
            description = "Возвращает список событий указанного зала, отсортированный по времени начала"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Список событий успешно получен"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Зал не найден"
            )
    })
    @GetMapping("/halls/{hallId}/events")
    public List<EventResponse> getEventsByHallId(
            @PathVariable UUID hallId
    ) {
        return eventService.getEventsByHallId(hallId);
    }
}
