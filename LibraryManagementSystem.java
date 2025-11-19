package LibraryManagement;
import java.io.*;
import java.util.*;
import java.time.*;
import java.time.format.*;

public class LibraryManagementSystem {
    static Library lib = new Library();
    static Scanner sc = new Scanner(System.in);
    static int bookIdCounter = 1;
    static int userIdCounter = 1;
    static final String ADMIN_PASSWORD = "1511";
    static final String ADMIN_USERNAME = "jan";

    static String line = "┌──────────────────────────────────────────────────┐";
    static String bottom = "└──────────────────────────────────────────────────┘";
    static String brightRed = "\u001b[31m";
    static String reset = "\u001b[0m";
    static String yellow = "\u001b[33m";
    static String blue = "\u001b[34m";
    static String green = "\u001b[32m";

    public static void main(String[] args) {
        lib.loadFund();
        System.out.println();
        System.out.println(green + "\n╔═════════════════════════════════════════╗"+reset);
        System.out.println(green+"║"+reset+blue+"          Welcome to"+reset+brightRed+ " Z"+reset+yellow+"S "+reset+blue+"Library"+reset +   green+"          ║"+reset);
        System.out.println(green+"╚═════════════════════════════════════════╝"+reset);
        lib.loadBooksFromFile();
        lib.loadUsersFromFile();
        lib.loadBorrowRecords();
        lib.rewriteBorrowRecords();
        lib.getUserByName("Janani");
        for (User user : lib.users) {
            lib.calculateFine(user);
        }

        bookIdCounter = lib.books.get(lib.books.size() - 1).id + 1;
        userIdCounter = lib.users.get(lib.users.size() - 1).id + 1;
        mainMenu();
        lib.sortBooksById();
        lib.rewriteBookFile();
        lib.rewriteUserFile();
    }

    static int nextBookId() {
        return bookIdCounter++;
    }

    static int nextUserId() {
        return userIdCounter++;
    }

    static void mainMenu() {
        String brightRed = "\u001b[31m";
        String reset = "\u001b[0m";
        String yellow = "\u001b[33m";
        String blue = "\u001b[34m";
        String green = "\u001b[32m";
        while (true) {
            System.out.println(brightRed + "\n  🏛️  Library Management 🏛️" + reset);
            System.out.println(yellow + "1. View Library Instructions" + reset);
            System.out.println(yellow + "2. Login" + reset);
            System.out.println(yellow + "3. Register New User" + reset);
            System.out.println(yellow + "4. Display All Books" + reset);
            System.out.println(yellow + "5. Exit" + reset);
            System.out.print(blue + "Choose: " + reset);
            String choice = sc.nextLine().trim();
            if (choice.equals("2")) {
                login();
            } else if (choice.equals("3")) {
                registerUser();
            } else if (choice.equals("1")) {
                lib.displayLibraryRules();
            } else if (choice.equals("4")) {
                lib.displayAllBooks();
            } else if (choice.equals("5")) {
                System.out.print(green+"Do you want to exit surely? (y/n): "+reset);
                String s = sc.nextLine();
                if(s.equals("y")){
                    System.out.println(brightRed + "🙏  Thank you for visiting! 🙏" + reset);
                    break;
                }
                
            } else {
                System.out.println(yellow + "Invalid choice." + reset);
            }
        }
    }

    static void login() {
        String brightRed = "\u001b[31m";
        String reset = "\u001b[0m";
        String yellow = "\u001b[33m";
        String blue = "\u001b[34m";
        String green = "\u001b[32m";
        System.out.print(green + "Enter username: " + reset);
        String usrName = sc.nextLine().trim();
        if (usrName.equals(ADMIN_USERNAME)) {
            Console console = System.console();
            System.out.print(green + "Enter password: " + reset);
            char[] passwordArray = console.readPassword();
            String pwd = new String(passwordArray);
            if (pwd.equals(ADMIN_PASSWORD)) {
                Admin admin = new Admin("Administrator", lib);
                adminMenu(admin);
            } else {
                System.out.println(yellow + "Invalid! Wrong password." + reset);
            }
            return;
        }
        User foundUser = null;
        for (User u : lib.users) {
            if (u.name.equalsIgnoreCase(usrName)) {
                foundUser = u;
                break;
            }
        }

        if (foundUser != null) {
            Console console = System.console();
            System.out.print(green + "Enter Password: " + reset);
            char[] userPass = console.readPassword();
            String userPassword = new String(userPass);
            if (userPassword.equals(foundUser.password)) {
                userMenu(foundUser);
            } else {
                System.out.println(yellow + "Invalid! Wrong username or password." + yellow);
            }
            return;
        }
        System.out.println(yellow + "Invalid! Username not found." + yellow);
    }

    static void adminMenu(Admin admin) {
        String brightRed = "\u001b[31m";
        String reset = "\u001b[0m";
        String yellow = "\u001b[33m";
        String blue = "\u001b[34m";
        String green = "\u001b[32m";
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println(brightRed + "\n🖥️  Admin Menu 🖥️" + reset);
            System.out.println(blue+"1. Manage Books"+reset);
            System.out.println(blue+"2. Manage Users"+reset);
            System.out.println(blue+"3. Library Details"+reset);
            System.out.println(blue+"4. Log Out"+reset);
            System.out.print(yellow+"Choose: "+reset);
            String c = sc.nextLine().trim();
            if(c.equals("1")){
                while(true){
                System.out.println(brightRed + "\n📖  Manage Books 📖" + reset);
                System.out.println(blue+"1. Display All Books\n2. Add Book\n3. Remove Book\n4. Count Books with same Title\n5. Sort Books by Category\n6. Back"+reset);
                System.out.print(yellow+"Enter your choice: "+reset);
                String sca = sc.nextLine().trim();
                
                    if(sca.equals("1")){
                        lib.displayAllBooks();
                    }
                    else if(sca.equals("2")){
                        System.out.print(green + "Title: " + reset);
                        String t = sc.nextLine();
                        System.out.print(green + "Author: " + reset);
                        String a = sc.nextLine();
                        System.out.print(green + "Category: " + reset);
                        String cat = sc.nextLine();
                        Book nb = new Book(nextBookId(), t, a, cat);
                        admin.addBook(nb);
                        lib.appendTransaction(LocalDate.now()+ ": New book "+t+ " added to the Library");
                        System.out.println(yellow + "Book added successfully." + reset);
                    }
                    else if(sca.equals("3")){
                        try{
                            admin.removeBook();
                        }
                        catch(Exception e){
                            System.out.println(brightRed+"An error occured, try again"+ e.getMessage()+reset);
                        }
                    }
                    else if(sca.equals("4")){
                        System.out.print(green+"Enter the name of the Book: "+reset);
                        String bookN = sc.nextLine();
                        System.out.println(lib.countBooksWithSameName(bookN));
                    }
                    else if(sca.equals("5")){
                        // break;
                        lib.sortBooksByCategory();
                        lib.displayAllBooks();
                        System.out.println(yellow + "The books are sorted by the category" + reset);
                    }
                    else if(sca.equals("6")){
                        break;
                    }
                    else{
                        System.out.println(brightRed + "Invalid choice." + reset);
                    }
                }
            }
            else if (c.equals("2")){
                while(true){
                System.out.println(brightRed + "\n👥  Manage Users 👥" + reset);
                System.out.println(blue+"1. View Users\n2. Add User\n3. Remove User\n4. Calculate Fine for User\n5. Update Premium for User\n6. Back"+reset);
                System.out.print(yellow+"Enter your choice: "+reset);
                String sca = sc.nextLine().trim();
                
                    if(sca.equals("1")){
                        if (lib.users.isEmpty())
                            System.out.println(yellow + "No users." + reset);
                        else {
                            for (int i = 0; i < lib.users.size(); i++) {
                                System.out.println((i + 1) + ". " + lib.users.get(i).display());
                            }
                        }
                    }
                    else if(sca.equals("2")){
                        System.out.print(green + "Name: " + reset);
                        String name = sc.nextLine();
                        for (User u : lib.users) {
                            if (name.equals(u.name)) {
                                System.out.println(brightRed + "User already exists, try again" + reset);
                                return;
                            }
                        }
                        Console console = System.console();
                        System.out.print(green + "Enter password: " + reset);
                        char[] userPass = console.readPassword();
                        String pw = new String(userPass);
                        System.out.print(green + "Enter password again to confirm: " + reset);
                        char[] userPass2 = console.readPassword();
                        String pw2 = new String(userPass2);
                        if(pw.equals(pw2)){
                            System.out.print(green + "Apply Premium by paying Rupees 1500 (y/n): " + reset);

                        try {
                            String input = sc.nextLine().trim().toLowerCase();
                            boolean p;
                            if (input.equals("y")) {
                                p = true;
                            } 
                            else if (input.equals("n")) {
                                p = false;
                            } else {
                                p = false;
                            }
                            
                            User nu = new User(nextUserId(), name, p, pw);
                            admin.addUser(nu);
                            System.out.println(yellow + "User added successfully." + reset);
                        } 
                        catch (Exception e) {
                            System.out.println(brightRed + "Please enter valid input. " + e.getMessage() + reset);
                        }
                        }
                        else{
                            System.out.println(brightRed+"Mismatch in confirming password, try again"+reset);
                        }

                    }
                    else if(sca.equals("3")){
                        System.out.print(green+"Enter name of the user: "+reset);
                        String uN = sc.nextLine();
                        boolean temp = false;
                        for (int i = 0; i < lib.users.size(); i++) {
                            if (lib.users.get(i).name.toLowerCase().contains(uN.toLowerCase())) {
                                System.out.println((i + 1) + ". " + lib.users.get(i).display());
                                temp = true;
                            }
                        }
                        if (temp != true) {
                            System.out.println("No user existes in that name, try again");
                        } 
                        else {
                            System.out.print(green + "Enter serial number of the user to remove: " + reset);
                            try{
                                int uid = sc.nextInt();
                                sc.nextLine();
                                if (admin.removeUser(uid))
                                    System.out.println(yellow + "User removed successfully." + reset);
                                else
                                    System.out.println(brightRed + "User not found." + reset);
                            }
                            catch(Exception e){
                                System.out.println("Enter a valid choice "+e.getMessage());
                            }
                        }
                    }
                    else if(sca.equals("4")){
                        System.out.print(green + "Search user by name: " + reset);
                        String uid = sc.nextLine();
                        ArrayList<User> urs = new ArrayList<>();
                        for(int i=0;i<lib.users.size();i++){
                            if(lib.users.get(i).name.toLowerCase().trim().contains(uid.toLowerCase().trim())){
                                urs.add(lib.users.get(i));
                            }
                        }
                        if(!urs.isEmpty()){
                            for(int j=0;j<urs.size();j++){
                                System.out.println((j+1)+". "+urs.get(j).display());
                            }
                        }
                        else{
                            System.out.println(brightRed + "User not found." + reset);
                            continue;
                        }
                        System.out.print(green+"Enter serial number of the user: "+reset);
                        int choice = sc.nextInt();
                        sc.nextLine();
                        if(choice>0 && choice<= urs.size()){
                            String finalName = urs.get(choice-1).name;
                            User u = lib.getUserByName(finalName);
                            if (u == null) {
                                System.out.println(brightRed + "User not found." + reset);
                                continue;
                            }
                            double fine = admin.lib.calculateFine(u);
                            System.out.println(yellow + "Total fine: " + u.fineAmount + reset);
                        }
                    }
                    else if(sca.equals("5")){
                        System.out.print(green + "Search user by name: " + reset);
                        String uid = sc.nextLine();
                        ArrayList<User> urs = new ArrayList<>();
                        for(int i=0;i<lib.users.size();i++){
                            if(lib.users.get(i).name.toLowerCase().trim().contains(uid.toLowerCase().trim())){
                                urs.add(lib.users.get(i));
                            }
                        }
                        if(!urs.isEmpty()){
                            for(int j=0;j<urs.size();j++){
                                System.out.println((j+1)+". "+urs.get(j).display());
                            }
                        }
                        else{
                            System.out.println(brightRed + "User not found." + reset);
                            continue;
                        }
                        System.out.print(green+"Enter serial number of the user: "+reset);
                        int choice = sc.nextInt();
                        sc.nextLine();
                        if(choice>0 && choice<= urs.size()){
                            String finalName = urs.get(choice-1).name;
                            User u = lib.getUserByName(finalName);
                            if (u == null) {
                                System.out.println(brightRed + "User not found." + reset);
                                continue;
                            }
                            if(u.isPremiumHolder){
                                System.out.print(green+"Do you want to make this user as a non premium holder? (y/n) : "+reset);
                                String pre = sc.nextLine();
                                if(pre.equals("y")){
                                    u.isPremiumHolder = false;
                                    lib.totalFund-=750;
                                    lib.appendTransaction(LocalDate.now()+": Rupees 750 was returned to the User "+u.name+" for cancelling the premium");
                                    System.out.println(yellow+"The user is no longer a premium holder"+reset);
                                }
                            }
                            else{
                                    System.out.print(green+"Do you want to make this user as a premium holder? (y/n) : "+reset); 
                                    String premium = sc.nextLine();
                                    if(premium.equals("y")){
                                        u.isPremiumHolder = true;
                                        lib.totalFund+=1500;
                                        lib.appendTransaction(LocalDate.now()+": Rupees 1500 was added to the Library by updating User "+u.name+" to premium");
                                        System.out.println(yellow+"The user changed as premium holder"+reset);
                                    }
                            }
                        }
                        
                    }
                    else if(sca.equals("6")){
                        break;
                    }
                    else{
                        System.out.println(brightRed + "Invalid choice." + reset);
                    }
                }
            }
            else if (c.equals("3")){
                while(true){
                System.out.println(brightRed + "\n🗂️  Library Details 🗂️" + reset);
                System.out.println(blue+"1. View Borrowed Books\n2. Get frequently Book\n3. View Transaction History\n4. Manage Funds\n5. Find number of premium users\n6. Back"+reset);
                System.out.print(yellow+"Enter your choice: "+reset);
                String sca = sc.nextLine().trim();
                if(sca.equals("1")){
                    ArrayList<String> list = admin.getUnreturnedBooks();
                    if (list.isEmpty())
                        System.out.println(yellow + "No borrowed books right now." + reset);
                    else {
                        System.out.println(yellow + "Borrowed Books:" + reset);
                        for (String s : list)
                        System.out.println(blue + s + reset);
                    }
                }
                else if(sca.equals("2")){
                    Book top = admin.getMostBorrowedBook();
                    if (top == null)
                        System.out.println(yellow + "No book is borrowed frequently" + reset);
                    else {
                        System.out.println(yellow + "Frequently borrowed book:" + reset);
                        System.out.println(top.display());
                    }
                }
                else if(sca.equals("3")){
                    lib.readTransactions();
                }
                else if (sca.equals("4")) {
                    String redc = "\u001B[31m";
                    try {
                        String red = "\u001B[31m";
                        System.out.println(red + "\n💰  Manage Library Funds 💰" + reset);
                        System.out.println(blue+"1. Add Money"+reset);
                        System.out.println(blue+"2. Withdraw Money"+reset);
                        System.out.println(blue+"3. View Balance"+reset);
                        System.out.print(yellow+"Choose option: "+reset);
                        int opt = sc.nextInt();
                        sc.nextLine();
                        if (opt == 1) {
                            System.out.print(green + "Enter amount to add:"+ reset+" ₹" + reset);
                            double amt = sc.nextDouble();
                            sc.nextLine();
                            admin.manageFunds(amt);
                            lib.rewriteFundFile();
                            System.out.println(yellow + "Amount added successfully." + reset);
                            System.out.println("Total fund: " + yellow +"₹"+ lib.totalFund + reset);
                        }
                        else if (opt == 2) {
                            System.out.println(red+"\nWithdrawal Reason:"+reset);
                            System.out.println(blue+"1. Replace old books"+reset);
                            System.out.println(blue+"2. Library Maintenance"+reset);
                            System.out.println(blue+"3. Buy Library Supplies"+reset);
                            System.out.print(yellow+"Choose any: "+reset);
                            int reason = sc.nextInt();
                            sc.nextLine();
                            System.out.print(green+"Enter amount to withdraw:"+ reset+" ₹" +reset);
                            double amt = sc.nextDouble();
                            sc.nextLine();
                            if (admin.withdrawFunds(amt)) {
                                lib.rewriteFundFile();
                                System.out.println(green + "Amount withdrawn successfully." + reset);
                                System.out.println("Remaining fund: " + yellow+"₹" + lib.totalFund + reset);
                            } else {
                                System.out.println(red + "Insufficient funds! Withdrawal denied." + reset);
                                System.out.println("Available: " + yellow + lib.totalFund + reset);
                            }
                        }
                        else if(opt == 3) {
                            System.out.println("Library Balance: " + yellow+"₹" + lib.totalFund + reset);
                        }
                        else {
                            System.out.println(red + "Invalid option!" + reset);
                        }
                    } 

                    catch (InputMismatchException e) {
                        System.out.println(redc + "Invalid input! Please enter numbers only." + reset);
                        sc.nextLine();  
                    }

                    catch (Exception e) {
                        System.out.println(redc + "Something went wrong: " + e.getMessage() + reset);
                    }
                }


                else if(sca.equals("5")){
                        System.out.println(lib.noOfPremiumUsers());
                }
                else if(sca.equals("6")){
                        break;
                }
                else{
                    System.out.println(brightRed + "Invalid choice." + reset);
                }
                }
            }
            else if (c.equals("4")){
                break;
            }
            else {
                System.out.println(brightRed + "Invalid choice." + reset);
            }

 
        }
    }

    static void userLogin() {
        String brightRed = "\u001b[31m";
        String reset = "\u001b[0m";
        String yellow = "\u001b[33m";
        String blue = "\u001b[34m";
        String green = "\u001b[32m";
        System.out.print(green + "Enter user ID: " + reset);
        int uid = sc.nextInt();
        sc.nextLine();
        User u = lib.findUserById(uid);
        if (u == null) {
            System.out.println(brightRed + "User not found. Register first." + reset);
            return;
        }
        userMenu(u);
    }

    static void userMenu(User user) {
        String brightRed = "\u001b[31m";
        String reset = "\u001b[0m";
        String yellow = "\u001b[33m";
        String blue = "\u001b[34m";
        String green = "\u001b[32m";
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println(brightRed + "\n👤  User Menu 👤" + reset);
            System.out.println(blue+"1. Browse Books"+reset);
            System.out.println(blue+"2. My Activities"+reset);
            System.out.println(blue+"3. Others"+reset);
            System.out.println(blue+"4. Log Out"+reset);
            System.out.print(yellow+"Choose: "+reset);
            String c = sc.nextLine().trim();
            if(c.equals("1")){
                while(true){
                    System.out.println(brightRed + "\n🔍  Browse Books 🔍" + reset);
                    System.out.println(blue+"1. Display All Books\n2. Search Book by Title\n3. Search Book by Author\n4. Search Books by Category\n5. Back"+reset);
                    System.out.print(yellow+"Enter your choice: "+reset);
                    String sca = sc.nextLine().trim();
                    if(sca.equals("1")){
                        lib.displayAllBooks();
                    }
                    else if(sca.equals("2")){
                        System.out.print(green + "Title: " + reset);
                        String t = sc.nextLine();
                        ArrayList<Book> b = new ArrayList<>();
                        b = lib.getBooksByName(t);
                        if (b.isEmpty())
                            System.out.println(brightRed + "The books is not found." + reset);
                        else {
                            for (Book bk : b) {
                                System.out.println(bk.display());
                            }
                        }
                    }
                    else if(sca.equals("3")){
                        System.out.print(green + "Author: " + reset);
                        String a = sc.nextLine();
                        ArrayList<Book> found = lib.searchBooksByAuthor(a);
                        if (found.isEmpty())
                            System.out.println(brightRed + "No results found for this search." + reset);
                        else {
                            for (Book b : found)
                            System.out.println(b.display());
                        }
                    }
                    else if(sca.equals("4")){
                        System.out.print(green + "Category: " + reset);
                        String a = sc.nextLine();
                        ArrayList<Book> found = lib.searchBooksByCategory(a);
                        if (found.isEmpty())
                            System.out.println(brightRed + "No results found for this search." + reset);
                        else {
                            for (Book b : found)
                            System.out.println(b.display());
                        }
                        // break;
                    }
                    else if(sca.equals("5")){
                        break;
                    }
                    else{
                        System.out.println(brightRed + "Invalid choice." + reset);
                    }
                }
            }
            else if(c.equals("2")){
                while(true){
                    System.out.println(brightRed + "\n📂  My Activities 📂" + reset);
                    System.out.println(blue+"1. Borrow Book\n2. Return Book\n3. View Borrowed Books\n4. Pay Fine\n5. Back"+reset);
                    System.out.print(yellow+"Enter your choice: "+reset);
                    String sca = sc.nextLine().trim();
                    if(sca.equals("1")){
                        try{
                            if (!user.isPremiumHolder) {
                                if (user.borrowedBooks.size() > 2) {
                                    System.out.println(brightRed+"Non premium holder cannot borrow more than 3 books"+reset);
                                } 
                                else {
                                    System.out.print(green + "Enter book name to search: " + reset);
                                    String bName = sc.nextLine();
                                    if (lib.borrowBook(user.name, bName)) {
                                            System.out.println(yellow + "Borrowed successfully." + reset);
                                    } 
                                    else {
                                        System.out.println(
                                        brightRed + "Cannot borrow. Book may be unavailable or incorrect choice." + reset);
                                     }
                                }
                            }
                            else {
                                if (user.borrowedBooks.size() > 5) {
                                    System.out.println(brightRed+"Non premium holder cannot borrow more than 6 books"+reset);
                                } 
                                else {
                                    System.out.print(green + "Enter book name to search: " + reset);
                                    String bName = sc.nextLine();
                                        if (lib.borrowBook(user.name, bName)) {
                                            System.out.println(yellow + "Borrowed successfully." + reset);
                                        } 
                                        else {
                                            System.out.println(
                                            brightRed + "Cannot borrow. Book may be unavailable or incorrect choice." + reset);
                                        }
                                }
                            }
                        }
                        catch (Exception e){
                            System.out.println(brightRed+"Error occured, try again "+e.getMessage()+reset);
                        }
                    }
                    else if(sca.equals("2")){
                        try{
                            if(user.borrowedBooks.size()>0){
                                if (user.returnBook(lib)) {
                                    System.out.println(yellow + "Returned successfully." + reset);
                                } 
                                else {
                                    System.out.println(brightRed + "You don't have that book borrowed." + reset);
                                }
                            }
                            else {
                                System.out.println(brightRed+"You dont have any borrowed books."+reset);
                            }
                        }
                        catch(Exception e){
                            System.out.println(brightRed+"Error occured, try again "+e.getMessage()+reset);
                        }
                    }
                    else if(sca.equals("3")){
                        String orange = "\u001b[38;5;205m";
                        try{
                            if (user.borrowedBooks.isEmpty())
                            System.out.println(brightRed + "No borrowed books." + reset);
                            else { 
                                for(int i=0;i<user.borrowedBooks.size();i++){
                                    System.out.println("Book "+user.borrowedBooks.get(i).displayToBorrower()+orange+user.dates.get(i)+reset + ". Due date: "+user.getDueDateInfo(user.dates.get(i)));
                                }
                            }
                        }
                        catch(Exception e){
                            System.out.println(brightRed+"Error occured, try again "+e.getMessage()+reset);
                        }
                    }
                    else if(sca.equals("4")){
                        try{
                            if (user.fineAmount != 0.0) {
                                System.out.println(yellow + "Fine amount: " + user.fineAmount + reset);
                                System.out.print(green + "Amount to pay: " + reset);
                                double amt = sc.nextDouble();
                                sc.nextLine();
                                if (user.payFine(amt, lib))
                                    System.out.println(yellow + "Payment successful. Remaining fine: " + user.fineAmount + reset);
                                else
                                    System.out.println(brightRed + "Payment failed. Enter correct amount" + reset);

                            } 
                            else if (user.fineAmount == 0.0) {
                                System.out.println(yellow + "You dont have any fine amount" + reset);
                            }
                        }
                        catch(Exception e){
                            System.out.println(brightRed+"Error occured, try again "+e.getMessage()+reset);
                        }
                    }
                    else if(sca.equals("5")){
                        break;
                    }
                    else{
                        System.out.println(brightRed + "Invalid choice." + reset);
                    }
                }
            }
            else if(c.equals("3")){
                while(true){
                    System.out.println(brightRed + "\n📦  Others 📦" + reset);
                    System.out.println(blue+"1. Donate Book\n2. Get Book Suggestion\n3. Back"+reset);
                    System.out.print(yellow+"Enter your choice: "+reset);
                    String sca = sc.nextLine().trim();
                    if(sca.equals("1")){
                        try{
                            System.out.print(green + "Title: " + reset);
                            String t = sc.nextLine();
                            System.out.print(green + "Author: " + reset);
                            String a = sc.nextLine();
                            System.out.print(green + "Category: " + reset);
                            String cat = sc.nextLine();
                            Book donated = new Book(nextBookId(), t, a, cat);
                            if (user.donateBook(donated, lib))
                                System.out.println(yellow + "Thanks for donation!" + reset);
                        }
                        catch(Exception e){
                            System.out.println(brightRed+"Error occured, try again "+e.getMessage()+reset);
                        }
                    }
                    else if(sca.equals("2")){
                        try {
                            ArrayList<Book> sug = lib.showSuggestions(user);
                            if (sug.isEmpty() || sug == null)
                                System.out.println(brightRed + "No suggestions right now." + reset);
                            else {
                                System.out.println(yellow + "Suggestions:" + reset);
                                for (Book b : sug)
                                    System.out.println(b.display());
                            }
                        } 
                        catch (Exception e) {
                            Book b = lib.mostBorrowedBook();
                            System.out.println("Frequently borrowed book: " + b.display());
                        }
                    }
                    else if(sca.equals("3")){
                        break;
                    }
                    else{
                        System.out.println(brightRed + "Invalid choice." + reset);
                    }

                }
            }
            else if(c.equals("4")){
                break;
                
            }
            else{
                System.out.println(brightRed + "Invalid choice." + reset);
            }
        }
    }

    static void registerUser() {
        String brightRed = "\u001b[31m";
        String reset = "\u001b[0m";
        String yellow = "\u001b[33m";
        String blue = "\u001b[34m";
        String green = "\u001b[32m";
        System.out.print(green + "Name: " + reset);
        String name = sc.nextLine();
        boolean p = false;
        BufferedWriter bw = null;
        for (User u : lib.users) {
            if (name.equals(u.name)) {
                System.out.println(brightRed + "User already exists, try again" + reset);
                return;
            }
        }
        Console console = System.console();
        System.out.print(green+"Enter password: "+reset);
        char[] pass = console.readPassword();
        String pw = new String(pass);
        System.out.print(green+"Enter password again to confirm: "+reset);
        char[] pass2 = console.readPassword();
        String pw2 = new String(pass2);
        if(pw.equals(pw2)){
        System.out.print(green + "Apply Premium by paying Rupees 1500 (y/n): " + reset);
        String input = sc.nextLine().trim().toLowerCase();

        if (input.equals("y")) {
            p = true;
        } 
        else if (input.equals("n")) {
            p = false;
        } 
        else {
            p = false;  
        }
        
        User u = new User(nextUserId(), name, p, pw);
        lib.users.add(u);
        
        try {
            bw = new BufferedWriter(new FileWriter(lib.userFile, true));
            bw.write("ID: " + u.id + " | Name: " + u.name + " | Is Premium Holder: " + u.isPremiumHolder
                    + " | Password: " + u.password);
            lib.appendTransaction(LocalDate.now()+ ": New user "+u.name+ " added to the Library");
            if(u.isPremiumHolder){
            lib.totalFund+=1500;
            lib.appendTransaction(LocalDate.now()+": Rupees 1500 added to the Library by the new premium User "+u.name);
        }
            bw.newLine();
            bw.flush();
        } catch (IOException e) {
            System.out.println(brightRed + "Error in writing " + e.getMessage() + reset);
        } finally {
            try {
                if (bw != null)
                    bw.close();
            } catch (IOException e) {
                System.out.println(brightRed + "Error while closing writer: " + e.getMessage() + reset);
            }
        }

        System.out.println(yellow + "Registration successful");
        }
        else{
            System.out.println(brightRed+"Mismatch in confirming password, try again"+reset);
        }
    }
}