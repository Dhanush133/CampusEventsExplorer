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
public final class BookmarksViewModel_Factory implements Factory<BookmarksViewModel> {
  private final Provider<EventRepository> repositoryProvider;

  public BookmarksViewModel_Factory(Provider<EventRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public BookmarksViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static BookmarksViewModel_Factory create(
      javax.inject.Provider<EventRepository> repositoryProvider) {
    return new BookmarksViewModel_Factory(Providers.asDaggerProvider(repositoryProvider));
  }

  public static BookmarksViewModel_Factory create(Provider<EventRepository> repositoryProvider) {
    return new BookmarksViewModel_Factory(repositoryProvider);
  }

  public static BookmarksViewModel newInstance(EventRepository repository) {
    return new BookmarksViewModel(repository);
  }
}
