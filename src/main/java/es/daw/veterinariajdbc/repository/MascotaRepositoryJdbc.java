package es.daw.veterinariajdbc.repository;

import es.daw.veterinariajdbc.exception.AccesoDatosException;
import es.daw.veterinariajdbc.model.Veterinario;
import es.daw.veterinariajdbc.model.Mascota;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MascotaRepositoryJdbc implements MascotaRepository {

    /*
     * SELECT común a todas las consultas.
     * Los alias v_id y v_nombre evitan la ambigüedad con el id dla mascota.
     */
    private static final String SELECT_BASE = """
            SELECT m.id, m.chip, m.nombre, m.fecha_nacimiento, m.vacunas,
                   v.id AS v_id, v.nombre AS v_nombre
            FROM mascota m
            JOIN veterinario v ON m.veterinario_id = v.id
            """;

    private final DataSource dataSource;


    @Override
    public Optional<Mascota> findById(Integer id) {
        String sql = SELECT_BASE + "WHERE m.id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al buscar la mascota " + id, e);
        }
    }

    @Override
    public Optional<Mascota> findByChip(String chip) {
        String sql = SELECT_BASE + "WHERE m.chip = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, chip);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al buscar la mascota con chip " + chip, e);
        }
    }

    @Override
    public List<Mascota> findAll() {
        String sql = SELECT_BASE + "ORDER BY m.nombre";
        List<Mascota> mascotas = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                mascotas.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al listar las mascotas", e);
        }
        return mascotas;
    }


    @Override
    public void save(Mascota mascota) {
        String sql = """
                INSERT INTO mascota (chip, nombre, veterinario_id, fecha_nacimiento, vacunas)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, mascota.getChip());
            ps.setString(2, mascota.getNombre());
            ps.setInt(3, mascota.getVeterinario().getId());
            ps.setObject(4, mascota.getFechaNacimiento());   // LocalDate → DATE
            ps.setInt(5, mascota.getVacunas());
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    mascota.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al guardar la mascota", e);
        }
    }

    /** El chip no se modifica: no aparece en el SET. */
    @Override
    public void update(Mascota mascota) {
        String sql = """
                UPDATE mascota
                SET nombre = ?, veterinario_id = ?, fecha_nacimiento = ?,  vacunas = ?
                WHERE id = ?
                """;
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, mascota.getNombre());
            ps.setInt(2, mascota.getVeterinario().getId());
            ps.setObject(3, mascota.getFechaNacimiento());
            ps.setInt(4, mascota.getVacunas());
            ps.setInt(5, mascota.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al actualizar la mascota " + mascota.getChip(), e);
        }
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM mascota WHERE id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al borrar la mascota " + id, e);
        }
    }

    @Override
    public int countByVeterinarioId(Integer veterinarioId) {
        String sql = "SELECT COUNT(*) FROM mascota WHERE veterinario_id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, veterinarioId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();   // COUNT siempre devuelve una fila
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al contar las mascotas del veterinario " + veterinarioId, e);
        }
    }

    private Mascota mapRow(ResultSet rs) throws SQLException {
        Veterinario veterinario = new Veterinario(rs.getInt("v_id"), rs.getString("v_nombre"));

        return new Mascota(
                rs.getInt("id"),
                rs.getString("chip"),
                rs.getString("nombre"),
                veterinario,
                // getObject con el tipo: convierte DATE directamente a LocalDate
                rs.getObject("fecha_nacimiento", LocalDate.class),
                rs.getInt("vacunas"));
    }
}