package LibraryManagement;
public class Book {
    int id;
    String title;
    String author;
    String category;
    int timesBorrowed;
    boolean isAvailable = true;
    String orange = "\u001b[38;5;205m";
    String reset = "\u001b[0m";
    String red = "\u001B[31m";

    Book(int id, String title, String author, String category) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.timesBorrowed = 0;
    }

    Book(int id, String title, String author, String category, int timesBorrowed, boolean isAvailable) {
        this(id, title, author, category);
        this.timesBorrowed = timesBorrowed;
        this.isAvailable = isAvailable;
    }

    String display() {
        return orange + title + reset + " | Author: " + author + 
                " | Category: " + red+category+reset + " | BorrowedTimes: " + timesBorrowed + " | Is Available: " + red + isAvailable + reset;
    }

    String displayToBorrower(){
        return orange + title + reset + " borrowed on ";
    }
}
