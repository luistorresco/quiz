import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CajaRegistradora extends JFrame {

    private final int[] denominaciones = {50000, 20000, 10000, 5000, 2000, 1000, 500, 200, 100, 50};

    private final int[] existencias = new int[denominaciones.length];

    private final String[] presentacion = new String[denominaciones.length];

    private JComboBox<String> comboDenominacion;
    private JTextField txtExistencia;
    private JTextField txtValorDevolver;
    private DefaultTableModel modeloTabla;
    private JTextArea txtResultado;

    public CajaRegistradora() {
        inicializarDatos();
        construirInterfaz();
    }

    private void inicializarDatos() {
        for (int i = 0; i < denominaciones.length; i++) {
            existencias[i] = 0;
            presentacion[i] = (denominaciones[i] >= 1000) ? "billete" : "moneda";
        }
    }

    private void construirInterfaz() {
        setTitle("Caja Registradora");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));

        JPanel panelSuperior = new JPanel(new GridBagLayout());
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel lblDenominacion = new JLabel("Denominación");
        lblDenominacion.setHorizontalAlignment(SwingConstants.RIGHT);
        panelSuperior.add(lblDenominacion, gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        String[] itemsDenominacion = new String[denominaciones.length];
        for (int i = 0; i < denominaciones.length; i++) {
            itemsDenominacion[i] = String.valueOf(denominaciones[i]);
        }
        comboDenominacion = new JComboBox<>(itemsDenominacion);
        comboDenominacion.setPreferredSize(new Dimension(150, 25));
        panelSuperior.add(comboDenominacion, gbc);
        gbc.gridwidth = 1;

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
                return false;
            }
        };
        JTable tablaResultados = new JTable(modeloTabla);
        tablaResultados.setRowHeight(22);
        tablaResultados.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollTabla = new JScrollPane(tablaResultados);
        scrollTabla.setPreferredSize(new Dimension(450, 150));
        scrollTabla.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));

        add(scrollTabla, BorderLayout.CENTER);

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

        btnActualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarExistencia(lblExistenciaActual);
            }
        });

        btnDevolver.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                calcularDevuelta(lblExistenciaActual);
            }
        });

        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        comboDenominacion.setSelectedIndex(0);
    }

    private void actualizarExistencia(JLabel lblExistencia) {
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

    private void calcularDevuelta(JLabel lblExistencia) {
        String textoValor = txtValorDevolver.getText().trim();

        if (textoValor.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese el valor a devolver.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int valorRestante = Integer.parseInt(textoValor);

            if (valorRestante <= 0) {
                JOptionPane.showMessageDialog(this,
                        "El valor a devolver debe ser mayor a 0.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            modeloTabla.setRowCount(0);
            txtResultado.setText("");

            int[] devuelta = new int[denominaciones.length];

            StringBuilder mensaje = new StringBuilder("La devuelta se compone de:\n");

            boolean hayDevuelta = false;

            for (int i = 0; i < denominaciones.length; i++) {
                if (valorRestante <= 0) {
                    break;
                }

                int cantidadNecesaria = valorRestante / denominaciones[i];

                int cantidadUsada = Math.min(cantidadNecesaria, existencias[i]);

                if (cantidadUsada > 0) {
                    devuelta[i] = cantidadUsada;
                    valorRestante -= cantidadUsada * denominaciones[i];

                    existencias[i] -= cantidadUsada;

                    modeloTabla.addRow(new Object[]{
                            cantidadUsada,
                            presentacion[i],
                            denominaciones[i]
                    });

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

            if (valorRestante > 0) {
                mensaje.append("\n⚠ No se pudo completar la devuelta.\n");
                mensaje.append("Faltante: $ ").append(String.format("%,d", valorRestante)).append("\n");
                mensaje.append("(No hay suficiente existencia en las denominaciones).");

            }

            if (!hayDevuelta && valorRestante > 0) {
                mensaje.setLength(0);
                mensaje.append("No hay existencias suficientes para realizar la devuelta.");
            }

            txtResultado.setText(mensaje.toString());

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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new CajaRegistradora();
            }
        });
    }
}
