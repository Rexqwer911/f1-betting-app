package com.f1betting.api;

import com.f1betting.modules.user.application.command.RegisterUserCommand;
import com.f1betting.modules.user.application.dto.UserBalanceDTO;
import com.f1betting.modules.user.application.dto.UserDTO;
import com.f1betting.modules.user.application.usecase.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "Users")
public class UserController {

    private final UserService userService;

    @Operation(summary = "Register a new user",
            description = "Creates a new user with an initial balance of 100 EUR")
    @ApiResponse(responseCode = "201", description = "User registered successfully")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserDTO register() {
        return userService.register(new RegisterUserCommand());
    }

    @Operation(summary = "Get user balance",
            description = "Returns the current balance for the given user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Balance returned"),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class)))
    })
    @GetMapping("/{id}/balance")
    public UserBalanceDTO getBalance(
            @Parameter(description = "User ID", required = true) @PathVariable Long id) {
        return userService.getBalance(id);
    }
}
