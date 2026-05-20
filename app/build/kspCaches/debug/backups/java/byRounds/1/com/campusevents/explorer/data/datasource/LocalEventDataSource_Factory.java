package com.campusevents.explorer.data.datasource;

import android.content.Context;
import com.google.gson.Gson;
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
public final class LocalEventDataSource_Factory implements Factory<LocalEventDataSource> {
  private final Provider<Context> contextProvider;

  private final Provider<Gson> gsonProvider;

  public LocalEventDataSource_Factory(Provider<Context> contextProvider,
      Provider<Gson> gsonProvider) {
    this.contextProvider = contextProvider;
    this.gsonProvider = gsonProvider;
  }

  @Override
  public LocalEventDataSource get() {
    return newInstance(contextProvider.get(), gsonProvider.get());
  }

  public static LocalEventDataSource_Factory create(javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<Gson> gsonProvider) {
    return new LocalEventDataSource_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(gsonProvider));
  }

  public static LocalEventDataSource_Factory create(Provider<Context> contextProvider,
      Provider<Gson> gsonProvider) {
    return new LocalEventDataSource_Factory(contextProvider, gsonProvider);
  }

  public static LocalEventDataSource newInstance(Context context, Gson gson) {
    return new LocalEventDataSource(context, gson);
  }
}
