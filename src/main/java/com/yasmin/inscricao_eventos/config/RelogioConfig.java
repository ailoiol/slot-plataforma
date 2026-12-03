package com.yasmin.inscricao_eventos.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;
import java.util.TimeZone;

/**
 * As datas do evento são guardadas no horário local (sem fuso). O fuso do evento vale
 * para a JVM inteira: regras de negócio (Clock) e carimbos de criado_em (@PrePersist)
 * usam o mesmo "agora", mesmo num servidor em UTC.
 */
@Configuration
public class RelogioConfig {

    @Bean
    Clock relogio(@Value("${app.fuso-horario:America/Sao_Paulo}") String fuso) {
        ZoneId zona = ZoneId.of(fuso);
        TimeZone.setDefault(TimeZone.getTimeZone(zona));
        return Clock.system(zona);
    }
}
