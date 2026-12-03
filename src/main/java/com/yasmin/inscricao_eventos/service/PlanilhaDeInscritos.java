package com.yasmin.inscricao_eventos.service;

import com.yasmin.inscricao_eventos.dto.FiltroInscritos;
import com.yasmin.inscricao_eventos.model.Inscricao;
import com.yasmin.inscricao_eventos.model.Usuario;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Monta a consulta da planilha (filtro + ordenação) a partir dos parâmetros da tela. */
final class PlanilhaDeInscritos {

    private static final String COM_ACENTO = "áàâãäéèêëíìîïóòôõöúùûüç";
    private static final String SEM_ACENTO = "aaaaaeeeeiiiiooooouuuuc";

    private static final Map<String, String> COLUNAS = Map.of(
        "nome", "nomeParticipante",
        "cpf", "cpfParticipante",
        "criadoEm", "criadoEm",
        "status", "status");

    private PlanilhaDeInscritos() {}

    static Specification<Inscricao> filtro(Integer eventoId, FiltroInscritos f) {
        return (raiz, consulta, cb) -> {
            List<Predicate> condicoes = new ArrayList<>();
            condicoes.add(cb.equal(raiz.get("evento").get("id"), eventoId));

            if (f.status() != null && !f.status().isBlank()) {
                condicoes.add(cb.equal(raiz.get("status"), f.status().trim().toLowerCase()));
            }

            String termo = normalizar(f.busca());
            if (!termo.isEmpty()) {
                Join<Inscricao, Usuario> responsavel = raiz.join("responsavel");
                String padrao = "%" + termo + "%";
                List<Predicate> alguma = new ArrayList<>();
                alguma.add(cb.like(semAcento(cb, raiz.get("nomeParticipante")), padrao));
                alguma.add(cb.like(semAcento(cb, responsavel.get("nome")), padrao));
                alguma.add(cb.like(cb.lower(responsavel.get("email")), padrao));
                String digitos = f.busca().replaceAll("\\D", "");
                if (digitos.length() >= 3) {
                    Expression<String> cpf = raiz.get("cpfParticipante");
                    Expression<String> cpfSoDigitos = cb.function("replace", String.class,
                        cb.function("replace", String.class, cpf, cb.literal("."), cb.literal("")), cb.literal("-"), cb.literal(""));
                    alguma.add(cb.like(cpfSoDigitos, "%" + digitos + "%"));
                }
                condicoes.add(cb.or(alguma.toArray(Predicate[]::new)));
            }
            return cb.and(condicoes.toArray(Predicate[]::new));
        };
    }

    static Sort ordem(FiltroInscritos f) {
        String coluna = COLUNAS.getOrDefault(f.ordenar() == null ? "nome" : f.ordenar(), "nomeParticipante");
        Sort.Direction direcao = "desc".equalsIgnoreCase(f.direcao()) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(direcao, coluna).and(Sort.by("id"));
    }

    private static Expression<String> semAcento(jakarta.persistence.criteria.CriteriaBuilder cb, Expression<String> valor) {
        return cb.function("translate", String.class, cb.lower(valor), cb.literal(COM_ACENTO), cb.literal(SEM_ACENTO));
    }

    static String normalizar(String texto) {
        if (texto == null) return "";
        return Normalizer.normalize(texto.trim().toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }
}
