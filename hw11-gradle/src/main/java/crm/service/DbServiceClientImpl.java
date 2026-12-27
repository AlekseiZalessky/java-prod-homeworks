package crm.service;

import java.util.List;
import java.util.Optional;

import cachehw.HwCache;
import core.repository.DataTemplate;
import core.sessionmanager.TransactionManager;
import crm.model.Client;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class DbServiceClientImpl implements DBServiceClient {
    private static final Logger log = LoggerFactory.getLogger(DbServiceClientImpl.class);

    private final DataTemplate<Client> clientDataTemplate;
    private final TransactionManager transactionManager;
    private final HwCache<Long, Client>  clientCache;

    public DbServiceClientImpl(TransactionManager transactionManager, DataTemplate<Client> clientDataTemplate, HwCache<Long, Client> clientCache) {
        this.transactionManager = transactionManager;
        this.clientDataTemplate = clientDataTemplate;
        this.clientCache = clientCache;
    }

    @Override
    public Client saveClient(Client client) {
        return transactionManager.doInTransaction(session -> {
            Client savedClient;
            if (client.getId() == null) {
                savedClient = clientDataTemplate.insert(session, client);
                log.info("created client: {}", savedClient);
            } else {
                savedClient = clientDataTemplate.update(session, client);
                log.info("updated client: {}", savedClient);
            }
            clientCache.put(savedClient.getId(), savedClient);
            return savedClient;
        });
    }

    @Override
    public Optional<Client> getClient(long id) {
        Client cached = clientCache.get(id);
        if (cached != null) {
            log.info("client from cache: {}", cached);
            return Optional.of(cached);
        }

        return transactionManager.doInReadOnlyTransaction(session -> {
            var clientOptional = clientDataTemplate.findById(session, id);
            clientOptional.ifPresent(c -> clientCache.put(id, c));
            log.info("client from db: {}", clientOptional);
            return clientOptional;
        });
    }

    @Override
    public List<Client> findAll() {
        return transactionManager.doInReadOnlyTransaction(session -> {
            var clientList = clientDataTemplate.findAll(session);
            clientList.forEach(c -> clientCache.put(c.getId(), c));
            log.info("clientList:{}", clientList);
            return clientList;
        });
    }
}