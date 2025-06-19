package com.dominikdorn.javavienna.portal.adapter.out.graphql;

import com.dominikdorn.javavienna.portal.domain.model.CountryRecord;
import com.dominikdorn.javavienna.portal.port.out.CountryPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class CountryGraphQLAdapter implements CountryPort {

    private final HttpSyncGraphQlClient httpSyncGraphQlClient;
    private RestClient restClient;

    public CountryGraphQLAdapter() {
        restClient = RestClient.create("https://countries.trevorblades.com/");
        httpSyncGraphQlClient = HttpSyncGraphQlClient.create(restClient);
    }

    @Override
    public List<CountryRecord> fetchCountryList() {
        var document = """
                    {
                        countries{
                            name,
                            capital, 
                            code
                          }
                }
                """;

        List<CountryRecord> countries =
                httpSyncGraphQlClient.document(document)
                .retrieveSync("countries")
                .toEntity(new ParameterizedTypeReference<>() {});

        return countries ;
    }

    @Override
    public List<CountryRecord> searchCountriesByPrefix(String prefix) {
        String queryDocument = """
                query($prefix: String!) {
                    countries(filter: {name: {regex: $prefix}}) {
                        name
                        capital,
                        code
                    }
                }
                """;

         return Objects.requireNonNull(httpSyncGraphQlClient.document(queryDocument)
                 .variables(Map.of("prefix", "^" + prefix))
                 .retrieve("countries")
                 .toEntityList(CountryRecord.class).block());


    }
}