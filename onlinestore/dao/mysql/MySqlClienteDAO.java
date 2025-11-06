package onlinestore.dao.mysql;

import onlinestore.dao.ClienteDAO;
import onlinestore.model.*;
import onlinestore.persistence.DB;

import java.sql.*;
import java.util.*;

public class MySqlClienteDAO implements ClienteDAO {

    private Cliente map(ResultSet rs) throws SQLException {
        String email = rs.getString("email");
        String nombre = rs.getString("nombre");
        String domicilio = rs.getString("domicilio");
        String nif = rs.getString("nif");
        String tipo = rs.getString("tipo");
        Cliente c;
        if ("PREMIUM".equals(tipo)) {
            ClientePremium p = new ClientePremium(nombre, domicilio, nif, email);
            p.setCuotaAnual(rs.getDouble("cuota_anual"));
            p.setDescuentoEnvioValor(rs.getDouble("descuento_envio"));
            c = p;
        } else {
            c = new ClienteEstandar(nombre, domicilio, nif, email);
        }
        return c;
    }

    @Override
    public Optional<Cliente> findByEmail(String email) {
        String sql = "SELECT * FROM cliente WHERE email = ?";
        try (Connection cn = DB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error findByEmail", e);
        }
    }

    @Override
    public List<Cliente> findAll() {
        String sql = "SELECT * FROM cliente ORDER BY nombre";
        try (Connection cn = DB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Cliente> out = new ArrayList<>();
            while (rs.next()) out.add(map(rs));
            return out;
        } catch (SQLException e) {
            throw new RuntimeException("Error findAll", e);
        }
    }

    @Override
    public void insert(Cliente c) {
        String sql = "INSERT INTO cliente(email,nombre,domicilio,nif,tipo,cuota_anual,descuento_envio) VALUES (?,?,?,?,?,?,?)";
        try (Connection cn = DB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getEmail());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getDomicilio());
            ps.setString(4, c.getNif());
            if (c.esPremium()) {
                ClientePremium p = (ClientePremium) c;
                ps.setString(5, "PREMIUM");
                ps.setBigDecimal(6, java.math.BigDecimal.valueOf(p.getCuotaAnual()));
                ps.setBigDecimal(7, java.math.BigDecimal.valueOf(p.getDescuentoEnvioValor()));
            } else {
                ps.setString(5, "ESTANDAR");
                ps.setNull(6, Types.DECIMAL);
                ps.setNull(7, Types.DECIMAL);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error insert cliente", e);
        }
    }

    @Override
    public void update(Cliente c) {
        String sql = "UPDATE cliente SET nombre=?,domicilio=?,nif=?,tipo=?,cuota_anual=?,descuento_envio=? WHERE email=?";
        try (Connection cn = DB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getDomicilio());
            ps.setString(3, c.getNif());
            if (c.esPremium()) {
                ClientePremium p = (ClientePremium) c;
                ps.setString(4, "PREMIUM");
                ps.setBigDecimal(5, java.math.BigDecimal.valueOf(p.getCuotaAnual()));
                ps.setBigDecimal(6, java.math.BigDecimal.valueOf(p.getDescuentoEnvioValor()));
            } else {
                ps.setString(4, "ESTANDAR");
                ps.setNull(5, Types.DECIMAL);
                ps.setNull(6, Types.DECIMAL);
            }
            ps.setString(7, c.getEmail());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error update cliente", e);
        }
    }

    @Override
    public void deleteByEmail(String email) {
        String sql = "DELETE FROM cliente WHERE email=?";
        try (Connection cn = DB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error delete cliente", e);
        }
    }
}