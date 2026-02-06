package education;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import static education.HttpDemo.createCofigHttpClient;

public class Main {
     static void main(String[] args) {
        final String REMOTE_SERVICE_URI =
                "https://raw.githubusercontent.com/netology-code/jd-homeworks/master/http/task1/cats";
        final ObjectMapper objectMapper = new ObjectMapper();

        try (CloseableHttpClient httpClient = createCofigHttpClient()) { // создаем клиент
            HttpGet request = new HttpGet(REMOTE_SERVICE_URI); // создаем запрос
            request.setHeader("Accept", "application/json"); // устанавливаем заголовок Accept


            try (CloseableHttpResponse response = httpClient.execute(request)) { // отправляем запрос
                // обрабатываем заголовки ответа
                for (var header : response.getAllHeaders()) {
                    System.out.println(header.getName() + ": " + header.getValue());
                }
                //парсим JSON → List<Animal>
                List<Animal> animals = objectMapper.readValue(response.getEntity().getContent(),
                        new TypeReference<List<Animal>>() {
                        });
                // фильтруем по upvotes
                List<Animal> animalsCats = animals.stream()
                        .filter(animal -> animal.getUpvotes() != null && animal.getUpvotes() > 0)
                        .collect(Collectors.toList());

               // animalsCats.forEach(System.out::println); // Не подходит, корявый вывод
                for (Animal cat : animalsCats) {
                    System.out.println("id: " + cat.getId());
                    System.out.println("text: " + cat.getText());
                    System.out.println("type: " + cat.getType());
                    System.out.println("user: " + cat.getUser());
                    System.out.println("upvotes: " + cat.getUpvotes() + "\n");
                }
            }

        } catch (IOException e) {
            System.out.println(e.getMessage());
            e.printStackTrace();
        }
    }
}