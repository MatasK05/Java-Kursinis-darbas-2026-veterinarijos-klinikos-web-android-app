package com.mkam.kursinis.api;

import com.mkam.kursinis.db.Database;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;

//spring only serves HTTP, database work is done by the shared core module
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class})
public class ApiApplication {

    public static void main(String[] args) {
        Database.connect();
        SpringApplication.run(ApiApplication.class, args);
    }

    @PreDestroy
    public void closeDatabase() {
        Database.disconnect();
    }
}
