package onlinestore.dao;

public interface DaoFactory {
    ClienteDAO  clienteDAO();
    ArticuloDAO articuloDAO();
    PedidoDAO   pedidoDAO();

    // Método estático para elegir implementación (hoy MySQL)
    static DaoFactory getDefault() {
        return new onlinestore.dao.mysql.MySqlDaoFactory();
    }
}