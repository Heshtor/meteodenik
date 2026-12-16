package cz.utb.meteodenik.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Named

/**
 * Dispatcher je závislost jako každá jiná. @Named rozliší IO od případných
 * dalších dispatcherů — stejný trik jako @Named("predpoved") v SitModul (lekce 12).
 */
@Module
@InstallIn(SingletonComponent::class)
object DispatcherModul {
    @Provides
    @Named("io")
    fun poskytniIoDispatcher(): CoroutineDispatcher = Dispatchers.IO
}
