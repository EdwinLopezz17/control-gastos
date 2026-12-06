package com.edwin.controltarjetas.ui.common

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import com.edwin.controltarjetas.ControlTarjetasApp
import com.edwin.controltarjetas.di.AppContainer

fun CreationExtras.appContainer(): AppContainer =
    (this[APPLICATION_KEY] as ControlTarjetasApp).container
