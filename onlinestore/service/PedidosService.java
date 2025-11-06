package onlinestore.service;

import onlinestore.dao.*;
import onlinestore.model.*;
import onlinestore.persistence.DB;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class PedidosService {
    private final DaoFactory factory;

    public PedidosService(DaoFactory factory) { this.factory = factory; }

    public int crearPedidoTransaccional(Cliente cliente, Articulo articulo, int cantidad) {
        try (Connection cn = DB.getConnection()) {
            cn.setAutoCommit(false);
            try {
                // si no existe el cliente, lo creo
                if (factory.clienteDAO().findByEmail(cliente.getEmail()).isEmpty()) {
                    // INSERT cliente con su propio DAO (puedes crear versión con Connection compartida si quieres)
                    factory.clienteDAO().insert(cliente);
                }
                // validar articulo existe
                factory.articuloDAO().findByCodigo(articulo.getCodigo())
                        .orElseThrow(() -> new RuntimeException("Artículo no existe"));

                // crear pedido con SP para reglas de negocio
                Pedido p = new Pedido(0, LocalDateTime.now(), cantidad,
                        EstadoPedido.PENDIENTE_ENVIO, cliente, articulo);
                int numero = factory.pedidoDAO().insertUsingSP(p);

                cn.commit();
                return numero;
            } catch (Exception ex) {
                cn.rollback();
                throw ex;
            } finally {
                cn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error transaccional", e);
        }
    }
}
