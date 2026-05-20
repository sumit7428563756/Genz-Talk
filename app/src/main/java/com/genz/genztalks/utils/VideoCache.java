package com.genz.genztalks.utils;

import android.content.Context;

import androidx.annotation.OptIn;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.database.DatabaseProvider;
import androidx.media3.database.StandaloneDatabaseProvider;
import androidx.media3.datasource.cache.CacheEvictor;
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor;
import androidx.media3.datasource.cache.SimpleCache;

import java.io.File;

@UnstableApi
public class VideoCache {

    private static SimpleCache simpleCache;

    @OptIn(markerClass = UnstableApi.class)
    public static SimpleCache getInstance(Context context) {
        if (simpleCache == null) {
            File cacheDir = new File(context.getCacheDir(), "media_cache");

            CacheEvictor evictor = new LeastRecentlyUsedCacheEvictor(50 * 1024 * 1024);

            DatabaseProvider databaseProvider = new StandaloneDatabaseProvider(context);

            simpleCache = new SimpleCache(cacheDir, evictor, databaseProvider);
        }
        return simpleCache;
    }
}
