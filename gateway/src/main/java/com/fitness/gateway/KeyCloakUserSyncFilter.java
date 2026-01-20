package com.fitness.gateway;

import com.fitness.gateway.User.RegisterRequest;
import com.fitness.gateway.User.UserService;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
@Slf4j
@RequiredArgsConstructor
public class KeyCloakUserSyncFilter implements WebFilter {
    private final UserService userService;
    @Override
    public Mono<Void> filter(ServerWebExchange serverWebExchange, WebFilterChain webFilterChain) {

        String token = serverWebExchange.getRequest().getHeaders().getFirst("Authorization");
        String UserId = serverWebExchange.getRequest().getHeaders().getFirst("X-User-ID");
        RegisterRequest request = getUserDetails(token);
        if( UserId == null ) {
            UserId = request.getKeyCloakId();
        }
        if(UserId!=null && token!=null){
            String finalUserId = UserId;
            return userService.validateUser(UserId)
                    .flatMap(exist ->{
                        if(!exist){
                            //register new user
                            RegisterRequest registerRequest = getUserDetails(token);
                            if(registerRequest!=null){
                                return userService.registerUser(registerRequest)
                                        .then(Mono.empty());
                            }else
                                return Mono.empty();
                        }else{
                            log.info("User {} already exist", finalUserId);
                            return Mono.empty();
                        }
                    })
                    .then(Mono.defer(()->{
                            ServerHttpRequest mutatedRequest = serverWebExchange.getRequest()
                                .mutate().header("X-User-ID",finalUserId)
                                .build();
                            return webFilterChain.filter(serverWebExchange.mutate().request(mutatedRequest).build());
                    }));
        }
        return webFilterChain.filter(serverWebExchange);
    }

    private RegisterRequest getUserDetails(String token) {
        try {
            String tokenWithoutBearer = token.replace("Bearer ", "").trim();
            SignedJWT signedJWT = SignedJWT.parse(tokenWithoutBearer);
            JWTClaimsSet claimsSet = signedJWT.getJWTClaimsSet();
            RegisterRequest registerRequest = new RegisterRequest();
            registerRequest.setEmail(claimsSet.getStringClaim("email"));
            registerRequest.setKeyCloakId(claimsSet.getStringClaim("sub"));
            registerRequest.setPassword("dummy@123");
            registerRequest.setFirstName(claimsSet.getStringClaim("given_name"));
            registerRequest.setLastName(claimsSet.getStringClaim("family_name"));
            return registerRequest;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
