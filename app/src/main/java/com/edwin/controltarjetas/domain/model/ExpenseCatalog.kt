package com.edwin.controltarjetas.domain.model

object ExpenseCatalog {
    const val UNCATEGORIZED = "Sin categoría"

    val categories: Map<String, List<String>> = linkedMapOf(
        "Alimentación" to listOf("Supermercado", "Restaurantes", "Delivery", "Cafetería"),
        "Transporte" to listOf("Combustible", "Taxi / Apps", "Transporte público", "Mantenimiento"),
        "Vivienda" to listOf("Alquiler", "Luz", "Agua", "Internet", "Gas"),
        "Salud" to listOf("Farmacia", "Consultas", "Seguro", "Gimnasio"),
        "Entretenimiento" to listOf("Streaming", "Cine", "Salidas", "Juegos"),
        "Compras" to listOf("Ropa", "Tecnología", "Hogar", "Cuidado personal"),
        "Educación" to listOf("Cursos", "Libros", "Colegiatura"),
        "Servicios" to listOf("Telefonía", "Suscripciones", "Comisiones bancarias"),
        "Viajes" to listOf("Pasajes", "Hospedaje", "Tours"),
        "Otros" to listOf("Regalos", "Mascotas", "Donaciones", "Varios"),
    )

    fun subcategoriesOf(category: String): List<String> = categories[category].orEmpty()
}
