package com.example.jarvis.di

import com.example.jarvis.ui.main.MainViewModel
import dagger.Provider
import javax.inject.Inject
import javax.inject.Provider

/**
 * ViewModel Factory for Hilt/Dagger injection.
 * Provides a clean way to create ViewModels with parameters.
 */
class ViewModelFactory(
    private val mainViewModelProvider: Provider<MainViewModel>
) : ViewModelProvider.Factory {
    @Inject
    fun <T : ViewModel>(viewModelClass: Class<T>): T {
        if (viewModelClass.isAssignableFrom(MainViewModel::class.java)) {
            return MainViewModel() as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

/**
 * Dependency injection module for providing shared dependencies.
 * Can be used with Hilt or manual DI.
 */
object DependencyInjector {
    @Volatile
    private var instance: ViewModelFactory? = null

    fun provideViewModelFactory(): ViewModelFactory {
        return instance ?: ViewModelFactory(MainViewModel::class.java.getConstructor().apply { newInstance() })
    }

    fun initialize(factory: ViewModelFactory) {
        instance = factory
    }
}