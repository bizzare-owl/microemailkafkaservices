package org.bizzareowl.microemailkafkaservices;

import org.bizzareowl.microemailkafkaservices.kafka.CodeRequestListener;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

@SpringBootApplication
public class Codes {

    public static void main(String[] args) {
        ApplicationContext applicationContext = SpringApplication.run(Codes.class, args);
        applicationContext.getBean(CodeRequestListener.class).listen();
    }
}
