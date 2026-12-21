package com.christianmagnani.bibliotech.payloads;

public record RatingByCategoryDTO(String categoryName, Double averageRating, long reviewCount) {
}
