package hr.span.injection.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * A05 - ISPRAVLJEN repozitorij (SQL Injection).
 *
 * Koristi parametrizirani upit (PreparedStatement preko JdbcTemplate-a): vrijednost se
 * nikad ne interpretira kao SQL kod. Podaci su odvojeni od strukture upita.
 */
@Repository
public class AccountRepository {

    private final JdbcTemplate jdbc;

    public AccountRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Map<String, Object>> MAPPER = (rs, i) -> Map.of(
            "id", rs.getLong("id"),
            "custId", rs.getString("cust_id"),
            "owner", rs.getString("owner"),
            "balance", rs.getBigDecimal("balance"));

    /** SIGURNO: ? placeholder + vrijednost kao parametar. */
    public List<Map<String, Object>> findByCustomerIdSafe(String custId) {
        String sql = "SELECT id, cust_id, owner, balance FROM accounts WHERE cust_id = ?";
        return jdbc.query(sql, MAPPER, custId);
    }
}
