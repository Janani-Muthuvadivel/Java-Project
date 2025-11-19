package LibraryManagement;
import java.io.*;
import java.util.*;
import java.time.*;
import java.time.format.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class User {
    int id;
    String name;
    boolean isPremiumHolder;
    ArrayList<Book> borrowedBooks;
    ArrayList<Integer> borrowedBookIds;
    double fineAmount;
    int booksRead;
    ArrayList<String> readTitles;
    String borrowFile = "borrowedBooks.txt";
    ArrayList<LocalDate> dates;
    String password;
    String brightRed = "\u001b[31m";
    String reset = "\u001b[0m";
    String yellow = "\u001b[33m";
    String blue = "\u001b[34m";
    String green = "\u001b[32m";

    User(int id, String name, boolean isPremium, String password) {
        this.id = id;
        this.name = name;
        this.isPremiumHolder = isPremium;
        this.borrowedBooks = new ArrayList<Book>();
        this.borrowedBookIds = new ArrayList<Integer>();
        this.dates = new ArrayList<LocalDate>();
        this.fineAmount = 0.0;
        this.booksRead = 0;
        this.readTitles = new ArrayList<String>();
        this.password = password;
    }

    boolean returnBook(Library lib) {
        Scanner sc = new Scanner(System.in);
        for (int i = 0; i < borrowedBooks.size(); i++) {
            System.out.println((i + 1) + ". " + borrowedBooks.get(i).displayToBorrower()+brightRed+dates.get(i)+reset + " Due date: "+getDueDateInfo(dates.get(i)));
        }
        if (borrowedBooks.size() > 0) {
            System.out.print(green+"Enter serial number to return: "+reset);
            int choice = sc.nextInt();
            sc.nextLine();
            BufferedReader br = null;
            for (int i = 0; i < borrowedBooks.size(); i++) {
                Book b = borrowedBooks.get(i);
                if ((i + 1) == choice) {
                    lib.appendTransaction(LocalDate.now()+": Book "+b.title+" returned by the User "+name);
                    borrowedBooks.remove(i);
                    borrowedBookIds.remove(i);
                    b.isAvailable = true;
                    booksRead += 1;
                    readTitles.add(b.title);
                    lib.rewriteBorrowRecords();
                    return true;

                }
            }
        }
        return false;

    }

    boolean payFine(double amount, Library lib) {
        if (amount != fineAmount)
            return false;
        fineAmount -= amount;
        lib.totalFund += amount;
        lib.appendTransaction(LocalDate.now()+": User "+name+" paid a fine amount of "+amount+" rupees to the Library");
        return true;

    }

    boolean donateBook(Book book, Library lib) {
        lib.books.add(book);
        lib.appendTransaction(LocalDate.now()+": User "+name+" donated a Book "+book.title+" to the Library");
        lib.rewriteBookFile();
        return true;
    }

    String display() {
        return "Name: " + yellow+name + reset+" | Premium: " + isPremiumHolder;
    }

    String getDueDateInfo(LocalDate givenDate) {
        LocalDate dueDate = isPremiumHolder ? givenDate.plusDays(10) : givenDate.plusDays(5);
        LocalDate today = LocalDate.now();
        long daysDiff = ChronoUnit.DAYS.between(today, dueDate);
        String status;
        if (daysDiff > 0) {
            status = brightRed+daysDiff + reset+" days remaining to submit.";
        } else if (daysDiff == 0) {
            status = brightRed+"Due today!"+reset;
        } else {
            status = brightRed+Math.abs(daysDiff) + reset+" days overdue!";
        }
        return dueDate + " | " + status;
    }
}