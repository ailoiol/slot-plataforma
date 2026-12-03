package com.yasmin.inscricao_eventos.security;

import com.yasmin.inscricao_eventos.model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class TokenService {

    private final JwtEncoder encoder;
    private final Duration validade;

    public TokenService(JwtEncoder encoder, @Value("${app.jwt.expiracao-horas}") long horas) {
        this.encoder = encoder;
        this.validade = Duration.ofHours(horas);
    }

    public record TokenEmitido(String valor, Instant expiraEm) {}

    /** sub = id do usuário; papel = papel global (vira ROLE_<papel>). */
    public TokenEmitido emitir(Usuario usuario) {
        Instant agora = Instant.now();
        Instant expira = agora.plus(validade);
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("slot-plataforma")
            .subject(String.valueOf(usuario.getId()))
            .issuedAt(agora)
            .expiresAt(expira)
            .claim("papel", usuario.getPapel().name())
            .build();
        JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(cabecalho, claims)).getTokenValue();
        return new TokenEmitido(token, expira);
    }
}
