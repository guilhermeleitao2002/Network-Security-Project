package pt.tecnico.sirs.A31.backend.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pt.tecnico.sirs.A31.backend.service.ServiceException;
import pt.tecnico.sirs.A31.backend.service.UserService;
import pt.tecnico.sirs.A31.backend.utils.JwtUtil;
import pt.tecnico.sirs.A31.communication.ChallengeRequestDto;
import pt.tecnico.sirs.A31.communication.ChallengeResponseDto;
import pt.tecnico.sirs.A31.communication.LoginRequestDto;
import pt.tecnico.sirs.A31.communication.LoginResponseDto;
import pt.tecnico.sirs.A31.communication.PublicKeyRequestDto;
import pt.tecnico.sirs.A31.communication.PublicKeyResponseDto;
import pt.tecnico.sirs.A31.communication.RegisterRequestDto;
import pt.tecnico.sirs.A31.communication.RegisterResponseDto;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil = new JwtUtil();

    @PostMapping("/register")
    public ResponseEntity<RegisterResponseDto> registerUser(@RequestBody RegisterRequestDto request) {
        RegisterResponseDto response;
        try {
            userService.registerUser(request.getIstId(), request.getPublicKey());
            response = new RegisterResponseDto(request.getNonce(), RegisterResponseDto.Status.OK);
            return ResponseEntity.ok(response);
        } catch (ServiceException e) {
            switch (e.getCode()) {
                case USER_ALREADY_EXISTS:
                    response = new RegisterResponseDto(request.getNonce(), RegisterResponseDto.Status.USER_ALREADY_EXISTS);
                    return ResponseEntity.ok(response);
                default:
                    response = new RegisterResponseDto(request.getNonce(), RegisterResponseDto.Status.ERROR);
                    return ResponseEntity.ok(response);
            }
        }
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> loginUser(@RequestBody LoginRequestDto request) {
        LoginResponseDto response;
        try {
            String challenge = userService.loginUser(request.getIstId());
            System.out.println("DEBUG: Challenge Controller: " + challenge);
            response = new LoginResponseDto(request.getNonce(), challenge, LoginResponseDto.Status.OK);
            return ResponseEntity.ok(response);
        } catch (ServiceException e) {
            switch (e.getCode()) {
                case USER_NOT_FOUND:
                    response = new LoginResponseDto(request.getNonce(), null, LoginResponseDto.Status.USER_NOT_FOUND);
                    return ResponseEntity.ok(response);
                default:
                    response = new LoginResponseDto(request.getNonce(), null, LoginResponseDto.Status.ERROR);
                    return ResponseEntity.ok(response);
            }
        }
    }

    @PostMapping("/challenge")
    public ResponseEntity<ChallengeResponseDto> challengeUser(@RequestBody ChallengeRequestDto request) {
        ChallengeResponseDto response;
        try{
            userService.challengeUser(request.getIstId(), request.getSignedChallenge());
            String token = jwtUtil.generateToken(request.getIstId());
            response = new ChallengeResponseDto(token, request.getNonce(), ChallengeResponseDto.Status.OK);
            return ResponseEntity.ok(response);
        } catch (ServiceException e) {
            switch (e.getCode()) {
                case AUTHENTICATION_FAILED:
                    response = new ChallengeResponseDto(null, request.getNonce(), ChallengeResponseDto.Status.AUTHENTICATION_FAILED);
                    return ResponseEntity.ok(response);
                default:
                    response = new ChallengeResponseDto(null, request.getNonce(), ChallengeResponseDto.Status.ERROR);
                    return ResponseEntity.ok(response);
            }
        }
    }

    @PostMapping("/getPublicKey")
    public ResponseEntity<PublicKeyResponseDto> getPublicKey(@RequestBody PublicKeyRequestDto request) {
        
        PublicKeyResponseDto response = new PublicKeyResponseDto();

        // Validate token
        if (!jwtUtil.validateToken(request.getToken(), request.getRequesterId())) {
            response.setStatus(PublicKeyResponseDto.Status.AUTHENTICATION_FAILED);
            return ResponseEntity.ok(response);
        }

        try {
            String publicKey = userService.getPublicKey(request.getKeyId());
            response.setPublicKey(publicKey);
            response.setNonce(request.getNonce());
            response.setStatus(PublicKeyResponseDto.Status.OK);
        } catch (ServiceException e) {
            switch (e.getCode()) {
                case USER_NOT_FOUND:
                    response.setStatus(PublicKeyResponseDto.Status.USER_NOT_FOUND);
                    return ResponseEntity.ok(response);
                default:
                    response.setStatus(PublicKeyResponseDto.Status.ERROR);
                    return ResponseEntity.ok(response);
            }
        }

        return ResponseEntity.ok(response);
    }
}