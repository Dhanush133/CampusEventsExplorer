package com.campusevents.explorer.ui.viewmodels;

import com.campusevents.explorer.data.repository.EventRepository;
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
public final class AddEditEventViewModel_Factory implements Factory<AddEditEventViewModel> {
  private final Provider<EventRepository> repositoryProvider;

  public AddEditEventViewModel_Factory(Provider<EventRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public AddEditEventViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static AddEditEventViewModel_Factory create(
      javax.inject.Provider<EventRepository> repositoryProvider) {
    return new AddEditEventViewModel_Factory(Providers.asDaggerProvider(repositoryProvider));
  }

  public static AddEditEventViewModel_Factory create(Provider<EventRepository> repositoryProvider) {
    return new AddEditEventViewModel_Factory(repositoryProvider);
  }

  public static AddEditEventViewModel newInstance(EventRepository repository) {
    return new AddEditEventViewModel(repository);
  }
}
