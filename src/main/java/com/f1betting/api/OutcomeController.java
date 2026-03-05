package com.f1betting.api;

import com.f1betting.modules.outcome.application.command.OutcomeCommand;
import com.f1betting.modules.outcome.application.dto.OutcomeDTO;
import com.f1betting.modules.outcome.application.usecase.OutcomeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/outcomes")
@RequiredArgsConstructor
@Tag(name = "Outcomes")
public class OutcomeController {

    private final OutcomeService outcomeService;

    @Operation(summary = "Register a race outcome",
            description = "Registers the winner of an F1 session. " +
                    "Automatically settles all pending bets for that session after commit.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Outcome registered and bets settlement triggered"),
            @ApiResponse(responseCode = "400", description = "Invalid input or winner driver not in session",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Session not found",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Outcome for this session already registered",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class)))
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OutcomeDTO registerOutcome(@Valid @RequestBody OutcomeCommand command) {
        return outcomeService.registerOutcome(command);
    }
}
