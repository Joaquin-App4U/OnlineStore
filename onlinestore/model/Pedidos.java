package Main.java.onlinestore.model;
import java.time.LocalDateTime;
import java.time.Duration;

public class Pedidos{

    // Variables
    private final int numeroPedido;
    private final Clientes cliente;
    private final Articulos articulo;
    private final int cantidad;
    private final LocalDateTime fechaHora;

    // Constructores
    public Pedidos(int numeroPedido, Clientes cliente, Articulos articulo, int cantidad, LocalDateTime fechaHora) {
        this.numeroPedido = numeroPedido;
        this.cliente = cliente;
        this.articulo = articulo;
        this.cantidad = cantidad;
        this.fechaHora = LocalDateTime.now(); // Se registra la hora de creación del pedido
    }

    // Getters
    public int getNumeroPedido() {
        return numeroPedido;
    }

    public Clientes getCliente() {
        return cliente;
    }

    public Articulos getArticulo() {
        return articulo;
    }

    public int getCantidad() {
        return cantidad;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    // Métodos

    /**
     * Calcula el precio del pedido en función de la cantidad, los gastos de envío y el descuento aplicado a los cliente premium
     */
    public double calcularPrecioPedido() {
        double precioArticulos = articulo.getPrecioVenta() * cantidad;
        double gastosEnvioOriginal = articulo.getGastosEnvio();
        double gastosEnvioFinal = gastosEnvioOriginal;

        if (cliente instanceof ClientesPremium) {
            gastosEnvioFinal = gastosEnvioOriginal * (1 - ClientesPremium.getDescuentoEnvio());
        }

        return precioArticulos + gastosEnvioFinal;
    }

    /**
     * Comprueba si el pedido se puede cancelar
     * Solo es cancelable si no ha transcurrido el tiempo de preparación
     */
    public boolean puedeCancelar() {
        LocalDateTime ahora = LocalDateTime.now();
        long minutosTranscurridos = Duration.between(fechaHora, ahora).toMinutes();
        return minutosTranscurridos < articulo.getTiempoPreparacion();
    }

    // toString
    @Override
    public String toString() {
        return "Pedido #" + numeroPedido +
                " | Cliente: " + cliente.getEmail() +
                " | Artículo: " + articulo.getCodigo() +
                " | Cantidad: " + cantidad +
                " | Fecha: " + fechaHora +
                " | Total: " + calcularPrecioPedido() + " €";
    }
}

