import java.io.*;
import java.net.*;
import java.util.*;
import java.nio.file.*;
import java.security.*;

public class Main {

    static String file = "users.txt";

    public static String hash(String password)
            throws Exception {

        MessageDigest md = MessageDigest.getInstance("SHA-256");

        //creating SHA-256 hash of the password
        byte[] result = md.digest(password.getBytes());
        //converting arHexFormat.ray of bytes to hexa string
        return HexFormat.of().formatHex(result);
    }

    public static String findUser(String login)
            throws Exception{

        Path path = Path.of(file);

        if (!Files.exists(path)) {
            return null;
        }

        //Viewing a file line by line
        for (String line : Files.readAllLines(path)) {
            String[] parts = line.split(":");
            if (parts[0].equals(login)) {
                return line;
            }
        }

        return null; // there is no user with the login provided
    }

    public static String registration
            (String login, String password)
            throws Exception{

        if (!login.matches("[a-zA-Z0-9_.]{3,20}")) {
            return "Invalid login!";
        }

        if (findUser(login) != null ) {
            return "User with this login already exists!";
        }

        String hashPasswd = hash(password);
        String newLine = login + ":" + hashPasswd + "\n";

        Path path = Path.of(file);
        Files.writeString(path,newLine,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);

        return "Registration successful!";
    }

    public static String login
            (String login, String password) throws Exception{

        String userLine = findUser(login);

        if (userLine == null) {
            return "Invalid login or password!";
        }

        String[] parts = userLine.split(":");

        String savedHash = parts[1];
        String providedHash = hash(password);

        if (savedHash.equals(providedHash)) {
            return "Login successful!";
        };

        return "Invalid login or password!";

    }

    public static void main(String[] args) throws Exception {

        ServerSocket server = new ServerSocket(2026);
        System.out.println("Server is running...");

        while (true) {

            Socket socket = server.accept();

            Scanner in = new Scanner(socket.getInputStream());
            PrintWriter out = new PrintWriter(socket.getOutputStream(),true);

            String choice = in.nextLine();
            String login = in.nextLine();
            String passwd = in.nextLine();

            if (choice.equals("1")) {
                out.println(registration(login,passwd));
            } else if (choice.equals("2")) {
                out.println(login(login,passwd));
            } else {
                out.println("Unknow operation!");
            }

        }

    }
}
