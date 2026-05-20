package com.campusevents.explorer.ui.viewmodels;

import com.campusevents.explorer.data.teamfinder.TeamFinderRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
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
public final class TeamFinderViewModel_Factory implements Factory<TeamFinderViewModel> {
  private final Provider<TeamFinderRepository> repositoryProvider;

  public TeamFinderViewModel_Factory(Provider<TeamFinderRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public TeamFinderViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static TeamFinderViewModel_Factory create(
      javax.inject.Provider<TeamFinderRepository> repositoryProvider) {
    return new TeamFinderViewModel_Factory(Providers.asDaggerProvider(repositoryProvider));
  }

  public static TeamFinderViewModel_Factory create(
      Provider<TeamFinderRepository> repositoryProvider) {
    return new TeamFinderViewModel_Factory(repositoryProvider);
  }

  public static TeamFinderViewModel newInstance(TeamFinderRepository repository) {
    return new TeamFinderViewModel(repository);
  }
}
