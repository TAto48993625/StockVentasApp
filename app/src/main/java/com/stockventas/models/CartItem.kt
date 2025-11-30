package com.stockventas.models

data class CartItem(
    val product: Product,
    var quantity: Int = 1
) {
    val subtotal: Double
        get() = product.price * quantity
    
    val profit: Double
        get() = (product.price - product.costPrice) * quantity
}
