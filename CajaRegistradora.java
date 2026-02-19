import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Aplicación de Caja Registradora en Java Swing.
 * Calcula la devuelta (cambio) usando denominaciones de billetes y monedas,
 * considerando la existencia disponible de cada denominación.
 *
 * Optimización de memoria:
 * - Variables globales (de instancia): solo las que persisten durante toda la vida del objeto
 *   (denominaciones, existencias, componentes de UI que se actualizan).
 * - Variables locales: usadas dentro de métodos donde su alcance es limitado,
 *   permitiendo al GC liberar memoria cuando el método termina.
 */
public class CajaRegistradora extends JFrame {

    // ── Variables globales (de instancia) ──────────────────────────────────────
    // Arreglo de denominaciones disponibles (constante lógica, no cambia)
    private final int[] denominaciones = {50000, 20000, 10000, 5000, 2000, 1000, 500, 200, 100, 50};

    // Arreglo de existencias por cada denominación (se modifica en ejecución)
    private final int[] existencias = new int[denominaciones.length];

    // Tipo de presentación: "billete" o "moneda" según la denominación
    private final String[] presentacion = new String[denominaciones.length];

    // ── Componentes de UI que necesitan acceso global ──────────────────────────
    private JComboBox<String> comboDenominacion;
    private JTextField txtExistencia;
    private JTextField txtValorDevolver;
    private DefaultTableModel modeloTabla;
    private JTextArea txtResultado;

    /**
     * Constructor: inicializa datos y construye la interfaz gráfica.
     */
    public CajaRegistradora() {
        inicializarDatos();
        construirInterfaz();
    }

    /**
     * Inicializa las existencias en 0 y asigna la presentación
     * ("billete" para >= 1000, "moneda" para < 1000).
     */
    private void inicializarDatos() {
        for (int i = 0; i < denominaciones.length; i++) {
            existencias[i] = 0;
            presentacion[i] = (denominaciones[i] >= 1000) ? "billete" : "moneda";
        }
    }

    /**
     * Construye toda la interfaz gráfica Swing.
     * Las variables de layout y paneles son locales porque solo se usan aquí.
     */
    private void construirInterfaz() {
        // ── Configuración del JFrame ───────────────────────────────────────────
        setTitle("Caja Registradora");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));

        // ── Panel superior: selección de denominación y actualización ──────────
        JPanel panelSuperior = new JPanel(new GridBagLayout());
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        // Variable local: restricciones de GridBag (solo se usa en este método)
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Fila 0: Denominación
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel lblDenominacion = new JLabel("Denominación");
        lblDenominacion.setHorizontalAlignment(SwingConstants.RIGHT);
        panelSuperior.add(lblDenominacion, gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        // Crear items para el combo (variable local, solo se usa aquí)
        String[] itemsDenominacion = new String[denominaciones.length];
        for (int i = 0; i < denominaciones.length; i++) {
            itemsDenominacion[i] = String.valueOf(denominaciones[i]);
        }
        comboDenominacion = new JComboBox<>(itemsDenominacion);
        comboDenominacion.setPreferredSize(new Dimension(150, 25));
        panelSuperior.add(comboDenominacion, gbc);
        gbc.gridwidth = 1;

        // Fila 1: Actualizar Existencia
        gbc.gridx = 0;
        gbc.gridy = 1;
        JButton btnActualizar = new JButton("Actualizar Existencia");
        panelSuperior.add(btnActualizar, gbc);

        gbc.gridx = 1;
        txtExistencia = new JTextField(10);
        panelSuperior.add(txtExistencia, gbc);

        // Fila 2: Valor a Devolver + Botón Devolver
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel lblValor = new JLabel("Valor a Devolver");
        lblValor.setHorizontalAlignment(SwingConstants.RIGHT);
        panelSuperior.add(lblValor, gbc);

        gbc.gridx = 1;
        txtValorDevolver = new JTextField(10);
        panelSuperior.add(txtValorDevolver, gbc);

        gbc.gridx = 2;
        JButton btnDevolver = new JButton("Devolver");
        panelSuperior.add(btnDevolver, gbc);

        // Fila 3: Etiqueta de existencia actual
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 3;
        JLabel lblExistenciaActual = new JLabel(" ");
        lblExistenciaActual.setForeground(new Color(0, 100, 0));
        panelSuperior.add(lblExistenciaActual, gbc);
        gbc.gridwidth = 1;

        add(panelSuperior, BorderLayout.NORTH);

        // ── Panel central: tabla de resultados ─────────────────────────────────
        String[] columnas = {"Cantidad", "Presentación", "Denominación"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Tabla no editable
            }
        };
        JTable tablaResultados = new JTable(modeloTabla);
        tablaResultados.setRowHeight(22);
        tablaResultados.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollTabla = new JScrollPane(tablaResultados);
        scrollTabla.setPreferredSize(new Dimension(450, 150));
        scrollTabla.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));

        add(scrollTabla, BorderLayout.CENTER);

        // ── Panel inferior: área de texto para mensaje detallado ───────────────
        txtResultado = new JTextArea(5, 40);
        txtResultado.setEditable(false);
        txtResultado.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtResultado.setBackground(new Color(240, 240, 240));

        JScrollPane scrollTexto = new JScrollPane(txtResultado);
        scrollTexto.setBorder(BorderFactory.createTitledBorder("Detalle de la devuelta"));

        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setBorder(BorderFactory.createEmptyBorder(5, 15, 15, 15));
        panelInferior.add(scrollTexto, BorderLayout.CENTER);

        add(panelInferior, BorderLayout.SOUTH);

        // ── Eventos ────────────────────────────────────────────────────────────

        // Mostrar existencia actual al cambiar denominación seleccionada
        comboDenominacion.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int indice = comboDenominacion.getSelectedIndex();
                if (indice >= 0) {
                    lblExistenciaActual.setText("Existencia actual de $"
                            + denominaciones[indice] + ": " + existencias[indice]);
                }
            }
        });

        // Botón Actualizar Existencia
        btnActualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarExistencia(lblExistenciaActual);
            }
        });

        // Botón Devolver
        btnDevolver.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                calcularDevuelta(lblExistenciaActual);
            }
        });

        // ── Ajustar y mostrar ventana ──────────────────────────────────────────
        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        // Disparar evento inicial para mostrar existencia de la primera denominación
        comboDenominacion.setSelectedIndex(0);
    }

    /**
     * Actualiza la existencia de la denominación seleccionada.
     * Usa variables locales para el índice y el valor parseado.
     *
     * @param lblExistencia etiqueta donde se muestra la existencia actual
     */
    private void actualizarExistencia(JLabel lblExistencia) {
        // Variables locales: solo viven durante la ejecución de este método
        int indice = comboDenominacion.getSelectedIndex();
        String textoExistencia = txtExistencia.getText().trim();

        if (textoExistencia.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese la cantidad de existencia.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int nuevaExistencia = Integer.parseInt(textoExistencia);
            if (nuevaExistencia < 0) {
                JOptionPane.showMessageDialog(this,
                        "La existencia no puede ser negativa.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            existencias[indice] = nuevaExistencia;
            lblExistencia.setText("Existencia actual de $"
                    + denominaciones[indice] + ": " + existencias[indice]);
            txtExistencia.setText("");
            JOptionPane.showMessageDialog(this,
                    "Existencia de $" + denominaciones[indice]
                            + " actualizada a " + nuevaExistencia,
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese un número entero válido.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Calcula la devuelta usando un algoritmo voraz (greedy) limitado por existencias.
     * Todas las variables del cálculo son locales para optimizar memoria.
     *
     * @param lblExistencia etiqueta donde se muestra la existencia actual
     */
    private void calcularDevuelta(JLabel lblExistencia) {
        // Variable local: texto ingresado por el usuario
        String textoValor = txtValorDevolver.getText().trim();

        if (textoValor.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese el valor a devolver.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Variable local: monto restante a devolver
            int valorRestante = Integer.parseInt(textoValor);

            if (valorRestante <= 0) {
                JOptionPane.showMessageDialog(this,
                        "El valor a devolver debe ser mayor a 0.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Limpiar tabla y área de texto
            modeloTabla.setRowCount(0);
            txtResultado.setText("");

            // Variable local: arreglo temporal para almacenar cuántas unidades
            // de cada denominación se usan en la devuelta
            int[] devuelta = new int[denominaciones.length];

            // Variable local: StringBuilder para construir el mensaje de salida
            StringBuilder mensaje = new StringBuilder("La devuelta se compone de:\n");

            // Variable local: bandera para saber si se encontró al menos una denominación
            boolean hayDevuelta = false;

            // ── Algoritmo voraz (greedy) ───────────────────────────────────────
            for (int i = 0; i < denominaciones.length; i++) {
                if (valorRestante <= 0) {
                    break;
                }

                // Variable local: cantidad máxima posible de esta denominación
                int cantidadNecesaria = valorRestante / denominaciones[i];

                // Limitar por la existencia disponible
                int cantidadUsada = Math.min(cantidadNecesaria, existencias[i]);

                if (cantidadUsada > 0) {
                    devuelta[i] = cantidadUsada;
                    valorRestante -= cantidadUsada * denominaciones[i];

                    // Descontar de la existencia
                    existencias[i] -= cantidadUsada;

                    // Agregar fila a la tabla
                    modeloTabla.addRow(new Object[]{
                            cantidadUsada,
                            presentacion[i],
                            denominaciones[i]
                    });

                    // Construir mensaje de texto
                    mensaje.append(cantidadUsada)
                            .append(" ")
                            .append(presentacion[i])
                            .append(cantidadUsada > 1 && presentacion[i].equals("billete") ? "s" : "")
                            .append(cantidadUsada > 1 && presentacion[i].equals("moneda") ? "s" : "")
                            .append(" de $ ")
                            .append(String.format("%,d", denominaciones[i]))
                            .append("\n");

                    hayDevuelta = true;
                }
            }

            // Verificar si quedó un residuo que no se pudo cubrir
            if (valorRestante > 0) {
                mensaje.append("\n⚠ No se pudo completar la devuelta.\n");
                mensaje.append("Faltante: $ ").append(String.format("%,d", valorRestante)).append("\n");
                mensaje.append("(No hay suficiente existencia en las denominaciones).");

                // Revertir las existencias usadas si no se pudo completar
                // (Decisión de diseño: se podría entregar parcial o revertir)
                // Aquí entregamos lo que se pueda y avisamos del faltante.
            }

            if (!hayDevuelta && valorRestante > 0) {
                mensaje.setLength(0);
                mensaje.append("No hay existencias suficientes para realizar la devuelta.");
            }

            txtResultado.setText(mensaje.toString());

            // Actualizar etiqueta de existencia de la denominación seleccionada
            int indiceActual = comboDenominacion.getSelectedIndex();
            if (indiceActual >= 0) {
                lblExistencia.setText("Existencia actual de $"
                        + denominaciones[indiceActual] + ": " + existencias[indiceActual]);
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese un número entero válido para el valor a devolver.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Punto de entrada de la aplicación.
     * Se usa SwingUtilities.invokeLater para asegurar que la UI
     * se cree en el Event Dispatch Thread (EDT).
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new CajaRegistradora();
            }
        });
    }
}
