package onlinestore.dao.mysql;

import onlinestore.dao.*;

public class MySqlDaoFactory implements DaoFactory {
    @Override public ClienteDAO  clienteDAO()  { return new MySqlClienteDAO(); }
    @Override public ArticuloDAO articuloDAO() { return new MySqlArticuloDAO(); }
    @Override public PedidoDAO   pedidoDAO()   { return new MySqlPedidoDAO(); }
}
