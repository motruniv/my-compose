package com.example.mycompose.utils

import android.app.Application
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.mycompose.MyComposeApplication

/**
 * Extension function to queries for [Application] object and returns an instance of
 * [MyComposeApplication].
 */
fun CreationExtras.application(): MyComposeApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MyComposeApplication)
