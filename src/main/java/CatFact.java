import com.fasterxml.jackson.annotation.JsonProperty;

public record CatFact(
        String id,
        String text,
        String type,
        String user,
        Integer upvotes
) {
    @Override
    public String toString() {
        return """
            ID: %s
            Факт: %s
            Автор: %s
            Голосов: %d
            """.formatted(id, text, user, upvotes);
    }

    public boolean hasUpvotes() {
        return upvotes != null;
    }
}