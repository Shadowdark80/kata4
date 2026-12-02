package software.ulpgc.katas.architecture.model;

public record Book(int id, String title, String author, int year) {
    public boolean isWrittenBy(String authorName) {
        return author.toLowerCase().contains(authorName.trim().toLowerCase());
    }
}
