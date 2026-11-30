package com.agripac.ui;

import com.agripac.dao.CatalogoDAO;
import com.agripac.dao.ConsultaDAO;
import com.agripac.dao.PedidoDAO;
import com.agripac.model.Cliente;
import com.agripac.model.DetallePedido;
import com.agripac.model.PedidoCompra;
import com.agripac.model.Producto;
import com.agripac.util.JPAUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Interfaz básica en Swing: CRUD de pedidos, consultas JPQL y consulta paginada. */
public class VentanaPrincipal extends JFrame {

    private static final String[] ESTADOS =
            {PedidoCompra.PENDIENTE, PedidoCompra.APROBADO, PedidoCompra.ANULADO};
    private static final String[] CATEGORIAS =
            {"Agroquímicos", "Semillas", "Fertilizantes", "Salud animal"};

    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final CatalogoDAO catalogoDAO = new CatalogoDAO();
    private final ConsultaDAO consultaDAO = new ConsultaDAO();

    // Pestaña 1: CRUD
    private final DefaultTableModel modeloPedidos =
            crearModelo("ID", "Fecha", "Estado", "Cliente", "Total ($)", "Detalle");
    private final JTable tablaPedidos = new JTable(modeloPedidos);

    // Pestaña 2: consultas
    private final JTextArea salida = new JTextArea();

    // Pestaña 3: filtrado, ordenamiento y paginación
    private final JComboBox<Cliente> cbClientePag = new JComboBox<>();
    private final JTextField txtDesde = new JTextField(LocalDate.now().minusDays(60).toString(), 10);
    private final JTextField txtHasta = new JTextField(LocalDate.now().toString(), 10);
    private final DefaultTableModel modeloPag = crearModelo("ID", "Fecha", "Estado", "Cliente", "Total ($)");
    private final JButton btnAnterior = new JButton("< Anterior");
    private final JButton btnSiguiente = new JButton("Siguiente >");
    private final JLabel lblPagina = new JLabel("Presione Buscar");
    private Long pagClienteId;
    private LocalDate pagDesde;
    private LocalDate pagHasta;
    private int pagina;
    private int paginas;
    private long totalPag;

    public VentanaPrincipal() {
        super("Agripac S.A. - Pedidos de compra");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                JPAUtil.cerrar();
            }
        });

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Pedidos (CRUD)", panelPedidos());
        tabs.addTab("Consultas JPQL", panelConsultas());
        tabs.addTab("Filtro, orden y paginación", panelPaginacion());
        add(tabs);

        setSize(1000, 620);
        setLocationRelativeTo(null);
        cargarPedidos();
    }

    // =====================================================================
    // PESTAÑA 1: CRUD DE PEDIDOS
    // =====================================================================

    private JPanel panelPedidos() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));

        JButton btnNuevo = new JButton("Nuevo pedido");
        JButton btnEstado = new JButton("Cambiar estado");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnRefrescar = new JButton("Refrescar");
        btnNuevo.addActionListener(e -> nuevoPedido());
        btnEstado.addActionListener(e -> cambiarEstado());
        btnEliminar.addActionListener(e -> eliminarPedido());
        btnRefrescar.addActionListener(e -> cargarPedidos());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(btnNuevo);
        botones.add(btnEstado);
        botones.add(btnEliminar);
        botones.add(btnRefrescar);

        tablaPedidos.setRowHeight(22);
        tablaPedidos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaPedidos.getColumnModel().getColumn(0).setPreferredWidth(40);
        tablaPedidos.getColumnModel().getColumn(5).setPreferredWidth(420);

        p.add(botones, BorderLayout.NORTH);
        p.add(new JScrollPane(tablaPedidos), BorderLayout.CENTER);
        return p;
    }

    private void cargarPedidos() {
        try {
            modeloPedidos.setRowCount(0);
            for (PedidoCompra p : pedidoDAO.listar()) {
                StringBuilder det = new StringBuilder();
                for (DetallePedido d : p.getDetalles()) {
                    if (det.length() > 0) det.append("; ");
                    det.append(d.getProducto().getNombre()).append(" x").append(d.getCantidad());
                }
                modeloPedidos.addRow(new Object[]{
                        p.getId(), p.getFecha(), p.getEstado(),
                        p.getCliente().getNombre(), p.getTotal(), det.toString()});
            }
        } catch (RuntimeException ex) {
            error(ex);
        }
    }

    private void nuevoPedido() {
        try {
            JComboBox<Cliente> cbCliente = new JComboBox<>(catalogoDAO.clientes().toArray(new Cliente[0]));
            JComboBox<Producto> cbProducto = new JComboBox<>(catalogoDAO.productos().toArray(new Producto[0]));
            JSpinner spCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 10000, 1));

            JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
            form.add(new JLabel("Cliente:"));
            form.add(cbCliente);
            form.add(new JLabel("Producto:"));
            form.add(cbProducto);
            form.add(new JLabel("Cantidad:"));
            form.add(spCantidad);

            int r = JOptionPane.showConfirmDialog(this, form, "Nuevo pedido",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (r != JOptionPane.OK_OPTION) return;

            PedidoCompra creado = pedidoDAO.crear(
                    ((Cliente) cbCliente.getSelectedItem()).getId(),
                    ((Producto) cbProducto.getSelectedItem()).getId(),
                    (Integer) spCantidad.getValue());
            cargarPedidos();
            JOptionPane.showMessageDialog(this,
                    "Pedido #" + creado.getId() + " creado. Total: $" + creado.getTotal());
        } catch (RuntimeException ex) {
            error(ex);
        }
    }

    private void cambiarEstado() {
        Long id = idSeleccionado();
        if (id == null) return;
        JComboBox<String> cb = new JComboBox<>(ESTADOS);
        int r = JOptionPane.showConfirmDialog(this, cb, "Nuevo estado del pedido #" + id,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return;
        try {
            pedidoDAO.actualizarEstado(id, (String) cb.getSelectedItem());
            cargarPedidos();
        } catch (RuntimeException ex) {
            error(ex);
        }
    }

    private void eliminarPedido() {
        Long id = idSeleccionado();
        if (id == null) return;
        int r = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el pedido #" + id + " y sus detalles?", "Confirmar",
                JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) return;
        try {
            pedidoDAO.eliminar(id);
            cargarPedidos();
        } catch (RuntimeException ex) {
            error(ex);
        }
    }

    private Long idSeleccionado() {
        int fila = tablaPedidos.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un pedido de la tabla.");
            return null;
        }
        return (Long) modeloPedidos.getValueAt(fila, 0);
    }

    // =====================================================================
    // PESTAÑA 2: CONSULTAS JPQL
    // =====================================================================

    private JPanel panelConsultas() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel filtros = new JPanel();
        filtros.setLayout(new BoxLayout(filtros, BoxLayout.Y_AXIS));

        // Consulta 1: JOIN producto-categoría
        JComboBox<String> cbCat = new JComboBox<>(CATEGORIAS);
        JSpinner spMin = new JSpinner(new SpinnerNumberModel(20, 0, 100000, 1));
        JSpinner spPag = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
        JButton b1 = new JButton("Ejecutar");
        b1.addActionListener(e -> consultaStock((String) cbCat.getSelectedItem(),
                (Integer) spMin.getValue(), (Integer) spPag.getValue()));
        filtros.add(fila("1. Productos con stock bajo por categoría (JOIN, 5 por página)",
                new JLabel("Categoría:"), cbCat, new JLabel("Stock menor a:"), spMin,
                new JLabel("Página:"), spPag, b1));

        // Consulta 2: agregación
        JTextField txtMonto = new JTextField("500", 8);
        JButton b2 = new JButton("Ejecutar");
        b2.addActionListener(e -> consultaTopClientes(txtMonto.getText()));
        filtros.add(fila("2. Top 5 clientes con compras aprobadas sobre un monto (SUM, GROUP BY, HAVING)",
                new JLabel("Monto mayor a ($):"), txtMonto, b2));

        // Consulta 3: JOIN FETCH
        JComboBox<String> cbEstado = new JComboBox<>(ESTADOS);
        JButton b3 = new JButton("Ejecutar");
        b3.addActionListener(e -> consultaPorEstado((String) cbEstado.getSelectedItem()));
        filtros.add(fila("3. Pedidos por estado con sus detalles (JOIN FETCH)",
                new JLabel("Estado:"), cbEstado, b3));

        salida.setEditable(false);
        salida.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        root.add(filtros, BorderLayout.NORTH);
        root.add(new JScrollPane(salida), BorderLayout.CENTER);
        return root;
    }

    private JPanel fila(String titulo, Component... componentes) {
        JPanel f = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        f.setBorder(new TitledBorder(titulo));
        for (Component c : componentes) f.add(c);
        return f;
    }

    private void consultaStock(String categoria, int minimo, int pagina) {
        try {
            List<Producto> lista = consultaDAO.productosBajoStock(categoria, minimo, pagina - 1);
            StringBuilder sb = new StringBuilder("Productos de '" + categoria
                    + "' con stock menor a " + minimo + " (página " + pagina + "):\n\n");
            if (lista.isEmpty()) sb.append("Sin resultados.");
            for (Producto p : lista) sb.append(p).append('\n');
            salida.setText(sb.toString());
        } catch (RuntimeException ex) {
            error(ex);
        }
    }

    private void consultaTopClientes(String montoTexto) {
        try {
            BigDecimal monto = new BigDecimal(montoTexto.trim());
            List<Object[]> filas = consultaDAO.topClientes(monto);
            StringBuilder sb = new StringBuilder("Clientes con compras aprobadas mayores a $" + monto + ":\n\n");
            if (filas.isEmpty()) sb.append("Ningún cliente supera ese monto.");
            int puesto = 1;
            for (Object[] f : filas) {
                sb.append(String.format("%d. %-28s $%s%n", puesto++, f[0], f[1]));
            }
            salida.setText(sb.toString());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese un monto válido (ej. 500).",
                    "Dato inválido", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            error(ex);
        }
    }

    private void consultaPorEstado(String estado) {
        try {
            List<PedidoCompra> lista = consultaDAO.pedidosPorEstadoConDetalles(estado);
            StringBuilder sb = new StringBuilder("Pedidos en estado " + estado + ":\n\n");
            if (lista.isEmpty()) sb.append("Sin resultados.");
            for (PedidoCompra p : lista) {
                sb.append(p.resumen()).append('\n').append(p.detalleTexto());
            }
            salida.setText(sb.toString());
        } catch (RuntimeException ex) {
            error(ex);
        }
    }

    // =====================================================================
    // PESTAÑA 3: FILTRADO + ORDENAMIENTO + PAGINACIÓN
    // =====================================================================

    private JPanel panelPaginacion() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));

        for (Cliente c : catalogoDAO.clientes()) cbClientePag.addItem(c);
        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> buscarPaginado());
        btnAnterior.addActionListener(e -> { pagina--; cargarPagina(); });
        btnSiguiente.addActionListener(e -> { pagina++; cargarPagina(); });
        btnAnterior.setEnabled(false);
        btnSiguiente.setEnabled(false);

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filtros.setBorder(new TitledBorder("Pedidos PENDIENTES de un cliente (orden: fecha descendente, 10 por página)"));
        filtros.add(new JLabel("Cliente:"));
        filtros.add(cbClientePag);
        filtros.add(new JLabel("Desde (AAAA-MM-DD):"));
        filtros.add(txtDesde);
        filtros.add(new JLabel("Hasta:"));
        filtros.add(txtHasta);
        filtros.add(btnBuscar);

        JTable tabla = new JTable(modeloPag);
        tabla.setRowHeight(22);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        pie.add(btnAnterior);
        pie.add(lblPagina);
        pie.add(btnSiguiente);

        p.add(filtros, BorderLayout.NORTH);
        p.add(new JScrollPane(tabla), BorderLayout.CENTER);
        p.add(pie, BorderLayout.SOUTH);
        return p;
    }

    private void buscarPaginado() {
        try {
            pagClienteId = ((Cliente) cbClientePag.getSelectedItem()).getId();
            pagDesde = LocalDate.parse(txtDesde.getText().trim());
            pagHasta = LocalDate.parse(txtHasta.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Use el formato de fecha AAAA-MM-DD (ej. 2026-11-15).",
                    "Fecha inválida", JOptionPane.WARNING_MESSAGE);
            return;
        } catch (NullPointerException ex) {
            JOptionPane.showMessageDialog(this, "No hay clientes cargados.");
            return;
        }
        try {
            totalPag = consultaDAO.contarPendientesDeCliente(pagClienteId, pagDesde, pagHasta);
            paginas = (int) Math.ceil(totalPag / (double) ConsultaDAO.TAM_PAGINA_PEDIDOS);
            pagina = 0;
            if (totalPag == 0) {
                modeloPag.setRowCount(0);
                lblPagina.setText("Sin pedidos pendientes en ese rango");
                btnAnterior.setEnabled(false);
                btnSiguiente.setEnabled(false);
                return;
            }
            cargarPagina();
        } catch (RuntimeException ex) {
            error(ex);
        }
    }

    private void cargarPagina() {
        try {
            modeloPag.setRowCount(0);
            for (PedidoCompra p : consultaDAO.pendientesDeCliente(pagClienteId, pagDesde, pagHasta, pagina)) {
                modeloPag.addRow(new Object[]{p.getId(), p.getFecha(), p.getEstado(),
                        p.getCliente().getNombre(), p.getTotal()});
            }
            lblPagina.setText(String.format("Página %d de %d  (%d pedidos)", pagina + 1, paginas, totalPag));
            btnAnterior.setEnabled(pagina > 0);
            btnSiguiente.setEnabled(pagina + 1 < paginas);
        } catch (RuntimeException ex) {
            error(ex);
        }
    }

    // =====================================================================
    // AUXILIARES
    // =====================================================================

    private static DefaultTableModel crearModelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private void error(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage() == null ? ex.toString() : ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
