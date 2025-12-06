package pluralis.conseil.crudStructure.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import pluralis.conseil.crudStructure.api.models.UserDto;
import pluralis.conseil.crudStructure.exceptions.AccesDeniedException;
import pluralis.conseil.crudStructure.exceptions.AccountLockedException;

import java.io.IOException;
import java.nio.file.AccessDeniedException;

@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final UserAuthenticationProvider userAuthenticationProvider;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);

        try{
            if (header != null) {
                String[] authElements = header.split(" ");


                if (authElements.length == 2 && "Bearer".equals(authElements[0])) {
                    try {
                        var auth= userAuthenticationProvider.validateToken(authElements[1]);
                        SecurityContextHolder.getContext().setAuthentication(auth);

                        UserDto user = (UserDto) auth.getPrincipal();
                        if (!user.getActive()) {
                            throw new AccountLockedException("Votre compte est bloquer");
                        }
                        org.slf4j.MDC.put("user", user.getName());

                    } catch (RuntimeException e) {
                        SecurityContextHolder.clearContext();
                        throw e;
                    }
                }

            }
        } catch (RuntimeException ex){
            SecurityContextHolder.clearContext();
        }
        filterChain.doFilter(request, response);
    }
}
