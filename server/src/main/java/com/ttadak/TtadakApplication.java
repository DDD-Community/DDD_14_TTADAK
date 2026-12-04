package com.ttadak;

import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TtadakApplication {

    // 빈이 만들어지기 전에 맞추고, main을 거치지 않는 테스트에도 적용되게 클래스 초기화에 둔다.
    static {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Seoul"));
    }

    public static void main(String[] args) {
        SpringApplication.run(TtadakApplication.class, args);
    }

}
