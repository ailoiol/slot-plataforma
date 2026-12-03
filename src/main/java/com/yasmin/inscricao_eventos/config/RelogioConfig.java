package com.yasmin.inscricao_eventos.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/**
 * As datas do evento são guardadas no horário local (sem fuso). O relógio fixa esse
 * fuso para que "agora" seja o mesmo em desenvolvimento e num servidor em UTC.
 */
@Configuration
public class RelogioConfig {

    @Bean
    Clock relogio(@Value("${app.fuso-horario:America/Sao_Paulo}") String fuso) {
        return Clock.system(ZoneId.of(fuso));
    }
}
