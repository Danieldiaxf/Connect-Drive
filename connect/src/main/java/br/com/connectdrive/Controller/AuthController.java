package br.com.connectdrive.Controller;


import br.com.connectdrive.Services.AuthService;
import br.com.connectdrive.dto.req.LoginRequestDTO;
import br.com.connectdrive.dto.resp.LoginResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/auth")

public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public LoginResponseDTO login(@Valid @RequestBody LoginRequestDTO dto ) {
        return authService.login( dto );
    }

}
