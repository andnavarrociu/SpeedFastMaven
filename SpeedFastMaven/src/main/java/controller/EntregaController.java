package controller;

import dao.EntregaDAO;
import model.Entrega;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class EntregaController {

    private final EntregaDAO entregaDAO = new EntregaDAO();

    public List<Entrega> listarEntregas() {
        return entregaDAO.listar();
    }

    public boolean crearEntrega(int idPedido, int idRepartidor, LocalDate fecha, LocalTime hora) {
        return entregaDAO.create(new Entrega(idPedido, idRepartidor, fecha, hora));
    }

    public boolean actualizarEntrega(int id, int idPedido, int idRepartidor, LocalDate fecha, LocalTime hora) {
        return entregaDAO.update(new Entrega(id, idPedido, idRepartidor, fecha, hora));
    }

    public boolean eliminarEntrega(int id) {
        return entregaDAO.delete(id);
    }
}
