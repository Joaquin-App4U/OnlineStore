package Main.java.onlinestore.model;
public class ClientesEstandar extends Clientes {

    // Constructores
    public ClientesEstandar(String nombre, String domicilio, String nif, String email) {
        super(nombre, domicilio, nif, email);
    }

    // toString
    @Override
    public String toString() {
        return super.toString() + " - Estándar";
    }
}
