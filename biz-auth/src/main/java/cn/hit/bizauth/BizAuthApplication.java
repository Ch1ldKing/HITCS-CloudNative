package cn.hit.bizauth;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient
@MapperScan({"cn.hit.bizauth.mapper"})
@SpringBootApplication
public class BizAuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(BizAuthApplication.class, args);
    }

}
