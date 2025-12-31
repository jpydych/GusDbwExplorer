package com.pydych.jan.gusdbw.api;

import com.pydych.jan.gusdbw.model.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ApiClient {
    private static final String BASE_URL = "https://api-dbw.stat.gov.pl";
    private final OkHttpClient client;
    private final ObjectMapper mapper;
    private String apiKey;
    private String lang = "en";

    public ApiClient() {
        this.client = new OkHttpClient();
        this.mapper = new ObjectMapper();
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public void setLang(String lang) {
        this.lang = lang;
    }

    public List<Area> fetchAreas() throws IOException {
        String url = BASE_URL + "/api/area/area-area?lang=" + lang;
        return fetchList(url, new TypeReference<List<Area>>() {});
    }

    public List<Variable> fetchVariables(int areaId) throws IOException {
        String url = BASE_URL + "/api/area/area-variable?id-obszaru=" + areaId + "&lang=" + lang;
        return fetchList(url, new TypeReference<List<Variable>>() {});
    }

    public VariableMeta fetchVariableMeta(int variableId) throws IOException {
        String url = BASE_URL + "/api/variable/variable-meta?id-zmiennej=" + variableId + "&lang=" + lang;
        Request request = buildRequest(url);
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);
            String body = response.body().string();
            try {
                return mapper.readValue(body, VariableMeta.class);
            } catch (Exception e) {
                List<VariableMeta> list = mapper.readValue(body, new TypeReference<List<VariableMeta>>() {});
                if (list != null && !list.isEmpty()) return list.get(0);
                throw new IOException("Empty or invalid meta response");
            }
        }
    }

    public List<SectionPosition> fetchSectionPositions(int sectionId) throws IOException {
        String url = BASE_URL + "/api/variable/variable-section-position?id-przekroj=" + sectionId + "&lang=" + lang;
        return fetchList(url, new TypeReference<List<SectionPosition>>() {});
    }
    
    public List<Period> fetchPeriods(int frequencyId) throws IOException {
        String url = BASE_URL + "/api/dictionaries/periods-dictionary?page-size=5000&lang=" + lang;
        Request request = buildRequest(url);
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);
            JsonNode root = mapper.readTree(response.body().string());
            if (root.has("data")) {
                List<Period> allPeriods = mapper.convertValue(root.get("data"), new TypeReference<List<Period>>() {});
                return allPeriods.stream()
                        .filter(p -> p.getFrequencyId() == frequencyId)
                        .collect(Collectors.toList());
            }
            return Collections.emptyList();
        }
    }

    public List<Unit> fetchUnits() throws IOException {
        String url = BASE_URL + "/api/dictionaries/way-of-presentation?page-size=5000&lang=" + lang;
        Request request = buildRequest(url);
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);
            JsonNode root = mapper.readTree(response.body().string());
            if (root.has("data")) {
                return mapper.convertValue(root.get("data"), new TypeReference<List<Unit>>() {});
            }
            return Collections.emptyList();
        }
    }

    public List<DataPoint> fetchData(int variableId, int sectionId, int year, int periodId) throws IOException {
        List<DataPoint> allData = new java.util.ArrayList<>();
        int currentPage = 0;
        int pageCount = 1;

        do {
            String url = BASE_URL + "/api/variable/variable-data-section?id-zmienna=" + variableId + 
                         "&id-przekroj=" + sectionId + "&id-rok=" + year + "&id-okres=" + periodId + 
                         "&lang=" + lang + "&numer-strony=" + currentPage;
            Request request = buildRequest(url);
            try (Response response = client.newCall(request).execute()) {
                if (response.code() == 404) break;
                if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);
                JsonNode root = mapper.readTree(response.body().string());
                if (root.has("data")) {
                    List<DataPoint> pageData = mapper.convertValue(root.get("data"), new TypeReference<List<DataPoint>>() {});
                    allData.addAll(pageData);
                }
                if (currentPage == 0 && root.has("page-count")) {
                    pageCount = root.get("page-count").asInt();
                }
                currentPage++;
                
                if (currentPage < pageCount) {
                    try {
                        Thread.sleep(200); // Max 5 requests/sec to stay within unregistered limits
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        } while (currentPage < pageCount);

        return allData;
    }

    private Request buildRequest(String url) {
        Request.Builder builder = new Request.Builder().url(url);
        if (apiKey != null && !apiKey.isEmpty()) {
            builder.addHeader("X-ClientId", apiKey);
        }
        return builder.build();
    }

    private <T> T fetchList(String url, TypeReference<T> typeReference) throws IOException {
        Request request = buildRequest(url);
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);
            return mapper.readValue(response.body().string(), typeReference);
        }
    }
}
