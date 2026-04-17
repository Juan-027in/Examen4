import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class RegistroTemperatura {
    private String ciudad;
    private LocalDate fecha;
    private double temperatura;

    public static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public RegistroTemperatura(String ciudad, String fecha, double temperatura) {
        this.ciudad = ciudad;
        this.fecha = LocalDate.parse(fecha, FORMATO);
        this.temperatura = temperatura;
    }

    public String getCiudad() { return ciudad; }
    public LocalDate getFecha() { return fecha; }
    public double getTemperatura() { return temperatura; }
}