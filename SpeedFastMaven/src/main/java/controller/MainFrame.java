package controller;

import dao.EntregaDAO;
import dao.PedidoDAO;
import dao.RepartidorDAO;
import model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class MainFrame extends JFrame {

    // DAO
    private final RepartidorDAO repartidorDAO = new RepartidorDAO();
    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final EntregaDAO entregaDAO = new EntregaDAO();

    // Tab Repartidores
    private JTable tblRepartidores;
    private DefaultTableModel modelRepartidores;
    private JTextField txtRepId, txtRepNombre;

    // Tab Pedidos
    private JTable tblPedidos;
    private DefaultTableModel modelPedidos;
    private JTextField txtPedId, txtPedDireccion;
    private JComboBox<TipoPedido> cbTipoPedido;
    private JComboBox<EstadoPedido> cbEstadoPedido;

    // Tab Entregas
    private JTable tblEntregas;
    private DefaultTableModel modelEntregas;
    private JTextField txtEntId, txtFecha, txtHora; // fecha: yyyy-mm-dd, hora: HH:mm:ss
    private JComboBox<Pedido> cbPedido;
    private JComboBox<Repartidor> cbRepartidor;

    public MainFrame() {
        setTitle("SpeedFast - Gestión (CRUD + JDBC + Swing)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(950, 600);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Repartidores", buildRepartidoresPanel());
        tabs.addTab("Pedidos", buildPedidosPanel());
        tabs.addTab("Entregas", buildEntregasPanel());

        add(tabs);

        // Cargar tablas/combos inicial
        refreshRepartidores();
        refreshPedidos();
        refreshEntregas();
        refreshCombosEntregas();
    }

    // =========================
    // REPARTIDORES
    // =========================
    private JPanel buildRepartidoresPanel() {
        JPanel p = new JPanel(new BorderLayout(10,10));

        modelRepartidores = new DefaultTableModel(new Object[]{"ID","Nombre"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblRepartidores = new JTable(modelRepartidores);
        tblRepartidores.getSelectionModel().addListSelectionListener(e -> {
            int row = tblRepartidores.getSelectedRow();
            if (row >= 0) {
                txtRepId.setText(modelRepartidores.getValueAt(row, 0).toString());
                txtRepNombre.setText(modelRepartidores.getValueAt(row, 1).toString());
            }
        });

        p.add(new JScrollPane(tblRepartidores), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(2,4,8,8));
        txtRepId = new JTextField(); txtRepId.setEditable(false);
        txtRepNombre = new JTextField();

        JButton btnCrear = new JButton("Registrar");
        btnCrear.addActionListener(e -> crearRepartidor());

        JButton btnActualizar = new JButton("Editar");
        btnActualizar.addActionListener(e -> editarRepartidor());

        JButton btnEliminar = new JButton("Eliminar");
        btnEliminar.addActionListener(e -> eliminarRepartidor());

        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.addActionListener(e -> limpiarRepartidor());

        form.add(new JLabel("ID:"));
        form.add(txtRepId);
        form.add(new JLabel("Nombre:"));
        form.add(txtRepNombre);

        form.add(btnCrear);
        form.add(btnActualizar);
        form.add(btnEliminar);
        form.add(btnLimpiar);

        p.add(form, BorderLayout.SOUTH);
        return p;
    }

    private void crearRepartidor() {
        String nombre = txtRepNombre.getText().trim();
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nombre obligatorio.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean ok = repartidorDAO.create(new Repartidor(nombre));
        JOptionPane.showMessageDialog(this, ok ? "Repartidor registrado." : "Error al registrar.");
        if (ok) {
            refreshRepartidores();
            refreshCombosEntregas();
            limpiarRepartidor();
        }
    }

    private void editarRepartidor() {
        String idTxt = txtRepId.getText().trim();
        String nombre = txtRepNombre.getText().trim();

        if (idTxt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecciona un repartidor de la tabla.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nombre obligatorio.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = Integer.parseInt(idTxt);
        boolean ok = repartidorDAO.update(new Repartidor(id, nombre));
        JOptionPane.showMessageDialog(this, ok ? "Repartidor actualizado." : "Error al actualizar.");
        if (ok) {
            refreshRepartidores();
            refreshCombosEntregas();
            limpiarRepartidor();
        }
    }

    private void eliminarRepartidor() {
        String idTxt = txtRepId.getText().trim();
        if (idTxt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecciona un repartidor de la tabla.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = Integer.parseInt(idTxt);

        int confirm = JOptionPane.showConfirmDialog(this, "¿Eliminar repartidor ID " + id + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        boolean ok = repartidorDAO.delete(id);
        JOptionPane.showMessageDialog(this, ok ? "Repartidor eliminado." : "Error al eliminar (¿tiene entregas asociadas?).");
        if (ok) {
            refreshRepartidores();
            refreshCombosEntregas();
            limpiarRepartidor();
        }
    }

    private void limpiarRepartidor() {
        txtRepId.setText("");
        txtRepNombre.setText("");
        tblRepartidores.clearSelection();
    }

    private void refreshRepartidores() {
        modelRepartidores.setRowCount(0);
        List<Repartidor> lista = repartidorDAO.readAll();
        for (Repartidor r : lista) {
            modelRepartidores.addRow(new Object[]{r.getId(), r.getNombre()});
        }
    }

    // =========================
    // PEDIDOS
    // =========================
    private JPanel buildPedidosPanel() {
        JPanel p = new JPanel(new BorderLayout(10,10));

        modelPedidos = new DefaultTableModel(new Object[]{"ID","Dirección","Tipo","Estado"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPedidos = new JTable(modelPedidos);
        tblPedidos.getSelectionModel().addListSelectionListener(e -> {
            int row = tblPedidos.getSelectedRow();
            if (row >= 0) {
                txtPedId.setText(modelPedidos.getValueAt(row, 0).toString());
                txtPedDireccion.setText(modelPedidos.getValueAt(row, 1).toString());
                cbTipoPedido.setSelectedItem(TipoPedido.valueOf(modelPedidos.getValueAt(row, 2).toString()));
                cbEstadoPedido.setSelectedItem(EstadoPedido.valueOf(modelPedidos.getValueAt(row, 3).toString()));
            }
        });

        p.add(new JScrollPane(tblPedidos), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(3,4,8,8));
        txtPedId = new JTextField(); txtPedId.setEditable(false);
        txtPedDireccion = new JTextField();
        cbTipoPedido = new JComboBox<>(TipoPedido.values());
        cbEstadoPedido = new JComboBox<>(EstadoPedido.values());

        JButton btnCrear = new JButton("Registrar");
        btnCrear.addActionListener(e -> crearPedido());

        JButton btnActualizar = new JButton("Editar");
        btnActualizar.addActionListener(e -> editarPedido());

        JButton btnEliminar = new JButton("Eliminar");
        btnEliminar.addActionListener(e -> eliminarPedido());

        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.addActionListener(e -> limpiarPedido());

        form.add(new JLabel("ID:"));
        form.add(txtPedId);
        form.add(new JLabel("Dirección:"));
        form.add(txtPedDireccion);

        form.add(new JLabel("Tipo:"));
        form.add(cbTipoPedido);
        form.add(new JLabel("Estado:"));
        form.add(cbEstadoPedido);

        form.add(btnCrear);
        form.add(btnActualizar);
        form.add(btnEliminar);
        form.add(btnLimpiar);

        p.add(form, BorderLayout.SOUTH);
        return p;
    }

    private void crearPedido() {
        String direccion = txtPedDireccion.getText().trim();
        if (direccion.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Dirección obligatoria.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        TipoPedido tipo = (TipoPedido) cbTipoPedido.getSelectedItem();
        EstadoPedido estado = (EstadoPedido) cbEstadoPedido.getSelectedItem();

        boolean ok = pedidoDAO.create(new Pedido(direccion, tipo, estado));
        JOptionPane.showMessageDialog(this, ok ? "Pedido registrado." : "Error al registrar.");
        if (ok) {
            refreshPedidos();
            refreshCombosEntregas();
            limpiarPedido();
        }
    }

    private void editarPedido() {
        String idTxt = txtPedId.getText().trim();
        String direccion = txtPedDireccion.getText().trim();
        if (idTxt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecciona un pedido de la tabla.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (direccion.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Dirección obligatoria.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = Integer.parseInt(idTxt);
        TipoPedido tipo = (TipoPedido) cbTipoPedido.getSelectedItem();
        EstadoPedido estado = (EstadoPedido) cbEstadoPedido.getSelectedItem();

        boolean ok = pedidoDAO.update(new Pedido(id, direccion, tipo, estado));
        JOptionPane.showMessageDialog(this, ok ? "Pedido actualizado." : "Error al actualizar.");
        if (ok) {
            refreshPedidos();
            refreshCombosEntregas();
            limpiarPedido();
        }
    }

    private void eliminarPedido() {
        String idTxt = txtPedId.getText().trim();
        if (idTxt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecciona un pedido de la tabla.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = Integer.parseInt(idTxt);

        int confirm = JOptionPane.showConfirmDialog(this, "¿Eliminar pedido ID " + id + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        boolean ok = pedidoDAO.delete(id);
        JOptionPane.showMessageDialog(this, ok ? "Pedido eliminado." : "Error al eliminar (¿tiene entregas asociadas?).");
        if (ok) {
            refreshPedidos();
            refreshCombosEntregas();
            limpiarPedido();
        }
    }

    private void limpiarPedido() {
        txtPedId.setText("");
        txtPedDireccion.setText("");
        cbTipoPedido.setSelectedIndex(0);
        cbEstadoPedido.setSelectedIndex(0);
        tblPedidos.clearSelection();
    }

    private void refreshPedidos() {
        modelPedidos.setRowCount(0);
        List<Pedido> lista = pedidoDAO.readAll();
        for (Pedido p : lista) {
            modelPedidos.addRow(new Object[]{p.getId(), p.getDireccion(), p.getTipo().name(), p.getEstado().name()});
        }
    }

    // =========================
    // ENTREGAS
    // =========================
    private JPanel buildEntregasPanel() {
        JPanel p = new JPanel(new BorderLayout(10,10));

        modelEntregas = new DefaultTableModel(new Object[]{"ID","ID_Pedido","ID_Repartidor","Fecha","Hora"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblEntregas = new JTable(modelEntregas);
        tblEntregas.getSelectionModel().addListSelectionListener(e -> {
            int row = tblEntregas.getSelectedRow();
            if (row >= 0) {
                txtEntId.setText(modelEntregas.getValueAt(row, 0).toString());
                int idPedido = Integer.parseInt(modelEntregas.getValueAt(row, 1).toString());
                int idRep = Integer.parseInt(modelEntregas.getValueAt(row, 2).toString());
                txtFecha.setText(modelEntregas.getValueAt(row, 3).toString());
                txtHora.setText(modelEntregas.getValueAt(row, 4).toString());

                // seleccionar en combos por ID
                selectPedidoById(idPedido);
                selectRepartidorById(idRep);
            }
        });

        p.add(new JScrollPane(tblEntregas), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(3,4,8,8));
        txtEntId = new JTextField(); txtEntId.setEditable(false);
        cbPedido = new JComboBox<>();
        cbRepartidor = new JComboBox<>();
        txtFecha = new JTextField("2026-03-01"); // ejemplo
        txtHora = new JTextField("12:00:00");   // ejemplo

        JButton btnCrear = new JButton("Registrar");
        btnCrear.addActionListener(e -> crearEntrega());

        JButton btnActualizar = new JButton("Editar");
        btnActualizar.addActionListener(e -> editarEntrega());

        JButton btnEliminar = new JButton("Eliminar");
        btnEliminar.addActionListener(e -> eliminarEntrega());

        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.addActionListener(e -> limpiarEntrega());

        form.add(new JLabel("ID:"));
        form.add(txtEntId);
        form.add(new JLabel("Pedido (BD):"));
        form.add(cbPedido);

        form.add(new JLabel("Repartidor (BD):"));
        form.add(cbRepartidor);
        form.add(new JLabel("Fecha (yyyy-mm-dd):"));
        form.add(txtFecha);

        form.add(new JLabel("Hora (HH:mm:ss):"));
        form.add(txtHora);
        form.add(btnCrear);
        form.add(btnActualizar);
        form.add(btnEliminar);
        form.add(btnLimpiar);

        p.add(form, BorderLayout.SOUTH);
        return p;
    }

    private void refreshCombosEntregas() {
        // Pedidos
        cbPedido.removeAllItems();
        for (Pedido p : pedidoDAO.readAll()) cbPedido.addItem(p);

        // Repartidores
        cbRepartidor.removeAllItems();
        for (Repartidor r : repartidorDAO.readAll()) cbRepartidor.addItem(r);
    }

    private void selectPedidoById(int idPedido) {
        for (int i = 0; i < cbPedido.getItemCount(); i++) {
            Pedido p = cbPedido.getItemAt(i);
            if (p.getId() == idPedido) {
                cbPedido.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectRepartidorById(int idRep) {
        for (int i = 0; i < cbRepartidor.getItemCount(); i++) {
            Repartidor r = cbRepartidor.getItemAt(i);
            if (r.getId() == idRep) {
                cbRepartidor.setSelectedIndex(i);
                return;
            }
        }
    }

    private void crearEntrega() {
        Pedido pedido = (Pedido) cbPedido.getSelectedItem();
        Repartidor rep = (Repartidor) cbRepartidor.getSelectedItem();
        String fechaTxt = txtFecha.getText().trim();
        String horaTxt = txtHora.getText().trim();

        if (pedido == null || rep == null) {
            JOptionPane.showMessageDialog(this, "Debes seleccionar Pedido y Repartidor.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (fechaTxt.isEmpty() || horaTxt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fecha y hora son obligatorias.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            LocalDate fecha = LocalDate.parse(fechaTxt);
            LocalTime hora = LocalTime.parse(horaTxt);

            boolean ok = entregaDAO.create(new Entrega(pedido.getId(), rep.getId(), fecha, hora));
            JOptionPane.showMessageDialog(this, ok ? "Entrega registrada." : "Error al registrar entrega.");
            if (ok) {
                refreshEntregas();
                limpiarEntrega();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Formato inválido. Fecha: yyyy-mm-dd / Hora: HH:mm:ss", "Validación", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void editarEntrega() {
        String idTxt = txtEntId.getText().trim();
        if (idTxt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecciona una entrega de la tabla.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Pedido pedido = (Pedido) cbPedido.getSelectedItem();
        Repartidor rep = (Repartidor) cbRepartidor.getSelectedItem();
        String fechaTxt = txtFecha.getText().trim();
        String horaTxt = txtHora.getText().trim();

        if (pedido == null || rep == null) {
            JOptionPane.showMessageDialog(this, "Debes seleccionar Pedido y Repartidor.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int id = Integer.parseInt(idTxt);
            LocalDate fecha = LocalDate.parse(fechaTxt);
            LocalTime hora = LocalTime.parse(horaTxt);

            boolean ok = entregaDAO.update(new Entrega(id, pedido.getId(), rep.getId(), fecha, hora));
            JOptionPane.showMessageDialog(this, ok ? "Entrega actualizada." : "Error al actualizar entrega.");
            if (ok) {
                refreshEntregas();
                limpiarEntrega();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Formato inválido. Fecha: yyyy-mm-dd / Hora: HH:mm:ss", "Validación", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void eliminarEntrega() {
        String idTxt = txtEntId.getText().trim();
        if (idTxt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecciona una entrega de la tabla.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = Integer.parseInt(idTxt);

        int confirm = JOptionPane.showConfirmDialog(this, "¿Eliminar entrega ID " + id + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        boolean ok = entregaDAO.delete(id);
        JOptionPane.showMessageDialog(this, ok ? "Entrega eliminada." : "Error al eliminar entrega.");
        if (ok) {
            refreshEntregas();
            limpiarEntrega();
        }
    }

    private void limpiarEntrega() {
        txtEntId.setText("");
        txtFecha.setText("");
        txtHora.setText("");
        tblEntregas.clearSelection();
    }

    private void refreshEntregas() {
        modelEntregas.setRowCount(0);
        List<Entrega> lista = entregaDAO.readAll();
        for (Entrega e : lista) {
            modelEntregas.addRow(new Object[]{
                    e.getId(),
                    e.getIdPedido(),
                    e.getIdRepartidor(),
                    e.getFecha().toString(),
                    e.getHora().toString()
            });
        }
    }
}
