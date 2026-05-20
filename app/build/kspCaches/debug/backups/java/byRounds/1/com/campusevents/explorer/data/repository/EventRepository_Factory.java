package com.campusevents.explorer.data.repository;

import android.content.Context;
import com.campusevents.explorer.data.database.BookmarkDao;
import com.campusevents.explorer.data.database.UserEventDao;
import com.campusevents.explorer.data.datasource.LocalEventDataSource;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class EventRepository_Factory implements Factory<EventRepository> {
  private final Provider<LocalEventDataSource> localDataSourceProvider;

  private final Provider<BookmarkDao> bookmarkDaoProvider;

  private final Provider<UserEventDao> userEventDaoProvider;

  private final Provider<Context> contextProvider;

  public EventRepository_Factory(Provider<LocalEventDataSource> localDataSourceProvider,
      Provider<BookmarkDao> bookmarkDaoProvider, Provider<UserEventDao> userEventDaoProvider,
      Provider<Context> contextProvider) {
    this.localDataSourceProvider = localDataSourceProvider;
    this.bookmarkDaoProvider = bookmarkDaoProvider;
    this.userEventDaoProvider = userEventDaoProvider;
    this.contextProvider = contextProvider;
  }

  @Override
  public EventRepository get() {
    return newInstance(localDataSourceProvider.get(), bookmarkDaoProvider.get(), userEventDaoProvider.get(), contextProvider.get());
  }

  public static EventRepository_Factory create(
      javax.inject.Provider<LocalEventDataSource> localDataSourceProvider,
      javax.inject.Provider<BookmarkDao> bookmarkDaoProvider,
      javax.inject.Provider<UserEventDao> userEventDaoProvider,
      javax.inject.Provider<Context> contextProvider) {
    return new EventRepository_Factory(Providers.asDaggerProvider(localDataSourceProvider), Providers.asDaggerProvider(bookmarkDaoProvider), Providers.asDaggerProvider(userEventDaoProvider), Providers.asDaggerProvider(contextProvider));
  }

  public static EventRepository_Factory create(
      Provider<LocalEventDataSource> localDataSourceProvider,
      Provider<BookmarkDao> bookmarkDaoProvider, Provider<UserEventDao> userEventDaoProvider,
      Provider<Context> contextProvider) {
    return new EventRepository_Factory(localDataSourceProvider, bookmarkDaoProvider, userEventDaoProvider, contextProvider);
  }

  public static EventRepository newInstance(LocalEventDataSource localDataSource,
      BookmarkDao bookmarkDao, UserEventDao userEventDao, Context context) {
    return new EventRepository(localDataSource, bookmarkDao, userEventDao, context);
  }
}
