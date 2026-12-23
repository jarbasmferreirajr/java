/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bancorrw.dao;

import bancorrw.cliente.Cliente;
import bancorrw.conta.ContaInvestimento;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author rafae
 */
public class ClienteDaoSql implements ClienteDao{
    private ClienteDaoSql(){
    }
    private static ClienteDaoSql dao;
    public static ClienteDaoSql getClienteDaoSql(){
        if(dao==null)
            return dao = new ClienteDaoSql();
        else
            return dao;
    }
    private String selectAll =
        "SELECT "+
            "id_cliente, " +
            "nome, " +
            "cpf, " +
            "data_nascimento, " +
            "cartao_credito " +
        "FROM " +
            "clientes ";
    private String selectById = selectAll + " " +
            "WHERE "+
                "id_cliente=?";
    private String insertCliente =
        "INSERT INTO " +
            "clientes " +
            "(nome," +
            "cpf," +
            "data_nascimento, " +
            "cartao_credito) " +
        "VALUES" +
            "(?,?,?,?)";
    private String updateCliente =
        "UPDATE " +
            "clientes " +
        "SET " +
            "nome=?, " +
            "cpf=?, " +
            "data_nascimento=?, " +
            "cartao_credito=? " +
        "WHERE id_cliente = ?";
    private String deleteById =
        "DELETE FROM "+
            "clientes "+
        "WHERE id_cliente=?";
    private String deleteAll =
        "DELETE FROM "+
            "clientes ";
    private final String ressetAIPessoas = "ALTER TABLE clientes AUTO_INCREMENT =1";
    private final String ressetAIContas = "ALTER TABLE contas AUTO_INCREMENT =1";
    @Override
    public void add(Cliente cliente) throws Exception {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(insertCliente, Statement.RETURN_GENERATED_KEYS)) {
            preencheCampos(stmt, cliente);
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    cliente.setId(rs.getLong(1));
                }
            }
        }
    }

    @Override
    public List<Cliente> getAll() throws Exception {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(selectAll);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                clientes.add(montaCliente(rs));
            }
        }
        return clientes;
    }

    @Override
    public Cliente getById(long id) throws Exception {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(selectById)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return montaCliente(rs);
                }
            }
        }
        return null;
    }

    @Override
    public void update(Cliente cliente) throws Exception {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(updateCliente)) {
            preencheCampos(stmt, cliente);
            stmt.setLong(5, cliente.getId());
            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(Cliente cliente) throws Exception {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(deleteById)) {
            stmt.setLong(1, cliente.getId());
            stmt.executeUpdate();
        }
        // As contas do cliente são removidas em cascata no BD (ON DELETE CASCADE),
        // então os objetos também deixam de estar persistidos.
        cliente.setId(-1);
        if (cliente.getContaCorrente() != null) {
            cliente.getContaCorrente().setId(-1);
        }
        for (ContaInvestimento conta : cliente.getContasInvestimento()) {
            conta.setId(-1);
        }
    }

    @Override
    public void deleteAll() throws Exception {
        try (Connection con = ConnectionFactory.getConnection();
             Statement stmt = con.createStatement()) {
            // apaga os clientes; contas, contas_corrente e contas_investimento
            // vão junto em cascata
            stmt.executeUpdate(deleteAll);
            stmt.executeUpdate(ressetAIPessoas);
            stmt.executeUpdate(ressetAIContas);
        }
    }

    private void preencheCampos(PreparedStatement stmt, Cliente cliente) throws Exception {
        stmt.setString(1, cliente.getNome());
        stmt.setString(2, cliente.getCpf());
        if (cliente.getDataNascimento() != null) {
            stmt.setDate(3, Date.valueOf(cliente.getDataNascimento()));
        } else {
            stmt.setNull(3, Types.DATE);
        }
        stmt.setString(4, cliente.getCartaoCredito());
    }

    /**
     * Monta um Cliente a partir da linha atual do ResultSet. Também é usado
     * pelas DAOs de conta, cujos SELECTs trazem as colunas do cliente.
     */
    static Cliente montaCliente(ResultSet rs) throws Exception {
        Date data = rs.getDate("data_nascimento");
        LocalDate dataNascimento = (data != null) ? data.toLocalDate() : null;
        return new Cliente(
                rs.getLong("id_cliente"),
                rs.getString("nome"),
                rs.getString("cpf"),
                dataNascimento,
                rs.getString("cartao_credito"));
    }

}
