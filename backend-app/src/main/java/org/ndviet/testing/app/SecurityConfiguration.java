package org.ndviet.testing.app;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.ndviet.testing.shared.ErrorResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SecurityConfiguration {

  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http, BearerTokenAuthenticationFilter bearerTokenFilter)
      throws Exception {
    http
        .csrf(AbstractHttpConfigurer::disable)
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(authorize -> authorize
            .requestMatchers("/actuator/health/**", "/error").permitAll()
            .requestMatchers(HttpMethod.GET, "/graphiql", "/graphiql/**").authenticated()
            .anyRequest().authenticated())
        .addFilterBefore(bearerTokenFilter, UsernamePasswordAuthenticationFilter.class);

    return http.build();
  }

  @Component
  static class BearerTokenAuthenticationFilter extends OncePerRequestFilter {

    private final ApplicationSecurityProperties securityProperties;
    private final ObjectMapper objectMapper;
    private final RequestMatcher publicEndpoints = new OrRequestMatcher(
        new AntPathRequestMatcher("/actuator/health/**"),
        new AntPathRequestMatcher("/error"));

    BearerTokenAuthenticationFilter(ApplicationSecurityProperties securityProperties, ObjectMapper objectMapper) {
      this.securityProperties = securityProperties;
      this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
      return publicEndpoints.matches(request);
    }

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain) throws ServletException, IOException {
      String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
      if (authorization == null || !authorization.startsWith("Bearer ")) {
        writeUnauthorized(response, request, "missing_bearer_token", "Bearer token is required");
        return;
      }

      String token = authorization.substring(7).trim();
      if (!securityProperties.getBearerToken().equals(token)) {
        writeUnauthorized(response, request, "invalid_bearer_token", "Bearer token is invalid");
        return;
      }

      UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
          "api-tester",
          token,
          List.of(new SimpleGrantedAuthority("ROLE_API_TESTER")));

      SecurityContextHolder.getContext().setAuthentication(authentication);
      try {
        filterChain.doFilter(request, response);
      } finally {
        SecurityContextHolder.clearContext();
      }
    }

    private void writeUnauthorized(
        HttpServletResponse response,
        HttpServletRequest request,
        String errorCode,
        String message) throws IOException {
      response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
      response.setContentType(MediaType.APPLICATION_JSON_VALUE);
      objectMapper.writeValue(
          response.getOutputStream(),
          new ErrorResponse(errorCode, message, java.time.Instant.now(), request.getRequestURI()));
    }
  }
}
