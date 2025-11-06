package onlinestore.dao.mysql;

import onlinestore.dao.PedidoDAO;
import onlinestore.model.Pedido;
import onlinestore.persistence.DB;

import java.sql.*;
import java.util.*;

public class MySqlPedidoDAO implements PedidoDAO {

    private Pedido map(ResultSet rs) throws SQLException {
        Pedido p = new Pedido();
        p.setNumeroPedido(rs.getInt("numero_pedido"));
        p.setCantidad(rs.getInt("cantidad"));
        p.setFechaHora(rs.getTimestamp("fecha_hora").toLocalDateTime());
        p.setEstado(onlinestore.model.EstadoPedido.valueOf(rs.getString("estado")));
        // para mapear cliente/articulo completos, podrías cargar luego por sus claves
        return p;
    }

    @Override
    public Optional<Pedido> findByNumero(int numero) {
        String sql = "SELECT * FROM pedido WHERE numero_pedido=?";
        try (Connection cn = DB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error findByNumero", e);
        }
    }

    @Override
    public List<Pedido> findAll() {
        String sql = "SELECT * FROM pedido ORDER BY fecha_hora DESC";
        try (Connection cn = DB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Pedido> out = new ArrayList<>();
            while (rs.next()) out.add(map(rs));
            return out;
        } catch (SQLException e) {
            throw new RuntimeException("Error findAll", e);
        }
    }

    @Override
    public List<Pedido> findByEstado(String estado) {
        String sql = "SELECT * FROM pedido WHERE estado=? ORDER BY fecha_hora DESC";
        try (Connection cn = DB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, estado);
            try (ResultSet rs = ps.executeQuery()) {
                List<Pedido> out = new ArrayList<>();
                while (rs.next()) out.add(map(rs));
                return out;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error findByEstado", e);
        }
    }

    @Override
    public List<Pedido> findByCliente(String emailCliente) {
        String sql = "SELECT * FROM pedido WHERE email_cliente=? ORDER BY fecha_hora DESC";
        try (Connection cn = DB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, emailCliente);
            try (ResultSet rs = ps.executeQuery()) {
                List<Pedido> out = new ArrayList<>();
                while (rs.next()) out.add(map(rs));
                return out;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error findByCliente", e);
        }
    }

    @Override
    public int insertUsingSP(Pedido p) {
        String call = "{ CALL sp_insert_pedido(?,?,?,?) }";
        try (Connection cn = DB.getConnection();
             CallableStatement cs = cn.prepareCall(call)) {
            cs.setString(1, p.getCliente().getEmail());
            cs.setString(2, p.getArticulo().getCodigo());
            cs.setInt(3, p.getCantidad());
            cs.setTimestamp(4, Timestamp.valueOf(p.getFechaHora()));

            boolean hasResult = cs.execute();
            if (hasResult) {
                try (ResultSet rs = cs.getResultSet()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
            // fallback si SP no devuelve
            try (Statement st = cn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT LAST_INSERT_ID()")) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error insertUsingSP", e);
        }
    }

    @Override
    public void deleteIfPossibleUsingSP(int numero) {
        String call = "{ CALL sp_delete_pedido_si_posible(?) }";
        try (Connection cn = DB.getConnection();
             CallableStatement cs = cn.prepareCall(call)) {
            cs.setInt(1, numero);
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Error deleteIfPossibleUsingSP", e);
        }
    }

    @Override
    public void marcarEnviadoUsingSP(int numero) {
        String call = "{ CALL sp_marcar_pedido_enviado(?) }";
        try (Connection cn = DB.getConnection();
             CallableStatement cs = cn.prepareCall(call)) {
            cs.setInt(1, numero);
            cs.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Error marcarEnviadoUsingSP", e);
        }
    }
}