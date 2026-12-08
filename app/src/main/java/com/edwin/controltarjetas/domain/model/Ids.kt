package com.edwin.controltarjetas.domain.model

import java.util.UUID

fun newId(): String = UUID.randomUUID().toString()
