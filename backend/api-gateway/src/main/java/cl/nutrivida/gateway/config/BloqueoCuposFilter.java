package cl.nutrivida.gateway.config;

import java.io.IOException;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Las rutas internas de cupos solo las usa reservas-service directo contra planes-service.
// Desde afuera (por el gateway) no deben existir.
@Component
public class BloqueoCuposFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain cadena) throws ServletException, IOException {
        if (request.getRequestURI().startsWith("/api/v1/planes/cupos")) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        cadena.doFilter(request, response);
    }
}