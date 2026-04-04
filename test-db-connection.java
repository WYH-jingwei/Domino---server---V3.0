import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class test-db-connection {
    public static void main(String[] args) {
        try {
            // 加载H2驱动
            Class.forName("org.h2.Driver");
            
            // 连接到H2数据库
            // 注意：数据库URL需要与application.properties中的配置一致
            Connection conn = DriverManager.getConnection(
                "jdbc:h2:file:./domino_db", // 数据库URL
                "sa", // 用户名
                "" // 密码
            );
            
            Statement stmt = conn.createStatement();
            
            // 查询所有用户
            ResultSet rs = stmt.executeQuery("SELECT * FROM users");
            
            System.out.println("所有用户:");
            while (rs.next()) {
                System.out.println("ID: " + rs.getLong("id"));
                System.out.println("用户名: " + rs.getString("username"));
                System.out.println("密码: " + rs.getString("password"));
                System.out.println("状态: " + rs.getString("status"));
                System.out.println("角色: " + rs.getString("role"));
                System.out.println("====================");
            }
            
            // 特别查询test_user
            rs = stmt.executeQuery("SELECT * FROM users WHERE username = 'test_user'");
            if (rs.next()) {
                System.out.println("\ntest_user用户存在:");
                System.out.println("用户名: " + rs.getString("username"));
                System.out.println("密码: " + rs.getString("password"));
                System.out.println("状态: " + rs.getString("status"));
            } else {
                System.out.println("\ntest_user用户不存在");
            }
            
            rs.close();
            stmt.close();
            conn.close();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}