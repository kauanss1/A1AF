package com.a1acarwash.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Getter
@Setter
@Entity
@Table(name = "horario_funcionamento")
public class HorarioFuncionamento {

    @Id
    @Enumerated(EnumType.STRING)
    @Column(name = "dia_semana", length = 16)
    private DayOfWeek diaSemana;

    @Column(nullable = false)
    private boolean aberto;

    @Column(name = "hora_abertura")
    private LocalTime horaAbertura;

    @Column(name = "hora_fechamento")
    private LocalTime horaFechamento;
}
