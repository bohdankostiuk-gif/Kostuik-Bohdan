package com.ua.gamestore.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record GameRequest(
        @NotBlank(message = "Вкажіть назву гри")
        String title,

        @NotBlank(message = "Вкажіть розробника")
        String developer,

        @NotBlank(message = "Вкажіть жанр")
        String genre,

        @NotBlank(message = "Вкажіть платформу")
        String platform,

        @NotNull(message = "Вкажіть ціну")
        @Positive(message = "Ціна має бути більшою за 0")
        BigDecimal price,

        @NotNull(message = "Вкажіть рік виходу")
        Integer releaseYear,

        String imageUrl,
        String description
) {
}
