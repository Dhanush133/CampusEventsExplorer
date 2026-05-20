package com.campusevents.explorer.data.teamfinder;

import com.campusevents.explorer.data.database.TeamPostDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class TeamFinderRepository_Factory implements Factory<TeamFinderRepository> {
  private final Provider<TeamPostDao> daoProvider;

  public TeamFinderRepository_Factory(Provider<TeamPostDao> daoProvider) {
    this.daoProvider = daoProvider;
  }

  @Override
  public TeamFinderRepository get() {
    return newInstance(daoProvider.get());
  }

  public static TeamFinderRepository_Factory create(
      javax.inject.Provider<TeamPostDao> daoProvider) {
    return new TeamFinderRepository_Factory(Providers.asDaggerProvider(daoProvider));
  }

  public static TeamFinderRepository_Factory create(Provider<TeamPostDao> daoProvider) {
    return new TeamFinderRepository_Factory(daoProvider);
  }

  public static TeamFinderRepository newInstance(TeamPostDao dao) {
    return new TeamFinderRepository(dao);
  }
}
