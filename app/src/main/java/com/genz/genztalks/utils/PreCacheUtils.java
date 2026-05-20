package com.genz.genztalks.utils;

import android.content.Context;
import android.net.Uri;

import androidx.annotation.OptIn;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.DataSpec;
import androidx.media3.datasource.DefaultDataSource;
import androidx.media3.datasource.cache.CacheDataSource;
import androidx.media3.datasource.cache.CacheKeyFactory;
import androidx.media3.datasource.cache.CacheWriter;
import androidx.media3.datasource.cache.SimpleCache;

public class PreCacheUtils {

    @OptIn(markerClass = UnstableApi.class)
    public static void preCacheVideo(Context context, String url) {

        try {
            SimpleCache cache = VideoCache.getInstance(context);

            long maxBytesToCache = 5 * 1024 * 1024; // 5MB

            DataSpec dataSpec = new DataSpec.Builder()
                    .setUri(Uri.parse(url))
                    .setLength(maxBytesToCache)
                    .build();

            String key = CacheKeyFactory.DEFAULT.buildCacheKey(dataSpec);

            // already cached? skip
            if (!cache.getCachedSpans(key).isEmpty()) return;

            DataSource.Factory upstreamFactory =
                    new DefaultDataSource.Factory(context);

            CacheDataSource.Factory cacheDataSourceFactory =
                    new CacheDataSource.Factory()
                            .setCache(cache)
                            .setUpstreamDataSourceFactory(upstreamFactory)
                            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR);

            CacheWriter cacheWriter = new CacheWriter(
                    cacheDataSourceFactory.createDataSource(),
                    dataSpec,
                    null,
                    null
            );

            new Thread(() -> {
                try {
                    cacheWriter.cache();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
