package com.yasmin.inscricao_eventos;

import com.jayway.jsonpath.JsonPath;
import com.yasmin.inscricao_eventos.model.PapelUsuario;
import com.yasmin.inscricao_eventos.model.Usuario;
import com.yasmin.inscricao_eventos.repository.UsuarioRepository;
import com.yasmin.inscricao_eventos.security.TokenService;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Base dos testes de API: banco de teste real (PostgreSQL, criado pelas migrations),
 * limpo antes de cada teste, e atalhos para criar contas e eventos.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class TesteDeApi {

    /** CPFs válidos (dígitos verificadores corretos). */
    static final String[] CPFS = {
        "529.982.247-25", "390.533.447-05", "111.444.777-35", "123.456.789-09",
        "987.654.321-00", "935.411.347-80", "714.602.380-01", "248.438.034-80"
    };

    private static final AtomicInteger contador = new AtomicInteger();

    @Autowired protected MockMvc mvc;
    @Autowired protected JdbcTemplate jdbc;
    @Autowired protected UsuarioRepository usuarios;
    @Autowired protected PasswordEncoder senhas;
    @Autowired protected TokenService tokens;

    @BeforeEach
    void limparBanco() {
        jdbc.execute("TRUNCATE sessao, resposta_criterio, inscricao, criterio_personalizado, evento_membro, evento, usuario RESTART IDENTITY CASCADE");
    }

    protected record Conta(Integer id, String token) {}

    protected Conta conta(PapelUsuario papel) {
        int n = contador.incrementAndGet();
        Usuario u = new Usuario();
        u.setNome("Pessoa Teste" + (char) ('a' + n % 26));
        u.setCpf(String.format("%03d.%03d.%03d-%02d", 900 + n / 1_000_000 % 100, n / 1000 % 1000, n % 1000, n % 100)); // único; o banco só checa o formato
        u.setTelefone("(61) 99999-0000");
        u.setEmail("pessoa" + n + "@teste.dev");
        u.setSenhaHash(senhas.encode("senha-forte-1"));
        u.setPapel(papel);
        usuarios.save(u);
        return new Conta(u.getId(), tokens.emitir(u).valor());
    }

    protected static String data(LocalDateTime d) {
        return d.withNano(0).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    protected String eventoJson(String titulo, LocalDateTime inicio, int vagas) {
        return """
            {"titulo":"%s","dataInicio":"%s","dataFim":"%s","vagasTotais":%d,"localNome":"Centro de Convenções"}
            """.formatted(titulo, data(inicio), data(inicio.plusDays(4)), vagas);
    }

    /** Cria um evento como o organizador informado e devolve o id. */
    protected int criarEvento(Conta organizador, LocalDateTime inicio, int vagas) throws Exception {
        String corpo = executar(post("/eventos"), organizador, eventoJson("Evento " + contador.incrementAndGet(), inicio, vagas))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return JsonPath.read(corpo, "$.id");
    }

    protected ResultActions executar(MockHttpServletRequestBuilder req, Conta conta, String json) throws Exception {
        if (conta != null) {
            req.header("Authorization", "Bearer " + conta.token());
        }
        if (json != null) {
            req.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        return mvc.perform(req);
    }

    protected ResultActions get(String url, Conta conta) throws Exception {
        return executar(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(url), conta, null);
    }

    protected String inscricaoJson(String cpf) {
        return """
            {"nomeParticipante":"Participante Teste","cpfParticipante":"%s","telefoneParticipante":"61988887777"}
            """.formatted(cpf);
    }
}
