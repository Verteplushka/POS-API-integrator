package edu.itmo.posintegrator.util;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "pos")
@Getter
@Setter
public class PosProperties {
    private Iiko iiko = new Iiko();
    private Rkeeper rkeeper = new Rkeeper();

    @Getter
    @Setter
    public static class Iiko {
        private String baseUrl;
    }

    @Getter
    @Setter
    public static class Rkeeper {
        private String baseUrl;
    }
}