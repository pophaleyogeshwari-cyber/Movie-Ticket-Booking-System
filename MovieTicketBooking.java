import java.util.*;

class Movie {
    String title;
    int availableSeats;

    Movie(String title, int availableSeats) {
        this.title = title;
        this.availableSeats = availableSeats;
    }
}

class Booking {
    String customerName;
    Movie movie;
    int seatsBooked;

    Booking(String customerName, Movie movie, int seatsBooked) {
        this.customerName = customerName;
        this.movie = movie;
        this.seatsBooked = seatsBooked;
    }

    public String toString() {
        return "Customer: " + customerName +
               ", Movie: " + movie.title +
               ", Seats: " + seatsBooked;
    }
}

public class MovieTicketBooking {
    static List<Movie> movies = new ArrayList<>();
    static List<Booking> bookings = new ArrayList<>();
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        movies.add(new Movie("Avengers", 10));
        movies.add(new Movie("Inception", 8));
        movies.add(new Movie("Interstellar", 5));

        while (true) {
            System.out.println("\n--- Movie Ticket Booking System ---");
            System.out.println("1. View Movies");
            System.out.println("2. Book Ticket");
            System.out.println("3. View Bookings");
            System.out.println("4. Exit");
            System.out.print("Enter Option: ");
            int choice = scanner.nextInt(); scanner.nextLine();

            switch (choice) {
                case 1:
                    viewMovies();
                    break;
                case 2:
                    bookTicket();
                    break;
                case 3:
                    viewBookings();
                    break;
                case 4:
                    System.out.println("Thank you for using the system!");
                    return;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }

    static void viewMovies() {
        System.out.println("\nAvailable Movies:");
        for (int i = 0; i < movies.size(); i++) {
            System.out.println((i+1) + ". " + movies.get(i).title +
                " (Available Seats: " + movies.get(i).availableSeats + ")");
        }
    }

    static void bookTicket() {
        viewMovies();
        System.out.print("Select Movie (number): ");
        int movieIndex = scanner.nextInt() - 1; scanner.nextLine();
        if (movieIndex < 0 || movieIndex >= movies.size()) {
            System.out.println("Invalid movie selection!");
            return;
        }
        Movie selectedMovie = movies.get(movieIndex);

        System.out.print("Enter Your Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Number of Seats to Book: ");
        int seats = scanner.nextInt(); scanner.nextLine();

        if (seats <= 0 || seats > selectedMovie.availableSeats) {
            System.out.println("Invalid number of seats!");
            return;
        }

        selectedMovie.availableSeats -= seats;
        Booking booking = new Booking(name, selectedMovie, seats);
        bookings.add(booking);
        System.out.println("Booking successful!");
    }

    static void viewBookings() {
        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }
        System.out.println("\nYour Bookings:");
        for (Booking b : bookings) {
            System.out.println(b);
        }
    }
}