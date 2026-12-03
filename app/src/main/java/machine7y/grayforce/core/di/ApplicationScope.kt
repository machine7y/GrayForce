package machine7y.grayforce.core.di

import javax.inject.Qualifier

/** A coroutine scope that lives as long as the process, for work that must outlive a service or a screen. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
