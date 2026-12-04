package com.ua.gamestore.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record ReviewRequest(
        @NotBlank(message = "Вкажіть ім'я автора")
        String author,

        @Min(value = 1, message = "Оцінка від 1 до 5")
        @Max(value = 5, message = "Оцінка від 1 до 5")
        int rating,

        @NotBlank(message = "Напишіть текст відгуку")
        String text
) {
}
