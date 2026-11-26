package tz.com.jotStakeholder.jotStakeHolderService.cache;

import java.util.List;


public interface CacheService {

    List<String> getCachedDataList(Class<?> entity);

    void cacheDataList(Class<?> entity, List<String> data);

    void evict(Class<?> entity);
}
