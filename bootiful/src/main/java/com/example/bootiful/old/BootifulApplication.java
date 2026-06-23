package com.example.bootiful.old;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.Assert;

import javax.sql.DataSource;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collection;

// spring framework:
// - dependency injection
// - portable service abstractions
// - aop (aspect oriented programming)

// spring boot
// - autoconfiguration
class TxBeanPostProcessor implements BeanPostProcessor {

    @SuppressWarnings("unchecked")
    static <T> T transactional(T target, Class<?>[] interfaces) {
        var o = Proxy.newProxyInstance(target.getClass().getClassLoader(), interfaces, new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                IO.println("start " + method.getName());
                // start a stopwatch
                // start a tx
                var result = method.invoke(target, args);
                // stop a stopwatch
                // stop a tx
                IO.println("stop " + method.getName());
                return result;
            }
        });
        return (T) o;
    }

    @Override
    public @Nullable Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        IO.println("inspecting " + bean + " with bean name " + beanName);
        if (bean instanceof Tx tx) {
            return transactional(tx, bean.getClass().getInterfaces());
        }
        return bean;
    }
}

@ComponentScan
@PropertySource("classpath:/my.properties")
@Configuration // <- java config
class MyApplicationConfiguration {

    @Bean
    static TxBeanPostProcessor txBeanPostProcessor() {
        return new TxBeanPostProcessor();
    }

    @Bean
    DriverManagerDataSource dataSource(Environment environment) {
        var url = environment.getProperty("spring.datasource.url");
        var user = environment.getProperty("spring.datasource.username");
        var pw = environment.getProperty("spring.datasource.password");
        return new DriverManagerDataSource(url, user, pw);
    }

    @Bean
    JdbcClient jdbcClient(DataSource dataSource) {
        return JdbcClient.create(dataSource);
    }

 /*   @Bean
    DefaultDogRepository dogRepository(JdbcClient jdbcClient) {
        return new DefaultDogRepository(jdbcClient);
    }*/

    @Bean
    DataSourceTransactionManager dataSourceTransactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    @Bean
    TransactionTemplate transactionTemplate(PlatformTransactionManager transactionManager) {
        return new TransactionTemplate(transactionManager);
    }


}

interface Tx {
}

public class BootifulApplication {

    public static void main(String[] args) {
        var genericApplicationContext = (ApplicationContext) new AnnotationConfigApplicationContext(
                MyApplicationConfiguration.class);
        var bean = genericApplicationContext.getBean(DogRepository.class);
        test(bean);


        /*var db =
        var dogRepository = new DefaultDogRepository(jdbcClient);
        var jdbcPtm = new DataSourceTransactionManager(db);
        var tt = new TransactionTemplate(jdbcPtm);
//        var txDogRepository = new TransactionalDogRepository(dogRepository, tt);
        var txDogRepository = transactional((DogRepository) dogRepository, new Class[]{DogRepository.class});
        test(txDogRepository);*/
    }

    static void test(DogRepository dogRepository) {
        var logan = dogRepository.save(new Dog(-1, "Logan"));
        Assert.state(logan.id() > 0, "the id must be non-null");
        dogRepository.findAll().forEach(IO::println);
    }


}

record Dog(int id, String name) {
}

interface DogRepository {
    Collection<Dog> findAll();

    Dog findById(Integer id);

    Dog save(Dog dog);
}

// java 1.4 gives us JDK proxies

/*
class TransactionalDogRepository implements DogRepository {

    private final DogRepository target;

    private final TransactionTemplate template;

    TransactionalDogRepository(DogRepository target, TransactionTemplate template) {
        this.target = target;
        this.template = template;
    }

    @Override
    public Collection<Dog> findAll() {
        return this.template.execute(status -> target.findAll());
    }

    @Override
    public Dog findById(Integer id) {
        return this.template.execute(_ -> target.findById(id));
    }

    @Override
    public Dog save(Dog dog) {
        return this.template.execute(_ -> target.save(dog));
    }
}
*/

@Component
@Transactional
class DefaultDogRepository implements DogRepository {

    private final JdbcClient jdbc;

    DefaultDogRepository(JdbcClient db) {
        this.jdbc = db;
    }

    private final RowMapper<Dog> dogRowMapper = (res, rowNum) -> new Dog(res.getInt("id"), res.getString("name"));

    @Override
    public Collection<Dog> findAll() {
        return this.jdbc.sql("select * from dog")
                .query(this.dogRowMapper)
                .list();
    }

    @Override
    public Dog findById(Integer id) {
        return this.jdbc.sql("select * from dog where id = ?")
                .params(id)
                .query(this.dogRowMapper)
                .single();
    }

    @Override
    public Dog save(Dog dog) {
        var gkh = new GeneratedKeyHolder();
        this.jdbc.sql("insert into dog(name) values(?)").params(dog.name())
                .update(gkh);
        var idObject = gkh.getKeys().get("id");
        Assert.state(idObject instanceof Number, "the id should be a number");
        if (idObject instanceof Number number) {
            return this.findById(number.intValue());
        }
        throw new IllegalStateException("couldn't write the record correctly!");
    }
}