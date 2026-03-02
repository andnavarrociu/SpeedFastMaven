package controller;

import dao.RepartidorDAO;
import model.Repartidor;

import java.util.List;

public class RepartidorController {

    private final RepartidorDAO repartidorDAO = new RepartidorDAO();

    public List<Repartidor> listarRepartidores() {
        return repartidorDAO.listar();
    }

    public boolean crearRepartidor(String nombre) {
        return repartidorDAO.create(new Repartidor(nombre));
    }

    public boolean actualizarRepartidor(int id, String nombre) {
        return repartidorDAO.update(new Repartidor(id, nombre));
    }

    public boolean eliminarRepartidor(int id) {
        return repartidorDAO.delete(id);
    }
}
