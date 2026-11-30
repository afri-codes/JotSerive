package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.services;

import java.util.Collection;
import java.util.LinkedHashMap;


public interface DocumentStorage {

    void storeAll(String directory, LinkedHashMap<String, byte[]> files);

    byte[] read(String path);

    void removeAll(Collection<String> paths);
}
