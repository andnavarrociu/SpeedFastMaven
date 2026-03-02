package controller;

import dao.PedidoDAO;
import model.EstadoPedido;
import model.Pedido;
import model.TipoPedido;

import java.util.List;

public class PedidoController {

    private final PedidoDAO pedidoDAO = new PedidoDAO();

    public List<Pedido> listarPedidos() {
        return pedidoDAO.listar();
    }

    public void crearPedido(String direccion, TipoPedido tipo, EstadoPedido estado) {
        pedidoDAO.create(new Pedido(direccion, tipo, estado));
    }

    public void actualizarPedido(int id, String direccion, TipoPedido tipo, EstadoPedido estado) {
        pedidoDAO.update(new Pedido(id, direccion, tipo, estado));
    }

    public void eliminarPedido(int id) {
        pedidoDAO.delete(id);
    }
}
