package db;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class TestQuery {
    public static void main(String[] args) {
        String sql = "SELECT 1";

        try (Connection cn = ConexionDB.getConnection();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                System.out.println("✅ Query OK, resultado: " + rs.getInt(1));
            }

        } catch (Exception e) {
            System.out.println("❌ Error en query: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

