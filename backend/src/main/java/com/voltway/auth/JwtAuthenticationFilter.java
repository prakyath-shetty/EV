package com.voltway.auth;
import jakarta.servlet.*;import jakarta.servlet.http.*;import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;import org.springframework.security.core.authority.SimpleGrantedAuthority;import org.springframework.security.core.context.SecurityContextHolder;import org.springframework.web.filter.OncePerRequestFilter;import java.io.IOException;import java.util.List;
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final TokenService tokens;public JwtAuthenticationFilter(TokenService t){tokens=t;}
    @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)throws ServletException,IOException{String header=request.getHeader("Authorization");if(header!=null&&header.startsWith("Bearer "))tokens.validate(header.substring(7)).ifPresent(c->SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(c.subject(),null,List.of(new SimpleGrantedAuthority("ROLE_"+c.role())))));chain.doFilter(request,response);}
}
