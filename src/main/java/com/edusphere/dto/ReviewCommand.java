package com.edusphere.dto;

/** Данные для стратегии проверки (не привязаны к вебу). */
public record ReviewCommand(Integer score, String comment) { }
