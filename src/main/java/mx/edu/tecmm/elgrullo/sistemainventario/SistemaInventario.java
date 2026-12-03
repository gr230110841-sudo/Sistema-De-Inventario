package mx.edu.tecmm.elgrullo.sistemainventario;

import mx.edu.tecmm.elgrullo.sistemainventario.modelo.Producto;
import mx.edu.tecmm.elgrullo.sistemainventario.infraestructura.Conexion;
import mx.edu.tecmm.elgrullo.sistemainventario.servicio.DaoProductos;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/** Interfaz de escritorio para consultar y administrar el inventario de una sucursal. */
public class SistemaInventario {
    private final DaoProductos dao = new DaoProductos();
    private final JComboBox<String> sucursal = new JComboBox<>(new String[]{"Autlán", "El Grullo", "Todas"});
    private final JTextField buscar = new JTextField(20);
    private final DefaultListModel<Producto> modelo = new DefaultListModel<>();
    private final JList<Producto> lista = new JList<>(modelo);
    private final JTextField nombre = new JTextField(22);
    private final JTextField descripcion = new JTextField(22);
    private final JTextField precio = new JTextField(10);
    private final JTextField existencia = new JTextField(10);
    private final JLabel estado = new JLabel("Selecciona una sucursal para cargar su inventario.");
    private int sucursalActual = 1;
    private boolean cambiandoSucursal;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            if (System.getenv("INVENTARIO_DB_PASSWORD") == null && !solicitarCredenciales()) return;
            try {
                Conexion.crearBasesFaltantes();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "No se pudieron preparar las bases de datos. El usuario de MySQL necesita permiso para crearlas.\n" + e.getMessage(),
                        "Conexión con MySQL", JOptionPane.ERROR_MESSAGE);
                return;
            }
            new SistemaInventario().mostrar();
        });
    }

    private static boolean solicitarCredenciales() {
        JTextField usuarioDb = new JTextField(System.getenv().getOrDefault("INVENTARIO_DB_USER", "root"), 20);
        JPasswordField claveDb = new JPasswordField(20);
        JPanel formulario = new JPanel(new GridLayout(0, 1, 4, 4));
        formulario.add(new JLabel("Usuario de MySQL:"));
        formulario.add(usuarioDb);
        formulario.add(new JLabel("Contraseña de MySQL:"));
        formulario.add(claveDb);
        int opcion = JOptionPane.showConfirmDialog(null, formulario, "Conexión con MySQL",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcion != JOptionPane.OK_OPTION) return false;
        if (usuarioDb.getText().isBlank()) {
            JOptionPane.showMessageDialog(null, "Escribe el usuario de MySQL.", "Conexión con MySQL", JOptionPane.ERROR_MESSAGE);
            return solicitarCredenciales();
        }
        Conexion.configurarCredenciales(usuarioDb.getText().trim(), claveDb.getPassword());
        return true;
    }

    private void mostrar() {
        JFrame ventana = new JFrame("Sistema de inventario por sucursal");
        ventana.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        ventana.setMinimumSize(new Dimension(780, 520));

        JPanel superior = new JPanel(new FlowLayout(FlowLayout.LEFT));
        superior.add(new JLabel("Sucursal:"));
        superior.add(sucursal);
        superior.add(new JLabel("Buscar:"));
        superior.add(buscar);
        JButton btnBuscar = new JButton("Buscar");
        superior.add(btnBuscar);

        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(lista);
        scroll.setBorder(BorderFactory.createTitledBorder("Productos"));

        JPanel campos = new JPanel(new GridBagLayout());
        campos.setBorder(BorderFactory.createTitledBorder("Datos del producto"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 6, 5, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.gridy = 0; campos.add(new JLabel("Nombre:"), g);
        g.gridx = 1; campos.add(nombre, g);
        g.gridx = 0; g.gridy++; campos.add(new JLabel("Descripción:"), g);
        g.gridx = 1; campos.add(descripcion, g);
        g.gridx = 0; g.gridy++; campos.add(new JLabel("Precio:"), g);
        g.gridx = 1; campos.add(precio, g);
        g.gridx = 0; g.gridy++; campos.add(new JLabel("Existencia:"), g);
        g.gridx = 1; campos.add(existencia, g);

        JButton btnNuevo = new JButton("Limpiar / Nuevo");
        JButton btnGuardar = new JButton("Guardar cambios");
        JButton btnVender = new JButton("Vender");
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acciones.add(btnNuevo); acciones.add(btnGuardar); acciones.add(btnVender);
        JPanel derecha = new JPanel(new BorderLayout(6, 6));
        derecha.add(campos, BorderLayout.CENTER);
        derecha.add(acciones, BorderLayout.SOUTH);

        JSplitPane contenido = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scroll, derecha);
        contenido.setResizeWeight(0.48);
        JPanel principal = new JPanel(new BorderLayout(8, 8));
        principal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        principal.add(superior, BorderLayout.NORTH);
        principal.add(contenido, BorderLayout.CENTER);
        principal.add(estado, BorderLayout.SOUTH);
        ventana.setContentPane(principal);

        btnBuscar.addActionListener(e -> cargar());
        buscar.addActionListener(e -> cargar());
        sucursal.addActionListener(e -> cambiarSucursal(ventana));
        btnNuevo.addActionListener(e -> limpiarFormulario());
        btnGuardar.addActionListener(e -> guardar());
        btnVender.addActionListener(e -> vender());
        lista.addListSelectionListener(this::seleccionarProducto);
        cargar();
        ventana.pack();
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    }

    private int sucursalSeleccionada() { return sucursal.getSelectedIndex() + 1; }

    private void cambiarSucursal(JFrame ventana) {
        if (cambiandoSucursal) return;
        int nuevaSucursal = sucursalSeleccionada();
        if (nuevaSucursal == sucursalActual) return;

        if (hayDatosEnFormulario()) {
            JPanel confirmacion = new JPanel(new BorderLayout(8, 8));
            confirmacion.add(new JLabel("¿Confirmas cambiar de sucursal? Los campos se limpiarán y se perderán los cambios sin guardar."), BorderLayout.CENTER);
            int respuesta = JOptionPane.showConfirmDialog(ventana, confirmacion,
                    "Confirmar cambio de sucursal", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (respuesta != JOptionPane.YES_OPTION) {
                cambiandoSucursal = true;
                sucursal.setSelectedIndex(sucursalActual - 1);
                cambiandoSucursal = false;
                return;
            }
            limpiarFormulario();
        }

        sucursalActual = nuevaSucursal;
        cargar();
    }

    private boolean hayDatosEnFormulario() {
        return lista.getSelectedValue() != null || !nombre.getText().isBlank()
                || !descripcion.getText().isBlank() || !precio.getText().isBlank()
                || !existencia.getText().isBlank();
    }

    private void cargar() {
        try {
            List<Producto> productos;
            if (sucursalSeleccionada() == 3) {
                List<Producto> productosPorSucursal = new ArrayList<>(dao.listar(1, buscar.getText()));
                productosPorSucursal.addAll(dao.listar(2, buscar.getText()));
                Map<String, List<Producto>> grupos = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
                for (Producto producto : productosPorSucursal) {
                    String clave = producto.nombre().trim().toLowerCase(Locale.ROOT);
                    grupos.computeIfAbsent(clave, k -> new ArrayList<>()).add(producto);
                }
                productos = grupos.values().stream().map(grupo -> {
                    Producto referencia = grupo.get(0);
                    int total = grupo.stream().mapToInt(Producto::existencia).sum();
                    return new Producto(-1, referencia.nombre(), referencia.descripcion(), referencia.precio(),
                            total, 3, grupo);
                }).sorted(Comparator.comparing(Producto::nombre, String.CASE_INSENSITIVE_ORDER)).toList();
            } else {
                productos = dao.listar(sucursalSeleccionada(), buscar.getText());
            }
            modelo.clear();
            productos.forEach(modelo::addElement);
            estado.setText(productos.size() + " producto(s) en " + sucursal.getSelectedItem() + ".");
        } catch (Exception e) {
            estado.setText("No fue posible conectar con la base de datos.");
            mostrarError("Revisa que MySQL esté activo, que la base de datos exista y que las credenciales sean correctas.\n" + e.getMessage());
        }
    }

    private void seleccionarProducto(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) return;
        Producto p = lista.getSelectedValue();
        if (p != null) {
            nombre.setText(p.nombre()); descripcion.setText(p.descripcion());
            precio.setText(p.precio().toPlainString()); existencia.setText(Integer.toString(p.existencia()));
        }
    }

    private void guardar() {
        try {
            Producto seleccionado = lista.getSelectedValue();
            if (seleccionado != null && seleccionado.sucursal() == 3) {
                mostrarError("La vista Todas muestra el total combinado. Selecciona Autlán o El Grullo para modificar los datos de ese producto.");
                return;
            }
            String n = nombre.getText().trim();
            BigDecimal p = new BigDecimal(precio.getText().trim());
            int ex = Integer.parseInt(existencia.getText().trim());
            if (n.isEmpty() || p.signum() < 0 || ex < 0) throw new IllegalArgumentException("Escribe un nombre y valores no negativos para precio y existencia.");
            if (seleccionado == null && sucursalSeleccionada() == 3) {
                mostrarError("Para agregar un producto, selecciona primero una sucursal específica.");
                return;
            }
            int id = seleccionado == null ? 0 : seleccionado.id();
            int sucursalProducto = seleccionado == null ? sucursalSeleccionada() : seleccionado.sucursal();
            dao.guardar(sucursalProducto, new Producto(id, n, descripcion.getText(), p, ex, sucursalProducto));
            limpiarFormulario(); cargar(); estado.setText("Producto guardado correctamente.");
        } catch (NumberFormatException e) {
            mostrarError("Precio y existencia deben ser números válidos.");
        } catch (Exception e) { mostrarError(e.getMessage()); }
    }

    private void vender() {
        Producto seleccionado = lista.getSelectedValue();
        if (seleccionado == null) { mostrarError("Selecciona el producto que deseas vender."); return; }
        Producto productoVenta = seleccionado;
        if (seleccionado.sucursal() == 3) {
            List<Producto> disponibles = seleccionado.detalleSucursales().stream()
                    .filter(p -> p.existencia() > 0).toList();
            if (disponibles.isEmpty()) { mostrarError("No hay existencia disponible en ninguna sucursal."); return; }
            Object opcion = JOptionPane.showInputDialog(null,
                    "¿De qué sucursal deseas descontar el producto?", "Seleccionar sucursal de venta",
                    JOptionPane.QUESTION_MESSAGE, null, disponibles.toArray(), disponibles.get(0));
            if (!(opcion instanceof Producto)) return;
            productoVenta = (Producto) opcion;
        }
        String valor = JOptionPane.showInputDialog(null, "Cantidad a vender de " + productoVenta.nombre()
                + " en " + (productoVenta.sucursal() == 1 ? "Autlán" : "El Grullo") + ":",
                "Registrar venta", JOptionPane.QUESTION_MESSAGE);
        if (valor == null) return;
        try {
            int cantidad = Integer.parseInt(valor.trim());
            if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
            dao.vender(productoVenta.sucursal(), productoVenta.id(), cantidad);
            limpiarFormulario(); cargar(); estado.setText("Venta registrada; inventario actualizado.");
        } catch (NumberFormatException e) { mostrarError("La cantidad debe ser un número entero."); }
        catch (Exception e) { mostrarError(e.getMessage()); }
    }

    private void limpiarFormulario() {
        lista.clearSelection(); nombre.setText(""); descripcion.setText(""); precio.setText(""); existencia.setText("");
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(null, mensaje == null ? "Ocurrió un error." : mensaje, "Sistema de inventario", JOptionPane.ERROR_MESSAGE);
    }
}
