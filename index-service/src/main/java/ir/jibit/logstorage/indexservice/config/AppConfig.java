package ir.jibit.logstorage.indexservice.config;


import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.Header;
import org.apache.http.HttpHeaders;
import org.apache.http.HttpHost;
import org.apache.http.impl.nio.reactor.IOReactorConfig;
import org.apache.http.message.BasicHeader;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

@Slf4j
@Configuration
@PropertySource(value = {"classpath:config.properties"}, encoding = "UTF-8")
public class AppConfig {

    @Value("${elasticsearch.address}")
    private List<String> ELASTIC_ADDRESSES;

    @Value("${elasticsearch.timeout.socket}")
    private int socketTimeOut;

    @Value("${elasticsearch.timeout.connection}")
    private int connectionTimeOut;

    @Value("${elasticsearch.timeout.connection-request:5000}")
    private int connectionRequestTimeout;

    @Bean
    public RestHighLevelClient client() {

        log.info("Starting connection with url {}", String.join(",", ELASTIC_ADDRESSES));

        HttpHost[] httpHosts = ELASTIC_ADDRESSES.stream().map(address -> {
            try {
                URI uri = new URI(address);
                String host = uri.getHost();
                int port = uri.getPort() != -1 ? uri.getPort() : 9200;
                String scheme = uri.getScheme() != null ? uri.getScheme() : "http";
                return new HttpHost(host, port, scheme);
            } catch (URISyntaxException e) {
                throw new IllegalArgumentException("Invalid Elasticsearch address: " + address, e);
            }
        }).toArray(HttpHost[]::new);

        return new RestHighLevelClient(
                RestClient.builder(httpHosts)
                        .setRequestConfigCallback(requestConfigBuilder -> requestConfigBuilder
                                .setConnectTimeout(connectionTimeOut)
                                .setSocketTimeout(socketTimeOut)
                                .setConnectionRequestTimeout(connectionRequestTimeout)
                        )

                        .setDefaultHeaders(compatibilityHeaders())
                        .setHttpClientConfigCallback(httpAsyncClientBuilder ->
                                httpAsyncClientBuilder
                                        .setDefaultIOReactorConfig(IOReactorConfig.custom()
                                                .setSoKeepAlive(true)
                                                .build())
                        )
        );
    }

    private Header[] compatibilityHeaders() {
        return new Header[]{
                new BasicHeader(HttpHeaders.ACCEPT, "application/vnd.elasticsearch+json;compatible-with=7"),
                new BasicHeader(HttpHeaders.CONTENT_TYPE, "application/vnd.elasticsearch+json;compatible-with=7")
        };
    }

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

}
