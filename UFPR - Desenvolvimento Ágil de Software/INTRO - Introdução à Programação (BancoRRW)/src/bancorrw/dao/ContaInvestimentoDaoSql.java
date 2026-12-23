/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bancorrw.dao;

import bancorrw.cliente.Cliente;
import bancorrw.conta.ContaInvestimento;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author rafae
 */
public class ContaInvestimentoDaoSql implements ContaInvestimentoDao{
    private ContaInvestimentoDaoSql(){
    }
    private static ContaInvestimentoDaoSql dao;
    public static ContaInvestimentoDaoSql getContaInvestimentoDaoSql(){
        if(dao==null)
            return dao = new ContaInvestimentoDaoSql();
        else
            return dao;
    } 
    private String insertContaInvstimento = 
        "INSERT INTO " +
            "contas_investimento " +
            "(id_conta," +
            "taxa_remuneracao_investimento," +
            "montante_minimo," +
            "deposito_minimo) " +
        "VALUES" +
            "(?,?,?,?)";
    private String insertConta = 
        "INSERT INTO " +
            "contas " +
            "(id_cliente," +
            "saldo) " +
        "VALUES" +
            "(?,?)";
    private String selectAll = 
        "SELECT "+
            "contas_investimento.id_conta, "+
            "saldo, "+
            "taxa_remuneracao_investimento, "+
            "montante_minimo, "+
            "deposito_minimo, "+
            "clientes.id_cliente,"+
            "nome, "+
            "cpf, "+
            "data_nascimento, "+
            "cartao_credito "+
        "FROM "+
            "contas "+
        "INNER JOIN "+
            "contas_investimento "+
        "ON "+
            "contas.id_conta=contas_investimento.id_conta "+
        "INNER JOIN "+
            "clientes "+
        "ON "+
            "contas.id_cliente=clientes.id_cliente ";
    private String selectById = 
        "SELECT "+
            "contas_investimento.id_conta, "+
            "saldo, "+
            "taxa_remuneracao_investimento, "+
            "montante_minimo, "+
            "deposito_minimo, "+
            "clientes.id_cliente,"+
            "nome, "+
            "cpf, "+
            "data_nascimento, "+
            "cartao_credito "+
        "FROM "+
            "contas "+
        "INNER JOIN "+
            "contas_investimento "+
        "ON "+
            "contas.id_conta=contas_investimento.id_conta "+
        "INNER JOIN "+
            "clientes "+
        "ON "+
            "contas.id_cliente=clientes.id_cliente "+
        "WHERE "+
            "contas.id_conta=?";
    private String selectByCliente = 
        "SELECT "+
            "contas_investimento.id_conta, "+
            "saldo, "+
            "taxa_remuneracao_investimento, "+
            "montante_minimo, "+
            "deposito_minimo, "+
            "clientes.id_cliente,"+
            "nome, "+
            "cpf, "+
            "data_nascimento, "+
            "cartao_credito "+
        "FROM "+
            "contas "+
        "INNER JOIN "+
            "contas_investimento "+
        "ON "+
            "contas.id_conta=contas_investimento.id_conta "+
        "INNER JOIN "+
            "clientes "+
        "ON "+
            "contas.id_cliente=clientes.id_cliente "+
        "WHERE "+
            "contas.id_cliente=?";

    private String updateContaInvestimento = 
        "UPDATE " +
            "contas_investimento " +
        "SET " + 
            "taxa_remuneracao_investimento=? ," +
            "montante_minimo=? ," +            
            "deposito_minimo=? " +
        "WHERE id_conta = ?";    
    private String updateConta = 
        "UPDATE " +
            "contas " +
        "SET " + 
            "saldo=? " +
        "WHERE id_conta = ?";   
    private String deleteById = 
                        "DELETE FROM "+
                            "contas " +
                        "WHERE " +
                            "id_conta=?";
    private String deleteAll = 
                        "DELETE " +
                            "contas,contas_investimento "+
                        "FROM "+
                            "contas "+
                        "INNER JOIN "+
                            "contas_investimento "+
                        "ON "+
                            "contas.id_conta=contas_investimento.id_conta ";     
    private final String ressetAIContas = "ALTER TABLE contas AUTO_INCREMENT =1";

    @Override
    public void add(ContaInvestimento conta) throws Exception {
        Cliente cliente = conta.getCliente();
        if (cliente == null || cliente.getId() <= 0) {
            throw new Exception("O cliente da conta investimento precisa estar salvo no BD antes da conta.");
        }
        try (Connection con = ConnectionFactory.getConnection()) {
            con.setAutoCommit(false);
            try {
                long idConta;
                // 1) registro na tabela pai (contas)
                try (PreparedStatement stmt = con.prepareStatement(insertConta, Statement.RETURN_GENERATED_KEYS)) {
                    stmt.setLong(1, cliente.getId());
                    stmt.setDouble(2, conta.getSaldo());
                    stmt.executeUpdate();
                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        rs.next();
                        idConta = rs.getLong(1);
                    }
                }
                // 2) registro na tabela filha (contas_investimento) com o mesmo id
                try (PreparedStatement stmt = con.prepareStatement(insertContaInvstimento)) {
                    stmt.setLong(1, idConta);
                    stmt.setDouble(2, conta.getTaxaRemuneracaoInvestimento());
                    stmt.setDouble(3, conta.getMontanteMinimo());
                    stmt.setDouble(4, conta.getDepositoMinimo());
                    stmt.executeUpdate();
                }
                con.commit();
                conta.setId(idConta);
            } catch (Exception ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    @Override
    public List<ContaInvestimento> getAll() throws Exception {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(selectAll);
             ResultSet rs = stmt.executeQuery()) {
            return montaLista(rs);
        }
    }

    @Override
    public ContaInvestimento getById(long id) throws Exception {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(selectById)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return montaContaInvestimento(rs, ClienteDaoSql.montaCliente(rs));
                }
            }
        }
        return null;
    }

    @Override
    public void update(ContaInvestimento conta) throws Exception {
        try (Connection con = ConnectionFactory.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement stmt = con.prepareStatement(updateConta)) {
                    stmt.setDouble(1, conta.getSaldo());
                    stmt.setLong(2, conta.getId());
                    stmt.executeUpdate();
                }
                try (PreparedStatement stmt = con.prepareStatement(updateContaInvestimento)) {
                    stmt.setDouble(1, conta.getTaxaRemuneracaoInvestimento());
                    stmt.setDouble(2, conta.getMontanteMinimo());
                    stmt.setDouble(3, conta.getDepositoMinimo());
                    stmt.setLong(4, conta.getId());
                    stmt.executeUpdate();
                }
                con.commit();
            } catch (Exception ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    @Override
    public void delete(ContaInvestimento conta) throws Exception {
        // contas_investimento é removida em cascata
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(deleteById)) {
            stmt.setLong(1, conta.getId());
            stmt.executeUpdate();
        }
        conta.setId(-1);
    }

    @Override
    public void deleteAll() throws Exception {
        try (Connection con = ConnectionFactory.getConnection();
             Statement stmt = con.createStatement()) {
            // só apaga as contas que são investimento; contas correntes ficam
            stmt.executeUpdate(deleteAll);
            stmt.executeUpdate(ressetAIContas);
        }
    }

    @Override
    public List<ContaInvestimento> getContasInvestimentoByCliente(Cliente cliente) throws Exception  {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(selectByCliente)) {
            stmt.setLong(1, cliente.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                return montaLista(rs);
            }
        }
    }

    /**
     * Percorre o ResultSet montando as contas. Contas do mesmo cliente
     * compartilham o mesmo objeto Cliente, que fica com a lista completa
     * de contas investimento dele.
     */
    private List<ContaInvestimento> montaLista(ResultSet rs) throws Exception {
        List<ContaInvestimento> contas = new ArrayList<>();
        Map<Long, Cliente> clientes = new HashMap<>();
        while (rs.next()) {
            long idCliente = rs.getLong("id_cliente");
            Cliente cliente = clientes.get(idCliente);
            if (cliente == null) {
                cliente = ClienteDaoSql.montaCliente(rs);
                clientes.put(idCliente, cliente);
            }
            contas.add(montaContaInvestimento(rs, cliente));
        }
        return contas;
    }

    /**
     * O construtor da ContaInvestimento já adiciona a conta ao cliente.
     */
    private ContaInvestimento montaContaInvestimento(ResultSet rs, Cliente cliente) throws Exception {
        return new ContaInvestimento(
                rs.getDouble("taxa_remuneracao_investimento"),
                rs.getDouble("montante_minimo"),
                rs.getDouble("deposito_minimo"),
                rs.getDouble("saldo"),
                rs.getLong("id_conta"),
                cliente);
    }

}
