package software.ulpgc.katas.architecture.dtos;

import software.ulpgc.katas.architecture.model.Book;

public record BookRequest(String title, String author, int year) {
    public Book toBook(int id){
        return new Book(id, title.trim(), author.trim(), year);
    }
}
