package com.campusevents.explorer.data.ai;

import android.content.Context;
import com.google.gson.Gson;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import okhttp3.OkHttpClient;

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
public final class ClaudeAiService_Factory implements Factory<ClaudeAiService> {
  private final Provider<Context> contextProvider;

  private final Provider<OkHttpClient> okHttpClientProvider;

  private final Provider<Gson> gsonProvider;

  public ClaudeAiService_Factory(Provider<Context> contextProvider,
      Provider<OkHttpClient> okHttpClientProvider, Provider<Gson> gsonProvider) {
    this.contextProvider = contextProvider;
    this.okHttpClientProvider = okHttpClientProvider;
    this.gsonProvider = gsonProvider;
  }

  @Override
  public ClaudeAiService get() {
    return newInstance(contextProvider.get(), okHttpClientProvider.get(), gsonProvider.get());
  }

  public static ClaudeAiService_Factory create(javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<OkHttpClient> okHttpClientProvider,
      javax.inject.Provider<Gson> gsonProvider) {
    return new ClaudeAiService_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(okHttpClientProvider), Providers.asDaggerProvider(gsonProvider));
  }

  public static ClaudeAiService_Factory create(Provider<Context> contextProvider,
      Provider<OkHttpClient> okHttpClientProvider, Provider<Gson> gsonProvider) {
    return new ClaudeAiService_Factory(contextProvider, okHttpClientProvider, gsonProvider);
  }

  public static ClaudeAiService newInstance(Context context, OkHttpClient okHttpClient, Gson gson) {
    return new ClaudeAiService(context, okHttpClient, gson);
  }
}
