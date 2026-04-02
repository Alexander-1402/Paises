package org.example.paises;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ItemDAO {

    // Verifica si ya existe un país con el mismo nombre
    public boolean existeItem(String nombre) {
        String sql = "SELECT * FROM items WHERE nombre = ?";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            System.out.println("❌ Error al verificar: " + e.getMessage());
            return false;
        }
    }

    // Calcula la equivalencia automáticamente
    public int calcularEquivalencia(int habitantes) {
        return (int) Math.round((double) habitantes / 800);
    }

    // Registra el país y recalcula el ranking completo
    public boolean registrarItem(String nombre, int habitantes) {
        if (existeItem(nombre)) {
            return false;
        }

        int equivalencia = calcularEquivalencia(habitantes);

        String sql = "INSERT INTO items (nombre, habitantes, equivalencia, posicion) VALUES (?, ?, ?, 0)";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setInt(2, habitantes);
            ps.setInt(3, equivalencia);
            ps.executeUpdate();
            recalcularRanking();
            return true;
        } catch (Exception e) {
            System.out.println("❌ Error al registrar: " + e.getMessage());
            return false;
        }
    }

    // Recalcula el ranking de todos los países de menor a mayor habitantes
    public void recalcularRanking() {
        String sql = "SELECT id FROM items ORDER BY habitantes ASC, nombre ASC";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int posicion = 1;
            while (rs.next()) {
                int id = rs.getInt("id");
                String update = "UPDATE items SET posicion = ? WHERE id = ?";
                try (PreparedStatement psUpdate = con.prepareStatement(update)) {
                    psUpdate.setInt(1, posicion);
                    psUpdate.setInt(2, id);
                    psUpdate.executeUpdate();
                }
                posicion++;
            }
        } catch (Exception e) {
            System.out.println("❌ Error al recalcular ranking: " + e.getMessage());
        }
    }

    // Obtiene todos los países ordenados por posición
    public List<Item> obtenerTodos() {
        List<Item> lista = new ArrayList<>();
        String sql = "SELECT * FROM items ORDER BY posicion ASC";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Item(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getInt("habitantes"),
                        rs.getInt("equivalencia"),
                        rs.getInt("posicion")
                ));
            }
        } catch (Exception e) {
            System.out.println("❌ Error al obtener lista: " + e.getMessage());
        }
        return lista;
    }

    // Elimina un país por id y recalcula el ranking
    public boolean eliminarItem(int id) {
        String sql = "DELETE FROM items WHERE id = ?";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            recalcularRanking();
            return true;
        } catch (Exception e) {
            System.out.println("❌ Error al eliminar: " + e.getMessage());
            return false;
        }
    }

    // Busca países por nombre (sin distinguir mayúsculas)
    public List<Item> buscarPorNombre(String nombre) {
        List<Item> lista = new ArrayList<>();
        String sql = "SELECT * FROM items WHERE LOWER(nombre) LIKE LOWER(?) ORDER BY posicion ASC";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + nombre + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new Item(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getInt("habitantes"),
                        rs.getInt("equivalencia"),
                        rs.getInt("posicion")
                ));
            }
        } catch (Exception e) {
            System.out.println("❌ Error al buscar: " + e.getMessage());
        }
        return lista;
    }
}