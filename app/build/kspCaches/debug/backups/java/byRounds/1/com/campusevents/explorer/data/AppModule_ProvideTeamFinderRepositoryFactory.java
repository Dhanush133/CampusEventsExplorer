package com.campusevents.explorer.data;

import com.campusevents.explorer.data.database.TeamPostDao;
import com.campusevents.explorer.data.teamfinder.TeamFinderRepository;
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
public final class AppModule_ProvideTeamFinderRepositoryFactory implements Factory<TeamFinderRepository> {
  private final Provider<TeamPostDao> daoProvider;

  public AppModule_ProvideTeamFinderRepositoryFactory(Provider<TeamPostDao> daoProvider) {
    this.daoProvider = daoProvider;
  }

  @Override
  public TeamFinderRepository get() {
    return provideTeamFinderRepository(daoProvider.get());
  }

  public static AppModule_ProvideTeamFinderRepositoryFactory create(
      javax.inject.Provider<TeamPostDao> daoProvider) {
    return new AppModule_ProvideTeamFinderRepositoryFactory(Providers.asDaggerProvider(daoProvider));
  }

  public static AppModule_ProvideTeamFinderRepositoryFactory create(
      Provider<TeamPostDao> daoProvider) {
    return new AppModule_ProvideTeamFinderRepositoryFactory(daoProvider);
  }

  public static TeamFinderRepository provideTeamFinderRepository(TeamPostDao dao) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideTeamFinderRepository(dao));
  }
}
