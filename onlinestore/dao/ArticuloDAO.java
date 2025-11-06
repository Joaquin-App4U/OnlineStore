package onlinestore.dao;
import onlinestore.model.Articulo;
import java.util.*;

public interface ArticuloDAO {
    Optional<Articulos> findByCodigo(String codigo);
    List<Articulos> findAll();
    void insert(Articulos a);
    void update(Articulos a);
    void deleteByCodigo(String codigo);
}