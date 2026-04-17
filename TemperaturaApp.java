import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class TemperaturaApp extends JFrame {

    private List<RegistroTemperatura> datos = new ArrayList<>();
    private JTextField txtFechaInicio, txtFechaFin, txtFechaConsulta;
    private JLabel lblCalurosa, lblFria, lblArchivo;
    private GraficaBarrasMejorada graficaPanel;
    private JPanel panelTarjeta;

    public TemperaturaApp() {
        setTitle("🌡️ Análisis de Temperaturas - Weather Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 750);
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(new Color(240, 244, 248));

        // Panel superior con gradiente
        JPanel panelTop = createHeaderPanel();
        add(panelTop, BorderLayout.NORTH);

        // Panel central: gráfica
        graficaPanel = new GraficaBarrasMejorada();
        graficaPanel.setBorder(createShadowBorder());
        graficaPanel.setBackground(Color.WHITE);
        add(graficaPanel, BorderLayout.CENTER);

        // Panel derecho con tarjetas modernas
        JPanel panelControles = createControlPanel();
        add(panelControles, BorderLayout.EAST);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, new Color(52, 152, 219), getWidth(), 0, new Color(41, 128, 185));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        panel.setPreferredSize(new Dimension(getWidth(), 80));

        JLabel titulo = new JLabel("🌡️ Weather Dashboard - Análisis de Temperaturas");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titulo.setForeground(Color.WHITE);
        panel.add(titulo, BorderLayout.WEST);

        JButton btnCargar = createStyledButton("📂 Cargar CSV", new Color(46, 204, 113));
        lblArchivo = new JLabel("📄 Ningún archivo cargado");
        lblArchivo.setForeground(new Color(255, 255, 255, 220));
        lblArchivo.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JPanel panelDerecho = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        panelDerecho.setOpaque(false);
        panelDerecho.add(btnCargar);
        panelDerecho.add(lblArchivo);
        panel.add(panelDerecho, BorderLayout.EAST);

        btnCargar.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setCurrentDirectory(new File("."));
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File archivo = fc.getSelectedFile();
                cargarCSV(archivo);
                lblArchivo.setText("📄 " + archivo.getName() + " (" + datos.size() + " registros)");
                lblArchivo.setForeground(Color.WHITE);
            }
        });

        return panel;
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 15));
        panel.setPreferredSize(new Dimension(300, 0));
        panel.setBackground(new Color(248, 249, 250));

        // Tarjeta Rango de fechas
        JPanel rangoCard = createCardPanel("📅 Rango de Fechas", new Color(52, 152, 219));
        rangoCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        rangoCard.add(createLabelIcon("📅", "Fecha inicio:"), gbc);
        gbc.gridx = 1;
        txtFechaInicio = createStyledTextField("01/01/2024");
        rangoCard.add(txtFechaInicio, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        rangoCard.add(createLabelIcon("📅", "Fecha fin:"), gbc);
        gbc.gridx = 1;
        txtFechaFin = createStyledTextField("15/01/2024");
        rangoCard.add(txtFechaFin, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        JButton btnGraficar = createStyledButton("📊 Graficar Promedios", new Color(52, 152, 219));
        btnGraficar.addActionListener(e -> graficarRango());
        rangoCard.add(btnGraficar, gbc);

        panel.add(rangoCard);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Tarjeta Consulta por fecha
        JPanel consultaCard = createCardPanel("🔍 Consulta por Fecha", new Color(155, 89, 182));
        consultaCard.setLayout(new GridBagLayout());
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        consultaCard.add(createLabelIcon("📅", "Fecha (dd/MM/yyyy):"), gbc);
        gbc.gridx = 1;
        txtFechaConsulta = createStyledTextField("01/01/2024");
        consultaCard.add(txtFechaConsulta, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 2;
        JButton btnConsultar = createStyledButton("🔎 Consultar", new Color(155, 89, 182));
        btnConsultar.addActionListener(e -> consultarFecha());
        consultaCard.add(btnConsultar, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(15, 10, 10, 10);
        JPanel resultadosPanel = new JPanel(new GridLayout(2, 1, 5, 10));
        resultadosPanel.setOpaque(false);
        lblCalurosa = createResultLabel("🔥 Más calurosa: --", new Color(231, 76, 60));
        lblFria = createResultLabel("❄️ Menos calurosa: --", new Color(52, 152, 219));
        resultadosPanel.add(lblCalurosa);
        resultadosPanel.add(lblFria);
        consultaCard.add(resultadosPanel, gbc);

        panel.add(consultaCard);

        return panel;
    }

    private JPanel createCardPanel(String titulo, Color colorHeader) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(15),
            BorderFactory.createEmptyBorder(5, 5, 10, 5)
        ));

        JPanel header = new JPanel();
        header.setBackground(colorHeader);
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        JLabel titleLabel = new JLabel(titulo);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(Color.WHITE);
        header.add(titleLabel);
        card.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(Color.WHITE);
        card.add(content, BorderLayout.CENTER);

        return card;
    }

    private JLabel createLabelIcon(String icon, String text) {
        JLabel label = new JLabel(icon + " " + text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(new Color(80, 80, 80));
        return label;
    }

    private JTextField createStyledTextField(String defaultValue) {
        JTextField field = new JTextField(defaultValue);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return field;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
        return button;
    }

    private JLabel createResultLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(color);
        label.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        return label;
    }

    private Border createShadowBorder() {
        return BorderFactory.createCompoundBorder(
            new RoundedBorder(12),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );
    }

    // Clase para bordes redondeados
    class RoundedBorder implements Border {
        private int radius;
        RoundedBorder(int radius) { this.radius = radius; }
        public Insets getBorderInsets(Component c) { return new Insets(radius+2, radius+2, radius+2, radius+2); }
        public boolean isBorderOpaque() { return true; }
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(200, 200, 200));
            g2.drawRoundRect(x, y, width-1, height-1, radius, radius);
        }
    }

    private void cargarCSV(File archivo) {
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            datos = br.lines()
                    .skip(1)
                    .filter(linea -> !linea.trim().isEmpty())
                    .map(linea -> {
                        String[] partes = linea.split(",");
                        return new RegistroTemperatura(
                                partes[0].trim(),
                                partes[1].trim(),
                                Double.parseDouble(partes[2].trim())
                        );
                    })
                    .collect(Collectors.toList());
            
            JOptionPane.showMessageDialog(this, "✅ ¡Datos cargados exitosamente!\n" + datos.size() + " registros encontrados.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Error al leer el archivo:\n" + ex.getMessage());
        }
    }

    private void graficarRango() {
        if (datos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Primero carga un archivo CSV.");
            return;
        }
        try {
            LocalDate inicio = LocalDate.parse(txtFechaInicio.getText().trim(), RegistroTemperatura.FORMATO);
            LocalDate fin = LocalDate.parse(txtFechaFin.getText().trim(), RegistroTemperatura.FORMATO);

            Map<String, Double> promedios = datos.stream()
                    .filter(r -> !r.getFecha().isBefore(inicio) && !r.getFecha().isAfter(fin))
                    .collect(Collectors.groupingBy(
                            RegistroTemperatura::getCiudad,
                            Collectors.averagingDouble(RegistroTemperatura::getTemperatura)
                    ));

            if (promedios.isEmpty()) {
                JOptionPane.showMessageDialog(this, "⚠️ No hay datos en ese rango de fechas.");
                return;
            }

            String rangoTexto = inicio.format(RegistroTemperatura.FORMATO) + " al " + fin.format(RegistroTemperatura.FORMATO);
            graficaPanel.setDatos(promedios, rangoTexto);

        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "❌ Formato de fecha inválido. Use dd/MM/yyyy");
        }
    }

    private void consultarFecha() {
        if (datos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Primero carga un archivo CSV.");
            return;
        }
        try {
            LocalDate fecha = LocalDate.parse(txtFechaConsulta.getText().trim(), RegistroTemperatura.FORMATO);

            Map<String, Double> temps = datos.stream()
                    .filter(r -> r.getFecha().equals(fecha))
                    .collect(Collectors.toMap(
                            RegistroTemperatura::getCiudad,
                            RegistroTemperatura::getTemperatura
                    ));

            if (temps.isEmpty()) {
                JOptionPane.showMessageDialog(this, "⚠️ No hay datos para esa fecha.");
                return;
            }

            String masCalurosa = temps.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey).orElse("-");

            String menosCalurosa = temps.entrySet().stream()
                    .min(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey).orElse("-");

            double tempMax = temps.getOrDefault(masCalurosa, 0.0);
            double tempMin = temps.getOrDefault(menosCalurosa, 0.0);

            lblCalurosa.setText(String.format("🔥 Más calurosa: %s  |  %.1f°C", masCalurosa, tempMax));
            lblFria.setText(String.format("❄️ Menos calurosa: %s  |  %.1f°C", menosCalurosa, tempMin));

        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "❌ Formato de fecha inválido. Use dd/MM/yyyy");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new TemperaturaApp();
        });
    }
}