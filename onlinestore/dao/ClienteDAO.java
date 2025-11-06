package onlinestore.dao;
import onlinestore.model.Cliente;
import java.util.*;

public interface ClienteDAO {
    Optional<Clientes> findByEmail(String email);
    List<Clientes> findAll();
    void insert(Clientes c);
    void update(Clientes c);
    void deleteByEmail(String email);
}

