import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.text.DecimalFormat;
import java.util.Map;
import java.util.TreeMap;

public class GraficaBarrasMejorada extends JPanel {
    private Map<String, Double> datos = new TreeMap<>();
    private String tituloRango = "";
    private final DecimalFormat df = new DecimalFormat("#.0");
    
    private final Color[] COLORES = {
        new Color(52, 152, 219),
        new Color(46, 204, 113),
        new Color(231, 76, 60),
        new Color(155, 89, 182),
        new Color(241, 196, 15),
        new Color(230, 126, 34),
        new Color(26, 188, 156),
        new Color(52, 73, 94)
    };
    
    public void setDatos(Map<String, Double> datos, String rangoTexto) {
        this.datos = new TreeMap<>(datos);
        this.tituloRango = rangoTexto;
        repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (datos.isEmpty()) {
            drawEmptyMessage(g);
            return;
        }
        
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        int ancho = getWidth();
        int alto = getHeight();
        
        int margenIzq = 70;
        int margenInf = 80;
        int margenTop = 60;
        int margenDer = 30;
        
        int areaAncho = ancho - margenIzq - margenDer;
        int areaAlto = alto - margenInf - margenTop;
        
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, ancho, alto);
        
        g2.setColor(new Color(0, 0, 0, 20));
        g2.fillRect(margenIzq + 3, margenTop + 3, areaAncho, areaAlto);
        
        GradientPaint gradient = new GradientPaint(
            margenIzq, margenTop, new Color(248, 249, 250),
            margenIzq, margenTop + areaAlto, new Color(233, 236, 239)
        );
        g2.setPaint(gradient);
        g2.fillRect(margenIzq, margenTop, areaAncho, areaAlto);
        
        g2.setColor(new Color(200, 200, 200));
        g2.drawRect(margenIzq, margenTop, areaAncho, areaAlto);
        
        double maxTemp = datos.values().stream().mapToDouble(v -> v).max().orElse(40);
        double escala = areaAlto / (maxTemp + 2);
        
        g2.setColor(new Color(180, 180, 180));
        g2.setStroke(new BasicStroke(0.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5}, 0));
        
        int lineas = 6;
        for (int i = 0; i <= lineas; i++) {
            int y = alto - margenInf - (int)(areaAlto * i / lineas);
            if (y > margenTop && y < alto - margenInf) {
                g2.drawLine(margenIzq, y, margenIzq + areaAncho, y);
                
                double valor = maxTemp * i / lineas;
                g2.setColor(new Color(80, 80, 80));
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                String label = df.format(valor) + "°C";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(label, margenIzq - fm.stringWidth(label) - 5, y + 4);
            }
        }
        
        int n = datos.size();
        int anchoTotal = areaAncho / n;
        int anchoBarra = Math.min((int)(anchoTotal * 0.65), 80);
        int espacioBarra = (anchoTotal - anchoBarra) / 2;
        
        int i = 0;
        for (Map.Entry<String, Double> entrada : datos.entrySet()) {
            String ciudad = entrada.getKey();
            double temp = entrada.getValue();
            int altoBarra = (int)(temp * escala);
            int x = margenIzq + i * anchoTotal + espacioBarra;
            int y = alto - margenInf - altoBarra;
            
            Color colorBase = COLORES[i % COLORES.length];
            GradientPaint barGradient = new GradientPaint(
                x, y, colorBase,
                x + anchoBarra, y + altoBarra, colorBase.darker()
            );
            g2.setPaint(barGradient);
            
            RoundRectangle2D barra = new RoundRectangle2D.Double(x, y, anchoBarra, altoBarra, 8, 8);
            g2.fill(barra);
            
            g2.setColor(colorBase.darker());
            g2.draw(barra);
            
            g2.setColor(new Color(255, 255, 255, 80));
            g2.fill(new RoundRectangle2D.Double(x, y, anchoBarra, Math.min(5, altoBarra), 4, 4));
            
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            String valorStr = df.format(temp) + "°";
            FontMetrics fm = g2.getFontMetrics();
            int textoX = x + (anchoBarra - fm.stringWidth(valorStr)) / 2;
            int textoY = y - 8;
            
            g2.setColor(new Color(255, 255, 255, 200));
            g2.drawString(valorStr, textoX + 1, textoY + 1);
            g2.setColor(new Color(50, 50, 50));
            g2.drawString(valorStr, textoX, textoY);
            
            setToolTipText("<html><b>" + ciudad + "</b><br/>Temperatura promedio: <b>" + 
                          df.format(temp) + "°C</b><br/>Rango: " + tituloRango + "</html>");
            
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            Graphics2D g2r = (Graphics2D) g2.create();
            g2r.translate(x + anchoBarra / 2, alto - margenInf + 18);
            g2r.rotate(Math.toRadians(-35));
            g2r.setColor(new Color(60, 60, 60));
            g2r.drawString(ciudad, 0, 0);
            g2r.dispose();
            
            i++;
        }
        
        g2.setStroke(new BasicStroke(1.5f));
        g2.setColor(new Color(80, 80, 80));
        g2.drawLine(margenIzq, margenTop, margenIzq, alto - margenInf);
        g2.drawLine(margenIzq, alto - margenInf, margenIzq + areaAncho, alto - margenInf);
        
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2.setColor(new Color(60, 60, 60));
        String yLabel = "Temperatura (°C)";
        FontMetrics fm = g2.getFontMetrics();
        int yLabelX = 15;
        int yLabelY = margenTop + (areaAlto / 2) + (fm.stringWidth(yLabel) / 2);
        g2.rotate(Math.toRadians(-90));
        g2.drawString(yLabel, -yLabelY, yLabelX);
        g2.rotate(Math.toRadians(90));
        
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2.setColor(new Color(40, 40, 40));
        String tituloCompleto = "Promedio de Temperatura por Ciudad";
        if (!tituloRango.isEmpty()) {
            tituloCompleto += " - " + tituloRango;
        }
        fm = g2.getFontMetrics();
        int tituloX = (ancho - fm.stringWidth(tituloCompleto)) / 2;
        g2.drawString(tituloCompleto, tituloX, 25);
    }
    
    private void drawEmptyMessage(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(150, 150, 150));
        g2.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        String msg = "Seleccione un rango de fechas y haga clic en 'Graficar'";
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(msg)) / 2;
        int y = getHeight() / 2;
        g2.drawString(msg, x, y);
    }
}