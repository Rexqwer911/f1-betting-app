package com.f1betting.api;

import com.f1betting.modules.betting.application.command.PlaceBetCommand;
import com.f1betting.modules.betting.application.dto.BetDTO;
import com.f1betting.modules.betting.application.usecase.PlaceBetUseCase;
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
@RequestMapping("/bets")
@RequiredArgsConstructor
@Tag(name = "Bets")
public class BetController {

    private final PlaceBetUseCase placeBetUseCase;

    @Operation(summary = "Place a bet",
            description = "Places a bet for the given user on a driver in a specific F1 session. " +
                    "Deducts the bet amount from the user's balance immediately.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Bet placed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input or driver not in session",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "User or session not found",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Session already has a registered outcome",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))),
            @ApiResponse(responseCode = "422", description = "Insufficient user balance",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class)))
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BetDTO placeBet(@Valid @RequestBody PlaceBetCommand command) {
        return placeBetUseCase.placeBet(command);
    }
}
