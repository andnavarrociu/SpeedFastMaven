package org.example;

import db.ConexionDB;

public class TestConexion {
    public static void main(String[] args) {
        try {
            System.out.println("Conectando...");
            System.out.println(ConexionDB.getConnection());
            System.out.println("OK ✅ Conexión exitosa");
        } catch (Exception e) {
            System.out.println("ERROR ❌");
            e.printStackTrace();
        }
    }
}