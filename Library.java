package LibraryManagement;
import java.io.*;
import java.util.*;
import java.time.*;
import java.time.format.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

class Library {
    ArrayList<Book> books;
    ArrayList<User> users;
    double totalFund;
    String bookFile = "books.txt";
    String userFile = "users.txt";
    String borrowFile = "borrowedBooks.txt";
    String fundFile = "fund.txt";
    String transactionFile = "transactions.txt";

    Library() {
        books = new ArrayList<Book>();
        users = new ArrayList<User>();
        totalFund = 0.0;
    }

    User getUserById(int id) {
        for (User user : users) {
            if (user.id == id) {
                return user;
            }
        }
        return null;
    }

    User getUserByName(String name) {

        for (User user : users) {

            if (user.name.equals(name)) {
                return user;
            }
        }
        return null;
    }

    void loadFund() {
        BufferedReader br = null;
        try {
            br = new BufferedReader(new FileReader(fundFile));
            String line;
            line = br.readLine();
            totalFund = Double.parseDouble(line);
        } catch (IOException e) {
            System.out.println("Could not load " + e.getMessage());
        }
    }

    void loadBooksFromFile() {
        BufferedReader br = null;

        try {
            br = new BufferedReader(new FileReader(bookFile));
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty())
                    continue;
                String[] parts = line.split("\\|");
                int id = Integer.parseInt(parts[0].replace("ID:", "").trim());
                String title = parts[1].trim();
                String author = parts[2].replace("Author:", "").trim();
                String category = parts[3].replace("Category:", "").trim();
                int timesBorrowed = Integer.parseInt(parts[4].replace("Borrowed Times:", "").trim());
                boolean isAvailable = Boolean.parseBoolean(parts[5].replace("Is Available:", "").trim());
                Book book = new Book(id, title, author, category, timesBorrowed, isAvailable);
                books.add(book);
            }

        } catch (IOException e) {
            System.out.println("Could not load books: " + e.getMessage());
        }
    }

    void loadUsersFromFile() {
        try (BufferedReader br = new BufferedReader(new FileReader(userFile))) {
            String line;
            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty())
                    continue;

                String[] parts = line.split("\\|");

                int id = Integer.parseInt(parts[0].replace("ID:", "").trim());
                String name = parts[1].replace("Name:", "").trim();
                boolean isPremium = Boolean.parseBoolean(parts[2].replace("Is Premium Holder:", "").trim());
                String passKey = parts[3].replace("Password:", "").trim();

                User user = new User(id, name, isPremium, passKey);
                users.add(user);
            }
        } catch (Exception e) {
            System.out.println("Error loading users: " + e.getMessage());
        }
    }

    void rewriteBookFile() {
        BufferedWriter bw = null;
        try {
            bw = new BufferedWriter(new FileWriter(bookFile, false));
            for (Book book : books) {
                bw.write("ID: " + book.id + " | " + book.title + " | Author: "
                        + book.author + " | Category: " + book.category
                        + " | Borrowed Times: " + book.timesBorrowed + " | Is Available: " + book.isAvailable);
                bw.newLine();
                bw.flush();

            }
            
        } catch (IOException e) {
            System.out.println("Error rewriting file: " + e.getMessage());
        } finally {
            try {
                if (bw != null)
                    bw.close();
            } catch (IOException e) {
                System.out.println("Error closing writer: " + e.getMessage());
            }
        }

    }

    void rewriteFundFile() {
        BufferedWriter bw = null;
        try {
            bw = new BufferedWriter(new FileWriter(fundFile, false));
            bw.write("" + totalFund);
            bw.flush();
        } catch (IOException e) {
            System.out.println("Error rewriting file: " + e.getMessage());
        }
    }

    void rewriteUserFile() {
        BufferedWriter bw = null;
        try {
            bw = new BufferedWriter(new FileWriter(userFile, false));
            for (User user : users) {
                bw.write("ID: " + user.id + " | Name: " + user.name + " | Is Premium Holder: " + user.isPremiumHolder
                        + " | Password: " + user.password);
                bw.newLine();
                bw.flush();

            }
        } catch (IOException e) {
            System.out.println("Error rewriting file: " + e.getMessage());
        } finally {
            try {
                if (bw != null)
                    bw.close();
            } catch (IOException e) {
                System.out.println("Error closing writer: " + e.getMessage());
            }
        }

    }

    void rewriteBorrowRecords() {
        BufferedWriter bw = null;

        try {
            bw = new BufferedWriter(new FileWriter(borrowFile, false));

            for (User u : users) {
                for (int i = 0; i < u.borrowedBooks.size(); i++) {

                    Book b = u.borrowedBooks.get(i);
                    LocalDate d = u.dates.get(i);

                    bw.write("ID: " + b.id
                            + " | User ID: " + u.id
                            + " | Date: " + d);
                    bw.newLine();
                }
            }

            bw.flush();
        } catch (IOException e) {
            System.out.println("Error rewriting borrow records: " + e.getMessage());
        } finally {
            try {
                if (bw != null)
                    bw.close();
            } catch (IOException e) {
                System.out.println("Error closing writer: " + e.getMessage());
            }
        }
    }

    Book searchBookByTitle(String title) {
        for (Book b : books) {
            if (b.title.trim().toLowerCase().contains(title.toLowerCase()))
                return b;
        }
        return null;
    }
    
    ArrayList<Book> getBooksByName(String bName) {
        ArrayList<Book> res = new ArrayList<Book>();
        for (Book b : books) {
            if (b.title.trim().toLowerCase().contains(bName.toLowerCase()))
                res.add(b);
        }
        return res;
    }

    ArrayList<Book> searchBooksByAuthor(String author) {
        ArrayList<Book> res = new ArrayList<Book>();
        for (Book b : books) {
            if (b.author.trim().toLowerCase().contains(author.toLowerCase()))
                res.add(b);
        }
        return res;
    }
    ArrayList<Book> searchBooksByCategory(String author) {
        ArrayList<Book> res = new ArrayList<Book>();
        for (Book b : books) {
            if (b.category.trim().toLowerCase().contains(author.toLowerCase()))
                res.add(b);
        }
        return res;
    }

    Book searchBookById(int id) {
        for (Book b : books) {
            if (b.id == id)
                return b;
        }
        return null;
    }

    Book mostBorrowedBook() {
        Book highestBorrowed = books.get(0);
        for (int i = 1; i < books.size(); i++) {
            if (highestBorrowed.timesBorrowed < books.get(i).timesBorrowed) {
                highestBorrowed = books.get(i);
            }
        }
        return highestBorrowed;
    }

    void displayAllBooks() {
        if (books.isEmpty()) {
            System.out.println("No books in library.");
            return;
        }
        // for (Book b : books) b.display();
        for (int i = 0; i < books.size(); i++) {
            System.out.println((i + 1) + ". " + books.get(i).display());
        }
    }

    void sortBooksById() {
        for (int i = 0; i < books.size() - 1; i++) {
            for (int j = 0; j < books.size() - i - 1; j++) {
                if (books.get(j).id > books.get(j + 1).id) {
                    Book temp = books.get(j);
                    books.set(j, books.get(j + 1));
                    books.set(j + 1, temp);
                }
            }
        }
    }

    void sortBooksByCategory() {
        List<Book> fiction = new ArrayList<>();
        List<Book> scifi = new ArrayList<>();
        List<Book> history = new ArrayList<>();
        List<Book> mythology = new ArrayList<>();
        List<Book> education = new ArrayList<>();
        List<Book> mixed = new ArrayList<>();
        List<Book> others = new ArrayList<>();
        List<Book> life = new ArrayList<>();
        for (Book b : books) {
            String c = b.category.toLowerCase();

            switch (c) {
                case "fiction":
                    fiction.add(b);
                    break;
                case "sci-fi":
                    scifi.add(b);
                    break;
                case "history":
                    history.add(b);
                    break;
                case "mythology":
                    mythology.add(b);
                    break;
                case "education":
                    education.add(b);
                    break;
                case "mixed":
                    mixed.add(b);
                    break;
                case "life":
                    life.add(b);
                    break;
                default:
                    others.add(b);
                    break;
            }
        }
        books.clear();
        books.addAll(fiction);
        books.addAll(scifi);
        books.addAll(history);
        books.addAll(mythology);
        books.addAll(education);
        books.addAll(life);
        books.addAll(mixed);
        books.addAll(others);

    }

    void loadBorrowRecords() {
        BufferedReader br = null;
        try {
            br = new BufferedReader(new FileReader(borrowFile));
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                int bookId = Integer.parseInt(parts[0].trim().split(":")[1].trim());
                int userId = Integer.parseInt(parts[1].trim().split(":")[1].trim());
                LocalDate date = LocalDate.parse(parts[2].split(": ")[1]);

                User u = findUserById(userId);
                Book b = searchBookById(bookId);

                if (u != null && b != null) {
                    u.borrowedBooks.add(b);
                    u.borrowedBookIds.add(b.id);
                    u.dates.add(date);
                    b.isAvailable = false;
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading borrow records: " + e.getMessage());
        } finally {
            try {
                if (br != null)
                    br.close();
            } catch (IOException e) {
            }
        }
    }

    User findUserById(int id) {
        for (User u : users) {
            if (u.id == id)
                return u;
        }
        return null;
    }

    User findUserByName(String name) {
        for (User u : users) {
            if (u.name == name)
                return u;
        }
        return null;
    }

    boolean borrowBook(String userName, String bookName) {
        String brightRed = "\u001b[31m";
        String reset = "\u001b[0m";
        String green = "\u001b[32m";
        Scanner sc = new Scanner(System.in);
        LocalDate date = LocalDate.now();
        BufferedWriter bw = null;
        User u = getUserByName(userName);
        ArrayList<Book> foundBooks = new ArrayList<>();
        foundBooks = getBooksByName(bookName);
        for(int i=0;i<foundBooks.size();i++){
            if(foundBooks.get(i).isAvailable){
                System.out.println((i+1)+"." +foundBooks.get(i).display());
            }
        }
        if(foundBooks.isEmpty()){
            return false;
        }
        ArrayList<Book> newFoundBooks = new ArrayList<>();
        for(int i=0;i<foundBooks.size();i++){
            if(foundBooks.get(i).isAvailable){
                newFoundBooks.add(foundBooks.get(i));
            }
        }
        if(newFoundBooks.isEmpty()){
            System.out.println("The book is not available right now");
            return false;
        }
        System.out.print(green+"Enter serial number to borrow: "+reset);
        int choice = sc.nextInt();
        sc.nextLine();
        Book b;
        if(choice <= foundBooks.size() && choice>0) {
            
            b = foundBooks.get(choice-1);
        }
        else{
            return false;
        }
        
        if (u == null || b == null) return false;
        if(b.isAvailable){
            b.timesBorrowed += 1;
        b.isAvailable = false;
        u.borrowedBooks.add(b);
        u.borrowedBookIds.add(b.id);
        
        u.dates.add(date);
        }
        else{
            return false;
        }
        try {
            bw = new BufferedWriter(new FileWriter(borrowFile, true));
            bw.write("ID: " + b.id+" | User ID: "+u.id + " | Date: "+date);
            appendTransaction(LocalDate.now()+": Book "+b.title+" borrowed by the User "+u.name);
            bw.newLine();
            bw.flush();
        }
        catch (IOException e){
            System.out.println("Error rewriting file: " + e.getMessage());
        }
        finally {
            try{
                if (bw != null) bw.close();
            }
            catch (IOException e){
                System.out.println("Error closing writer: " + e.getMessage());
            }
        }
        System.out.println(brightRed+"Book: "+reset+b.title);
        System.out.println(brightRed+"Borrowed date: "+reset+date);
        LocalDate newDate = date.plus(5,ChronoUnit.DAYS);
        LocalDate newDatePremium = date.plus(10,ChronoUnit.DAYS);
        if(u.isPremiumHolder){
            System.out.println(brightRed+"Due date: "+reset+newDatePremium);
        }
        else{
            System.out.println(brightRed+"Due date: "+reset+newDate);
        }
        return true;
        
        
    }

    ArrayList<Book> showSuggestions(User user) {
        ArrayList<Book> suggestions = new ArrayList<Book>();
        Book lastBook = user.borrowedBooks.get(user.borrowedBooks.size() - 1);
        System.out.println(lastBook.title);
        for (Book b : books) {
            if (b.title.equalsIgnoreCase(lastBook.title)) {
                lastBook = b;
                break;
            }
        }
        if (lastBook != null) {
            for (Book b : books) {
                if (!b.title.equalsIgnoreCase(lastBook.title) && b.category.equalsIgnoreCase(lastBook.category)) {
                    suggestions.add(b);
                }
            }
            return suggestions;
        }
        return suggestions;

    }

    double calculateFine(User user) {
        double ratePerDay = 10.0;
        double totalFine = 0.0;

        LocalDate today = LocalDate.now();

        try (BufferedReader br = new BufferedReader(new FileReader(borrowFile))) {
            String line;

            while ((line = br.readLine()) != null) {
                if (!line.contains("User ID:"))
                    continue;
                String[] parts = line.split("\\|");
                String userPart = parts[1].trim().replace("User ID:", "").trim();
                int uid = Integer.parseInt(userPart);

                if (uid == user.id) {
                    String datePart = parts[2].trim().replace("Date:", "").trim();
                    LocalDate borrowedDate = LocalDate.parse(datePart);

                    long daysBetween = ChronoUnit.DAYS.between(borrowedDate, today);
                    if (user.isPremiumHolder) {
                        if (daysBetween > 10) {
                            long overdue = daysBetween - 10;
                            totalFine += overdue * ratePerDay;
                            user.fineAmount = totalFine;
                        }
                    } else if (!user.isPremiumHolder) {
                        if (daysBetween > 5) {
                            long overdue = daysBetween - 5;
                            totalFine += overdue * ratePerDay;
                            user.fineAmount = totalFine;
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error reading borrowedBooks file: " + e.getMessage());
        }

        user.fineAmount = totalFine;
        return totalFine;
    }

    void displayLibraryRules() {
        String reset = "\u001B[0m";
        String red = "\u001B[31m";
        String blue = "\u001B[34m";
        String yellow = "\u001B[33m";
        System.out.println(
    red + "\n                   🎯  Instructions 🎯" + reset +
    blue +
    "\n" + yellow + "● " + blue + "Return books within the due date. " + yellow + "Fine: ₹10/day overdue." +
    "\n" + yellow + "● " + blue + "Premium holders: Borrow up to " + yellow + "6 books" + blue + ", return within " + yellow + "10 days." +
    "\n" + yellow + "● " + blue + "Non-premium holders: Borrow up to " + yellow + "3 books" + blue + ", return within " + yellow + "5 days." +
    "\n" + yellow + "● " + blue + "Premium membership: " + yellow + "₹1500 lifetime" + blue + ". Cancel → refund " + yellow + "₹750." +
    "\n" + yellow + "● " + blue + "Enjoy your reading! 📚" +
    reset
);


    }

    String noOfPremiumUsers() {
        String reset = "\u001B[0m";
        String red = "\u001B[31m";
        String blue = "\u001B[34m";
        String yellow = "\u001B[33m";
        int count = 0;
        for(User u : users){
            if(u.isPremiumHolder){
                count++;
            }
        }
        return "Total Users: "+ yellow+users.size() +reset+"\nPremium Users: "+yellow+count+reset;
    }

    String countBooksWithSameName(String name){
        String reset = "\u001B[0m";
        String yellow = "\u001B[33m";
        int count =0;
        for(Book b : books){
            if(b.title.toLowerCase().trim().equals(name.toLowerCase().trim())){
                count++;
            }
        }
        if(count>0){
            if(count>1){
                return yellow+ count + " Books"+reset+" are found with this title";
            }
            else{
                return yellow+ count + " Book"+reset+" is found with this title";
            }
        }
        else{
            return yellow+ "No Book "+reset+"is found with this title";
        }
    }

    void appendTransaction(String text) {
        BufferedWriter bw = null;
        try {
            bw = new BufferedWriter(new FileWriter(transactionFile, true));
            bw.write(text);
            bw.newLine();
            bw.flush();
        } catch (IOException e) {
            System.out.println("Could not write transaction: " + e.getMessage());
        } finally {
            
            try{
                    bw.close();
                } 
                catch(Exception e){
                    System.out.println("An arror occured");
                }
            
        }
    }

    void readTransactions() {
        String reset = "\u001B[0m";
        String yellow = "\u001B[33m";
        String green = "\u001B[32m";
        String cyan  = "\u001B[36m";
        String red = "\u001B[31m";
        File f = new File(transactionFile);
        if (!f.exists()) return;
        System.out.println(red+"            📜  Transaction History (loaded) 📜"+reset);
        BufferedReader br = null;
        try {
            br = new BufferedReader(new FileReader(f));
            String line;
            while ((line = br.readLine()) != null) {
                System.out.println(cyan+line+reset);
            }
        } catch (IOException e) {
            System.out.println("Could not read transactions: " + e.getMessage());
        } finally {
            
                try{
                    br.close();
                } 
                catch(Exception e){
                    System.out.println("An arror occured");
                }
            
        }
        System.out.println(green+"                  ✔️"+yellow+"  End of History"+green+" ✔️"+reset);
    }
}

