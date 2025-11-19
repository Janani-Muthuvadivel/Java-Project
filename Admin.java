package LibraryManagement;
import java.io.*;
import java.util.*;
import java.time.*;
import java.time.format.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

class Admin {
    String name;
    Library lib;
    Scanner sc = new Scanner(System.in);

    Admin(String name, Library lib) {
        this.name = name;
        this.lib = lib;
    }

    void addBook(Book book) {
        lib.books.add(book);
        BufferedWriter bw = null;
        try {
            bw = new BufferedWriter(new FileWriter(lib.bookFile, true));
            bw.write("ID: " + book.id + " | " + book.title + " | Author: " + book.author + " | Category: "
                    + book.category + " | Borrowed Times: " + book.timesBorrowed + " | Is available: "
                    + book.isAvailable);
            bw.newLine();
            bw.flush();
        } catch (IOException e) {
            System.out.println("Could not add book: " + e.getMessage());
        } finally {
            try {
                if (bw != null)
                    bw.close();
            } catch (IOException e) {
                System.out.println("Error while closing writer: " + e.getMessage());
            }
        }
    }

    boolean removeBook() {
    String brightRed = "\u001b[31m";
    String reset = "\u001b[0m";
    String yellow = "\u001b[33m";
    String blue = "\u001b[34m";
    String green = "\u001b[32m";
        System.out.print(green+"Enter book name to remove: "+reset);
        String name = sc.nextLine().trim();
        ArrayList<Book> matches = new ArrayList<>();
        for (Book b : lib.books) {
            if (b.title.toLowerCase().contains(name.toLowerCase())) {
                matches.add(b);
            }
        }
        if (matches.isEmpty()) {
            System.out.println(yellow+"No books found with that name."+reset);
            return false;
        }
        System.out.println(yellow+"Books found:"+reset);
        int high = 0;
        for (int i = 0; i < lib.books.size(); i++) {
            if (lib.books.get(i).title.toLowerCase().contains(name.toLowerCase())) {
                System.out.println((i + 1) + ". " + lib.books.get(i).display());
                high = i + 1;
            }
        }
        System.out.print(green+"Enter serial number to remove the book: "+reset);
        int bookId = Integer.parseInt(sc.nextLine().trim());
        for (int i = 0; i < lib.books.size(); i++) {
            if ((i + 1) == bookId) {
                lib.appendTransaction(LocalDate.now()+ ": Book "+lib.books.get(i).title+ " removed from the Library");
                lib.books.remove(i);
                lib.rewriteBookFile();
                System.out.println(yellow+"Book removed successfully."+reset);
                return true;
            }
        }

        System.out.println("Invalid ID. No book removed.");
        return false;
    }

    void addUser(User user) {
        lib.users.add(user);
        BufferedWriter bw = null;
        try {
            bw = new BufferedWriter(new FileWriter(lib.userFile, true));
            bw.write("ID: " + user.id + " | Name: " + user.name + " | Is Premium Holder: " + user.isPremiumHolder
                    + " | Password: " + user.password);
            lib.appendTransaction(LocalDate.now()+ ": New user "+user.name+ " added to the Library");
            if(user.isPremiumHolder){
            lib.totalFund+=1500;
            lib.appendTransaction(LocalDate.now()+": Rupees 1500 added to the Library by the new premium User "+user.name);
        }        
            // System.out.println("User added to file successfully");
            bw.newLine();
            bw.flush();
        } catch (IOException e) {
            System.out.println("Error in writing " + e.getMessage());
        } finally {
            try {
                if (bw != null)
                    bw.close();
            } catch (IOException e) {
                System.out.println("Error while closing writer: " + e.getMessage());
            }
        }
    }

    boolean removeUser(int userId) {
        for (int i = 0; i < lib.users.size(); i++) {
            if ((i + 1) == userId) {
                lib.appendTransaction(LocalDate.now()+ ": User "+lib.users.get(i).name+ " removed from the Library");
                User u = lib.users.remove(i);
                lib.rewriteUserFile();
                return true;
            }
        }
        return false;

    }

    void manageFunds(double amount) {
        lib.appendTransaction(LocalDate.now()+": Amount "+amount +" rupees added to the Library");
        lib.totalFund += amount;
    }
    boolean withdrawFunds(double amount) {
    if (amount <= lib.totalFund) {
        lib.totalFund -= amount;
        lib.appendTransaction(LocalDate.now()+": Amount "+amount +" rupees withdrawn from the Library");
        return true;
    }
    return false;
}


    ArrayList<String> getUnreturnedBooks() {
        String brightRed = "\u001b[31m";
        String reset = "\u001b[0m";
        String yellow = "\u001b[33m";
        String blue = "\u001b[34m";
        String green = "\u001b[32m";
        ArrayList<String> list = new ArrayList<String>();
        for (User u : lib.users) {
            for(int i=0;i<u.borrowedBooks.size();i++){
                list.add(""+brightRed+ u.borrowedBooks.get(i).title+reset+ " borrowed by "+brightRed+u.name + reset+" on "+brightRed+u.dates.get(i)+reset+". Due date: "+ u.getDueDateInfo(u.dates.get(i)));
            }
        }

        return list;
    }

    Book getMostBorrowedBook() {
        if (lib.books.isEmpty())
            return null;
        Book best = lib.books.get(0);
        for (Book b : lib.books) {
            if (b.timesBorrowed > best.timesBorrowed)
                best = b;
        }
        if (best.timesBorrowed > 0) {
            return best;
        } else {
            return null;
        }
    }

}