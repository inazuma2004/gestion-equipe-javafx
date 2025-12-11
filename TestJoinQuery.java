import java.sql.*;

public class TestJoinQuery {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/foot?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
        String user = "root";
        String password = "";
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(url, user, password);
            
            // Test 1: Simple select from Personne
            System.out.println("=== Test 1: SELECT from Personne ===");
            String query1 = "SELECT * FROM Personne WHERE email = 'coach@footcoach.com'";
            try (Statement stmt = conn.createStatement(); 
                 ResultSet rs = stmt.executeQuery(query1)) {
                if (rs.next()) {
                    System.out.println("Found: " + rs.getString("email") + " - Password: " + rs.getString("motDePasse"));
                }
            }
            
            // Test 2: JOIN query
            System.out.println("\n=== Test 2: JOIN Query Coach ===");
            String query2 = "SELECT p.*, c.* FROM Personne p LEFT JOIN Coach c ON p.idPersonne = c.idPersonne WHERE p.email = 'coach@footcoach.com' AND p.role = 'COACH'";
            try (Statement stmt = conn.createStatement(); 
                 ResultSet rs = stmt.executeQuery(query2)) {
                if (rs.next()) {
                    System.out.println("Found Coach: " + rs.getString("nom") + " - Email: " + rs.getString("email") + " - Password: " + rs.getString("motDePasse"));
                    System.out.println("Coach ID: " + rs.getString("idCoach"));
                } else {
                    System.out.println("No coach found");
                }
            }
            
            // Test 3: Check available columns
            System.out.println("\n=== Test 3: Available Columns ===");
            try (Statement stmt = conn.createStatement(); 
                 ResultSet rs = stmt.executeQuery(query2)) {
                if (rs.next()) {
                    ResultSetMetaData meta = rs.getMetaData();
                    for (int i = 1; i <= meta.getColumnCount(); i++) {
                        System.out.println("Column " + i + ": " + meta.getColumnName(i) + " (" + meta.getColumnTypeName(i) + ")");
                    }
                }
            }
            
            conn.close();
            System.out.println("\n✓ Tests completed successfully");
            
        } catch (Exception e) {
            System.err.println("✗ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
