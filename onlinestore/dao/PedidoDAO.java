package onlinestore.dao;
import onlinestore.model.Pedido;
import java.util.*;

public interface PedidoDAO {
    Optional<Pedidos> findByNumero(int numero);
    List<Pedidos> findAll();
    List<Pedidos> findByEstado(String estado);              // "PENDIENTE_ENVIO"/"ENVIADO"
    List<Pedidos> findByCliente(String emailCliente);
    int insertUsingSP(Pedidos p);                            // devuelve numero_pedido
    void deleteIfPossibleUsingSP(int numero);              // usa SP (regla tiempo)
    void marcarEnviadoUsingSP(int numero);
}