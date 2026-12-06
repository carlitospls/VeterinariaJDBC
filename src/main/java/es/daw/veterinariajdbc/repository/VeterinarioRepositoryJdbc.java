package es.daw.veterinariajdbc.repository;

import es.daw.veterinariajdbc.exception.AccesoDatosException;
import es.daw.veterinariajdbc.model.Veterinario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class VeterinarioRepositoryJdbc implements VeterinarioRepository {

    private final DataSource dataSource;


    @Override
    public Optional<Veterinario> findById(Integer id) {
        String sql = "SELECT id, nombre FROM veterinario WHERE id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al buscar el veterinario " + id, e);
        }
    }

    @Override
    public List<Veterinario> findAll() {
        String sql = "SELECT id, nombre FROM veterinario ORDER BY nombre";
        List<Veterinario> veterinarios = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                veterinarios.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al listar los veterinarios", e);
        }
        return veterinarios;
    }

    @Override
    public void save(Veterinario veterinario) {
        String sql = "INSERT INTO veterinario (nombre) VALUES (?)";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, veterinario.getNombre());
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    veterinario.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al guardar el veterinario", e);
        }
    }

    @Override
    public void update(Veterinario veterinario) {
        String sql = "UPDATE veterinario SET nombre = ? WHERE id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, veterinario.getNombre());
            ps.setInt(2, veterinario.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al actualizar el veterinario " + veterinario.getId(), e);
        }
    }

    /**
     * Solo borra de la tabel veterinario.
     * Sus mascotas las borra la BD por el ON DELETE CASCADE de schema.sql.
     */
    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM veterinario WHERE id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al borrar el veterinario " + id, e);
        }
    }

    private Veterinario mapRow(ResultSet rs) throws SQLException {
        return new Veterinario(rs.getInt("id"), rs.getString("nombre"));
    }
}