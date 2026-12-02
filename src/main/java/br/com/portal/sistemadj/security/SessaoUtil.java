package br.com.portal.sistemadj.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.List;

public class SessaoUtil {

    // Cria a sessao autenticada manualmente, ja que a checagem de senha
    // e feita pelos nossos proprios Services (ProfissionalService/AdministradorService),
    // nao pelo mecanismo padrao do Spring Security.
    public static void autenticarNaSessao(HttpServletRequest request, String email, String perfil) {
        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + perfil));
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(email, null, authorities);

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        request.getSession(true).setAttribute("SPRING_SECURITY_CONTEXT", context);
    }
}