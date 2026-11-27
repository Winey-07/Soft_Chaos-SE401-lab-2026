package edu.itc.shop_rest.domain;

public record Review(
    long id,
    long productId,
    int stars,
    String author,
    String text
) {
}