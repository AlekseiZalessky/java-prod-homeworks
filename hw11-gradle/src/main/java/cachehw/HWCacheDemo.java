package cachehw;

import core.repository.DataTemplateHibernate;
import core.repository.HibernateUtils;
import core.sessionmanager.TransactionManagerHibernate;
import crm.dbmigrations.MigrationsExecutorFlyway;
import crm.model.Address;
import crm.model.Client;
import crm.model.Phone;
import crm.service.DbServiceClientImpl;
import org.hibernate.cfg.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class HWCacheDemo {
    private static final Logger logger = LoggerFactory.getLogger(HWCacheDemo.class);

    public static void main(String[] args) {
        new HWCacheDemo().demo();
    }

    private void demo() {
        HwCache<String, Integer> cache = new MyCache<>();

        // пример, когда Idea предлагает упростить код, при этом может появиться "спец"-эффект
        @SuppressWarnings("java:S1604")
        HwListener<String, Integer> listener = new HwListener<String, Integer>() {
            @Override
            public void notify(String key, Integer value, String action) {
                logger.info("key:{}, value:{}, action: {}", key, value, action);
            }
        };

        cache.addListener(listener);
        cache.put("1", 1);

        logger.info("getValue:{}", cache.get("1"));
        cache.remove("1");
        cache.removeListener(listener);

        var configuration = new Configuration().configure("hibernate.cfg.xml");

        var dbUrl = configuration.getProperty("hibernate.connection.url");
        var dbUserName = configuration.getProperty("hibernate.connection.username");
        var dbPassword = configuration.getProperty("hibernate.connection.password");

        new MigrationsExecutorFlyway(dbUrl, dbUserName, dbPassword).executeMigrations();


        var sessionFactory = HibernateUtils.buildSessionFactory(
                configuration,
                Client.class,
                Phone.class,
                Address.class
        );

        var transactionManager = new TransactionManagerHibernate(sessionFactory);
        var clientTemplate = new DataTemplateHibernate<>(Client.class);
        var clientCache = new MyCache<Long, Client>();
        var dbServiceClient = new DbServiceClientImpl(transactionManager, clientTemplate, clientCache);



        var address = new Address(null, "Pushkina 1");
        var phone = new Phone(null, "+375291234567", null);
        var client = new Client(null, "cacheDemoClient");
        client.setAddress(address);
        client.setPhones(List.of(phone));
        phone.setClient(client);

        var saved = dbServiceClient.saveClient(client);
        logger.info("saved client: {}", saved);

        long startDb = System.currentTimeMillis(); /// бд
        var fromDb = dbServiceClient.getClient(saved.getId()).orElseThrow();
        long dbTime = System.currentTimeMillis() - startDb;
        logger.info("first getClient (DB): {} ms, client: {}", dbTime, fromDb);

        long startCache = System.currentTimeMillis();  // кэш
        var fromCache = dbServiceClient.getClient(saved.getId()).orElseThrow();
        long cacheTime = System.currentTimeMillis() - startCache;
        logger.info("second getClient (cache): {} ms, client: {}", cacheTime, fromCache);


        HwCache<Object, String> weakCache = new MyCache<>();
        Object key = new Object();
        weakCache.put(key, "value");
        logger.info("weakCache get before GC: {}", weakCache.get(key));

        key = null;
        System.gc();
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        logger.info("weakCache get after GC (key is unreachable): {}", weakCache.get(key));
    }

}
