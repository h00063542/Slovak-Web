import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class TestBCryptMatch {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(10);
        String password = "admin123";
        
        // Old hash from database
        String oldHash = "$2a$10$bZiO2fVVl5IQ2oiajQdYYeOeY8NtXZu/MWv4UlF3rSiTovcdcP0aq";
        
        // New hash just generated
        String newHash = "$2a$10$FyOX2fBl4ZRoeBLyFdqkzOoMMeZasR3upYX33LkhOiXxODDLZAF7O";
        
        boolean oldMatches = encoder.matches(password, oldHash);
        boolean newMatches = encoder.matches(password, newHash);
        
        System.out.println("Old hash matches: " + oldMatches);
        System.out.println("New hash matches: " + newMatches);
    }
}
