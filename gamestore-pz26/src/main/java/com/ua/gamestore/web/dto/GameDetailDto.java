package com.ua.gamestore.web.dto;

import java.math.BigDecimal;

public record GameDetailDto(
        Long id,
        String title,
        String developer,
        String genre,
        String platform,
        BigDecimal price,
        Integer releaseYear,
        String imageUrl,
        String description
) {
}
