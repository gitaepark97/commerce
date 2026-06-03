package com.hugo.commerce.domain.application.command;

public record AddCartItem(
    Long productOptionId,
    int quantity
) {

}
