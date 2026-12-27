package ru.netology;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;

import java.io.FileOutputStream;
import java.io.IOException;

public class NasaDownloader {
    public static final String API_KEY = "wBGbMDgthnLWDwJG8M7J7gTBptfQzpdFnK6mfmnM";
    public static final String NASA_URI =
            "https://" + "api." + "nasa" + ".gov/planetary/apod?api_key=" + API_KEY;

    public static void main(String[] args) {
        try (CloseableHttpClient httpClient = HttpClientBuilder.create()
                .setDefaultRequestConfig(RequestConfig.custom()
                        .setConnectTimeout(5000)
                        .setSocketTimeout(30000)
                        .setRedirectsEnabled(true)
                        .build())
                .build()) {

            HttpGet request = new HttpGet(NASA_URI);
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                int statusCode = response.getStatusLine().getStatusCode();
                String body = EntityUtils.toString(response.getEntity());

                if (statusCode != 200) {
                    System.out.println("Сервер NASA временно недоступен (код " + statusCode + "): " + body);
                    return;
                }

                ObjectMapper mapper = new ObjectMapper();
                NasaResponse nasaResponse = mapper.readValue(body, NasaResponse.class);

                String imageUrl = nasaResponse.getUrl();
                System.out.println("Заголовок: " + nasaResponse.getTitle());

                String fileName = imageUrl.substring(imageUrl.lastIndexOf('/') + 1);
                if (fileName.contains("?")) {
                    fileName = fileName.substring(0, fileName.indexOf('?'));
                }

                HttpGet imageRequest = new HttpGet(imageUrl);
                try (CloseableHttpResponse imageResponse = httpClient.execute(imageRequest);
                     FileOutputStream fos = new FileOutputStream(fileName)) {

                    fos.write(imageResponse.getEntity().getContent().readAllBytes());
                    System.out.println("Файл успешно сохранён: " + fileName);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
