package com.campusevents.explorer.data;

import com.campusevents.explorer.data.database.CampusEventsDatabase;
import com.campusevents.explorer.data.database.TeamPostDao;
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
public final class AppModule_ProvideTeamPostDaoFactory implements Factory<TeamPostDao> {
  private final Provider<CampusEventsDatabase> dbProvider;

  public AppModule_ProvideTeamPostDaoFactory(Provider<CampusEventsDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public TeamPostDao get() {
    return provideTeamPostDao(dbProvider.get());
  }

  public static AppModule_ProvideTeamPostDaoFactory create(
      javax.inject.Provider<CampusEventsDatabase> dbProvider) {
    return new AppModule_ProvideTeamPostDaoFactory(Providers.asDaggerProvider(dbProvider));
  }

  public static AppModule_ProvideTeamPostDaoFactory create(
      Provider<CampusEventsDatabase> dbProvider) {
    return new AppModule_ProvideTeamPostDaoFactory(dbProvider);
  }

  public static TeamPostDao provideTeamPostDao(CampusEventsDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideTeamPostDao(db));
  }
}
