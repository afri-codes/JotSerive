package tz.com.jotStakeholder.jotStakeHolderService.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class CacheServiceImpl implements CacheService {

    private static final String CACHE_NAME = "lookupData";

    private final CacheManager cacheManager;

    @Override
    @SuppressWarnings("unchecked")
    public List<String> getCachedDataList(Class<?> entity) {
        Cache cache = getCache();
        if (cache == null)
            return null;
        Cache.ValueWrapper wrapper = cache.get(entity.getSimpleName());
        return wrapper == null ? null : (List<String>) wrapper.get();
    }

    @Override
    public void cacheDataList(Class<?> entity, List<String> data) {
        Cache cache = getCache();
        if (cache != null)
            cache.put(entity.getSimpleName(), data);
    }

    @Override
    public void evict(Class<?> entity) {
        Cache cache = getCache();
        if (cache != null)
            cache.evict(entity.getSimpleName());
    }

    private Cache getCache() {
        Cache cache = cacheManager.getCache(CACHE_NAME);
        if (cache == null)
            log.warn("[CacheServiceImpl]:: cache '{}' not available", CACHE_NAME);
        return cache;
    }
}
