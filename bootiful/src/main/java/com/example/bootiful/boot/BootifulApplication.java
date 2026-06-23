package com.example.bootiful.boot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.data.annotation.Id;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Indexed;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.lang.annotation.*;
import java.util.Collection;

@SpringBootApplication
public class BootifulApplication {

    public static void main(String[] args) {
        var genericApplicationContext = (ApplicationContext)
                SpringApplication.run(BootifulApplication.class, args);
        var bean = genericApplicationContext.getBean(DogRepository.class);
        test(bean);
    }

    static void test(DogRepository dogRepository) {
        var logan = dogRepository.save(new Dog(-1, "Logan"));
        Assert.state(logan.id() > 0, "the id must be non-null");
        dogRepository.findAll().forEach(IO::println);
    }


}

record Dog(@Id int id, String name) {
}

interface DogRepository extends ListCrudRepository <Dog , Integer>  {
//    Collection<Dog> findAll();
//
//    Dog findById(Integer id);
//
//    Dog save(Dog dog);
}

//@Target(ElementType.TYPE)
//@Retention(RetentionPolicy.RUNTIME)
//@Documented
//@Indexed
//@Component
//@interface ToyotaComponent {
//    String value() default "";
//}

/*
@ToyotaComponent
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

 */