package Util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Lớp tiện ích hỗ trợ làm việc với CSDL quan hệ
 *
 * @author NghiemN
 * @version 1.1 - đã fix lỗi connection instance SQL Server
 */
public class XJdbc {

    private static Connection connection;

    /**
     * Mở kết nối nếu chưa mở hoặc đã đóng
     *
     * @return Kết nối đã sẵn sàng
     */
    public static Connection openConnection() {
        // Driver JDBC của Microsoft SQL Server
        var driver = "com.microsoft.sqlserver.jdbc.SQLServerDriver";
        var dburl
                = "jdbc:sqlserver://localhost:1433;database=QL_DongHoo;encrypt=true;trustServerCertificate=true;";
        var username = "sa";
        var password = "123456";

        try {
            if (!XJdbc.isReady()) {
                Class.forName(driver);
                connection = DriverManager.getConnection(dburl, username, password);
            }
        } catch (ClassNotFoundException | SQLException e) {
            // In ra lỗi để dễ debug hơn
            System.err.println("Lỗi khi mở kết nối DB: " + e.getMessage());
            throw new RuntimeException(e);
        }
        return connection;
    }

    /**
     * Đóng kết nối
     */
    public static void closeConnection() {
        try {
            if (XJdbc.isReady()) {
                connection.close();
                 connection = null; // reset connection để lần sau mở lại
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Kiểm tra kết nối đã sẵn sàng hay chưa
     *
     * @return true nếu kết nối đã được mở
     */
    public static boolean isReady() {
        try {
            return (connection != null && !connection.isClosed());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Thao tác dữ liệu (INSERT, UPDATE, DELETE)
     *
     * @param sql câu lệnh SQL
     * @param values các giá trị tham số
     * @return số bản ghi bị ảnh hưởng
     */
    public static int executeUpdate(String sql, Object... values) {
        try {
            var stmt = XJdbc.getStmt(sql, values);
            return stmt.executeUpdate();
        } catch (SQLException ex) {
            System.err.println("Lỗi executeUpdate: " + ex.getMessage());
            throw new RuntimeException(ex);
        }
    }

    /**
     * Truy vấn dữ liệu SELECT
     *
     * @param sql câu lệnh SQL
     * @param values các giá trị tham số
     * @return ResultSet
     */
    public static ResultSet executeQuery(String sql, Object... values) {
        try {
            var stmt = XJdbc.getStmt(sql, values);
            return stmt.executeQuery();
        } catch (SQLException ex) {
            System.err.println("Lỗi executeQuery: " + ex.getMessage());
            throw new RuntimeException(ex);
        }
    }

    /**
     * Lấy một giá trị duy nhất từ truy vấn
     *
     * @param <T> kiểu trả về
     * @param sql câu lệnh SQL
     * @param values tham số
     * @return giá trị truy vấn hoặc null
     */
    public static <T> T getValue(String sql, Object... values) {
        try {
            var rs = XJdbc.executeQuery(sql, values);
            if (rs.next()) {
                return (T) rs.getObject(1);
            }
            return null;
        } catch (SQLException ex) {
            System.err.println("Lỗi getValue: " + ex.getMessage());
            throw new RuntimeException(ex);
        }
    }

    /**
     * Tạo PreparedStatement với các tham số truyền vào
     *
     * @param sql câu lệnh SQL hoặc procedure
     * @param values tham số
     * @return PreparedStatement
     * @throws SQLException
     */
    private static PreparedStatement getStmt(String sql, Object... values) throws SQLException {
        var conn = XJdbc.openConnection();
        var stmt = sql.trim().startsWith("{") ? conn.prepareCall(sql) : conn.prepareStatement(sql);
        for (int i = 0; i < values.length; i++) {
            stmt.setObject(i + 1, values[i]);
        }
        return stmt;
    }

    // Hàm demo test
    public static void main(String[] args) {
        try {
          
            System.out.println("Kết nối và truy vấn thành công!");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            XJdbc.closeConnection();
        }
    }

    private static void demo1() {
        String sql = "SELECT * FROM Drinks WHERE UnitPrice BETWEEN ? AND ?";
        var rs = XJdbc.executeQuery(sql, 1.5, 5.0);
        try {
            while (rs.next()) {
                System.out.printf("Drink: %s - Price: %.2f%n", rs.getString("Name"), rs.getDouble("UnitPrice"));
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void demo2() {
        String sql = "SELECT max(UnitPrice) FROM Drinks WHERE UnitPrice > ?";
        var maxPrice = XJdbc.getValue(sql, 1.5);
        System.out.println("Max Price > 1.5: " + maxPrice);
    }

    private static void demo3() {
        String sql = "DELETE FROM Drinks WHERE UnitPrice < ?";
        var count = XJdbc.executeUpdate(sql, 0.0);
        System.out.println("Deleted rows: " + count);
    }
}