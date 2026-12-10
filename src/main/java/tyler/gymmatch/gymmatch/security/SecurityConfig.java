package tyler.gymmatch.gymmatch.security;

import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import tyler.gymmatch.gymmatch.user.UserRepository;

@Configuration
public class SecurityConfig {

  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http.authorizeHttpRequests(auth ->
            auth.dispatcherTypeMatchers(DispatcherType.ERROR)
                .permitAll()
                .requestMatchers(
                    "/api/csrf",
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/v3/api-docs",
                    "/v3/api-docs/**")
                .permitAll()
                .requestMatchers(HttpMethod.POST, "/api/users")
                .permitAll()
                .requestMatchers(HttpMethod.POST, "/api/gym")
                .hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/gyms/{gymId}")
                .hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/gyms/{gymId}")
                .hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/users/me/gyms/{gymId}")
                .authenticated()
                .requestMatchers(HttpMethod.POST, "/api/users/{userId}/gyms/{gymId}")
                .hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/users/me/gyms/{gymId}")
                .authenticated()
                .requestMatchers(HttpMethod.DELETE, "/api/users/{userId}/gyms/{gymId}")
                .hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/users/{userId}")
                .hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/users/{userId}")
                .hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/users/me")
                .authenticated()
                .requestMatchers(HttpMethod.PATCH, "/api/users/{userId}")
                .hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/users/{userId}/role/{role}")
                .hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/swipes")
                .hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/matches")
                .hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/submissions/{submissionId}")
                .hasRole("ADMIN")
                .anyRequest()
                .authenticated())
        .csrf(csrf ->
            csrf.spa()
                .ignoringRequestMatchers(
                    PathPatternRequestMatcher.withDefaults()
                        .matcher(HttpMethod.POST, "/api/users")))
        .exceptionHandling(errors ->
            errors.authenticationEntryPoint((request, response, exception) ->
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED)))
        .formLogin(form ->
            form.loginProcessingUrl("/api/login")
                .usernameParameter("account")
                .successHandler((request, response, authentication) ->
                    response.setStatus(HttpServletResponse.SC_NO_CONTENT))
                .failureHandler((request, response, authentication) ->
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED))
                .permitAll())
        .logout(logout ->
            logout
                .logoutUrl("/api/logout")
                .logoutSuccessHandler((request, response, authentication) ->
                    response.setStatus(HttpServletResponse.SC_NO_CONTENT)))
        .build();
  }

  @Bean
  UserDetailsService userDetailsService(UserRepository repo) {
    return account -> {
      var user =
          repo.findByAccount(account).orElseThrow(() -> new UsernameNotFoundException("找不到帳號"));

      UserDetails userDetails =
          User.withUsername(user.getAccount())
              .password(user.getPassword())
              .roles(user.getRole().name())
              .build();

      return new GymMatchPrincipal(user.getId(), userDetails);
    };
  }

  @Bean
  OpenApiCustomizer loginFormDocumentation() {
    return openApi -> {
      var fields =
          new ObjectSchema()
              .addProperty("account", new StringSchema())
              .addProperty("password", new StringSchema().format("password"))
              .addRequiredItem("account")
              .addRequiredItem("password");

      var login =
          new Operation()
              .summary("登入")
              .addTagsItem("auth")
              .requestBody(
                  new RequestBody()
                      .required(true)
                      .content(
                          new Content()
                              .addMediaType(
                                  "application/x-www-form-urlencoded",
                                  new MediaType().schema(fields))))
              .responses(
                  new ApiResponses()
                      .addApiResponse("204", new ApiResponse().description("登入成功"))
                      .addApiResponse("401", new ApiResponse().description("帳號或密碼錯誤")));

      openApi.path("/api/login", new PathItem().post(login));

      var logout =
          new Operation()
              .summary("登出")
              .addTagsItem("auth")
              .responses(
                  new ApiResponses()
                      .addApiResponse("204", new ApiResponse().description("登出成功"))
                      .addApiResponse("403", new ApiResponse().description("CSRF 驗證失敗")));

      openApi.path("/api/logout", new PathItem().post(logout));
    };
  }
}
