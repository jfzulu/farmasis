package dev.jfzulu.farmasis.service;

import dev.jfzulu.farmasis.entity.Provider;
import java.util.List;

public interface ProviderService {
    List<Provider> getAllProviders();
    void saveProvider(Provider provider);
    Provider getProviderById(Long id);
    void deleteProviderById(Long id);
}
