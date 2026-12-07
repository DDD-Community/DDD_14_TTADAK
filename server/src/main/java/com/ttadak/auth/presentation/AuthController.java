package com.ttadak.auth.presentation;

import com.ttadak.auth.application.AuthService;
import com.ttadak.auth.implement.IssuedTokens;
import com.ttadak.auth.presentation.dto.AuthLoginRequest;
import com.ttadak.auth.presentation.dto.AuthReissueRequest;
import com.ttadak.auth.presentation.dto.TokenResponse;
import com.ttadak.shared.response.ApiResponse;
import com.ttadak.shared.web.AuthMember;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/auth")
@RequiredArgsConstructor
@RestController
class AuthController extends AuthControllerDocs {

    private final AuthService authService;

    @Override
    @PostMapping("/login")
    public ApiResponse<TokenResponse> login(@Valid @RequestBody AuthLoginRequest request) {
        IssuedTokens tokens = authService.login(request.toLoginSocialAccount());

        return ApiResponse.success(TokenResponse.from(tokens));
    }

    @Override
    @PostMapping("/reissue")
    public ApiResponse<TokenResponse> reissueTokens(@Valid @RequestBody AuthReissueRequest request) {
        IssuedTokens tokens = authService.reissueTokens(request.toReissueTokens());

        return ApiResponse.success(TokenResponse.from(tokens));
    }

    @Override
    @PostMapping("/logout")
    public ApiResponse<Void> logout(@AuthMember Long memberId) {
        authService.logout(memberId);

        return ApiResponse.success();
    }

}
