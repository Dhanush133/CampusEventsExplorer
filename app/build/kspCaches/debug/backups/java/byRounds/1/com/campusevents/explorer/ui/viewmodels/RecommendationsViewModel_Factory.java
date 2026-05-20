package com.campusevents.explorer.ui.viewmodels;

import com.campusevents.explorer.data.ai.ClaudeAiService;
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
public final class RecommendationsViewModel_Factory implements Factory<RecommendationsViewModel> {
  private final Provider<EventRepository> repositoryProvider;

  private final Provider<ClaudeAiService> aiServiceProvider;

  public RecommendationsViewModel_Factory(Provider<EventRepository> repositoryProvider,
      Provider<ClaudeAiService> aiServiceProvider) {
    this.repositoryProvider = repositoryProvider;
    this.aiServiceProvider = aiServiceProvider;
  }

  @Override
  public RecommendationsViewModel get() {
    return newInstance(repositoryProvider.get(), aiServiceProvider.get());
  }

  public static RecommendationsViewModel_Factory create(
      javax.inject.Provider<EventRepository> repositoryProvider,
      javax.inject.Provider<ClaudeAiService> aiServiceProvider) {
    return new RecommendationsViewModel_Factory(Providers.asDaggerProvider(repositoryProvider), Providers.asDaggerProvider(aiServiceProvider));
  }

  public static RecommendationsViewModel_Factory create(
      Provider<EventRepository> repositoryProvider, Provider<ClaudeAiService> aiServiceProvider) {
    return new RecommendationsViewModel_Factory(repositoryProvider, aiServiceProvider);
  }

  public static RecommendationsViewModel newInstance(EventRepository repository,
      ClaudeAiService aiService) {
    return new RecommendationsViewModel(repository, aiService);
  }
}
