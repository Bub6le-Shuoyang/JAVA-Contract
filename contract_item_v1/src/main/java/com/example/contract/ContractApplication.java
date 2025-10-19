package com.example.contract;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import javax.sql.DataSource;
import java.sql.Connection;

@SpringBootApplication
public class ContractApplication {
//    @Autowired
//    private DataSource dataSource;

    public static void main(String[] args) {
        SpringApplication.run(ContractApplication.class, args);
//        try {
//            Class.forName("com.mysql.cj.jdbc.Driver");
//            System.out.println("MySQL驱动类加载成功！");
//        } catch (ClassNotFoundException e) {
//            System.err.println("MySQL驱动类加载失败！");
//            e.printStackTrace();
//        }
//        SpringApplication.run(ContractApplication.class, args);
    }

//    @Override
//    public void run(String... args) throws Exception {
//        System.out.println("DataSource: " + dataSource);
//        try (Connection conn = dataSource.getConnection()) {
//            System.out.println("Connection Test: " + conn.isValid(2));
//        }
//    }
}