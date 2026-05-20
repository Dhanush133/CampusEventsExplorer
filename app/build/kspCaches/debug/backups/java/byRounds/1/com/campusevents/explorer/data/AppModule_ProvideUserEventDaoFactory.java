package com.campusevents.explorer.data;

import com.campusevents.explorer.data.database.CampusEventsDatabase;
import com.campusevents.explorer.data.database.UserEventDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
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
public final class AppModule_ProvideUserEventDaoFactory implements Factory<UserEventDao> {
  private final Provider<CampusEventsDatabase> dbProvider;

  public AppModule_ProvideUserEventDaoFactory(Provider<CampusEventsDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public UserEventDao get() {
    return provideUserEventDao(dbProvider.get());
  }

  public static AppModule_ProvideUserEventDaoFactory create(
      javax.inject.Provider<CampusEventsDatabase> dbProvider) {
    return new AppModule_ProvideUserEventDaoFactory(Providers.asDaggerProvider(dbProvider));
  }

  public static AppModule_ProvideUserEventDaoFactory create(
      Provider<CampusEventsDatabase> dbProvider) {
    return new AppModule_ProvideUserEventDaoFactory(dbProvider);
  }

  public static UserEventDao provideUserEventDao(CampusEventsDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideUserEventDao(db));
  }
}
