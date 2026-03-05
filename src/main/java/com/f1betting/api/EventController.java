package com.f1betting.api;

import com.f1betting.modules.events.application.dto.EventDTO;
import com.f1betting.modules.events.application.usecase.ListEventsUseCase;
import com.f1betting.shared.dto.FilterDTO;
import com.f1betting.shared.validation.MaxCurrentYear;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/events")
@Validated
@RequiredArgsConstructor
@Tag(name = "Events")
public class EventController {

    private final ListEventsUseCase listEventsUseCase;

    @Operation(summary = "List F1 events",
            description = "Returns F1 sessions with drivers and indicative odds. All query parameters are optional.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of events"),
            @ApiResponse(responseCode = "400", description = "Invalid query parameter",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "502", description = "External F1 provider unavailable",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class)))
    })
    @GetMapping
    public List<EventDTO> getEvents(
            @Parameter(description = "Season year (1950 – current year)")
            @RequestParam(required = false) @Min(1950) @MaxCurrentYear Integer year,
            @Parameter(description = "Country name (e.g. Italy)")
            @RequestParam(required = false) String country,
            @Parameter(description = "Session type (e.g. Race, Qualifying)")
            @RequestParam(required = false) String sessionType
    ) {
        FilterDTO filter = new FilterDTO(year, country, sessionType);
        return listEventsUseCase.getEvents(filter);
    }
}
