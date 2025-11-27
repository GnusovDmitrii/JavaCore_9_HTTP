import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Comparator;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        new Main().process();
    }

    public void process() {
        try {
            System.out.println("🐱 Загружаем факты о кошках...");

            var allFacts = getAllCatFacts();
            var votedFacts = filterFactsWithUpvotes(allFacts);

            displayResults(allFacts, votedFacts);

        } catch (Exception e) {
            System.err.println("❌ Ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private List<CatFact> getAllCatFacts() throws Exception {
        var httpClient = createHttpClient();
        var request = new HttpGet("https://raw.githubusercontent.com/netology-code/jd-homeworks/master/http/task1/cats");

        try (httpClient; var response = httpClient.execute(request)) {
            validateResponse(response);
            var json = EntityUtils.toString(response.getEntity());
            return parseJsonToCatFacts(json);
        }
    }

    private CloseableHttpClient createHttpClient() {
        return HttpClientBuilder.create()
                .setDefaultRequestConfig(RequestConfig.custom()
                        .setConnectTimeout(5000)
                        .setSocketTimeout(30000)
                        .setRedirectsEnabled(false)
                        .build())
                .build();
    }

    private void validateResponse(CloseableHttpResponse response) {
        var statusCode = response.getStatusLine().getStatusCode();
        if (statusCode != 200) {
            throw new RuntimeException("Сервер вернул код: " + statusCode);
        }
    }

    private List<CatFact> parseJsonToCatFacts(String json) throws Exception {
        var mapper = new ObjectMapper();
        return mapper.readValue(json, new TypeReference<List<CatFact>>() {});
    }

    private List<CatFact> filterFactsWithUpvotes(List<CatFact> facts) {
        return facts.stream()
                .filter(CatFact::hasUpvotes)
                .sorted(Comparator.comparing(CatFact::upvotes).reversed())
                .toList();
    }

    private void displayResults(List<CatFact> allFacts, List<CatFact> votedFacts) {
        // Статистика
        System.out.println("""
            🎯 РЕЗУЛЬТАТЫ ОБРАБОТКИ
            =======================
            """);

        System.out.printf("Всего получено фактов: %d%n", allFacts.size());
        System.out.printf("Отфильтровано (с голосами): %d%n", votedFacts.size());
        System.out.printf("Исключено (upvotes = null): %d%n", allFacts.size() - votedFacts.size());
        System.out.println();

        // Факты с голосами
        if (votedFacts.isEmpty()) {
            System.out.println("⚠️ Нет фактов с голосами");
        } else {
            System.out.println("""
                🏆 ФАКТЫ С НАИБОЛЬШИМ КОЛИЧЕСТВОМ ГОЛОСОВ:
                """);

            votedFacts.forEach(fact -> {
                var emoji = switch (fact.upvotes()) {
                    case null -> "⚪";
                    case Integer i when i > 10 -> "🔥";
                    case Integer i when i > 5 -> "⭐";
                    default -> "👍";
                };

                System.out.printf("""
                    %s %d голосов
                       📝 %s
                       👤 Автор: %s
                       🆔 ID: %s
                    %n""", emoji, fact.upvotes(), fact.text(), fact.user(), fact.id());
            });
        }
    }
}