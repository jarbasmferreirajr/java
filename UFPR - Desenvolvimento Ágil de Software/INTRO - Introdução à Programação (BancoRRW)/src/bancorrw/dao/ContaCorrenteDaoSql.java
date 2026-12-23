/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bancorrw.dao;

import bancorrw.cliente.Cliente;
import bancorrw.conta.ContaCorrente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author rafae
 */
public class ContaCorrenteDaoSql implements ContaCorrenteDao{
    private ContaCorrenteDaoSql(){
    }
    private static ContaCorrenteDaoSql dao;
    public static ContaCorrenteDaoSql getContaCorrenteDaoSql(){
        if(dao==null)
            return dao = new ContaCorrenteDaoSql();
        else
            return dao;
    } 
    private String insertContaCorrente = 
        "INSERT INTO " +
            "contas_corrente " +
            "(id_conta," +
            "limite," +
            "taxa_juros_limite) " +
        "VALUES" +
            "(?,?,?)";
    private String insertConta = 
        "INSERT INTO " +
            "contas " +
            "(id_cliente," +
            "saldo) " +
        "VALUES" +
            "(?,?)";
    
    private String updateClienteIdContaCorrente = 
        "UPDATE " +
            "clientes " +
        "SET " + 
            "id_conta_corrente=? " +
        "WHERE id_cliente = ?";
    private String updateContaCorrente = 
        "UPDATE " +
            "contas_corrente " +
        "SET " + 
            "limite=? ," +
            "taxa_juros_limite=? " +
        "WHERE id_conta = ?";    
    private String updateConta = 
        "UPDATE " +
            "contas " +
        "SET " + 
            "saldo=? " +
        "WHERE id_conta = ?";    
    private String selectByCliente = 
                        "SELECT "+
                            "contas_corrente.id_conta, "+
                            "saldo, "+
                            "limite, "+
                            "taxa_juros_limite, "+
                            "clientes.id_cliente,"+
                            "nome, "+
                            "cpf, "+
                            "data_nascimento, "+
                            "cartao_credito "+
                        "FROM "+
                            "contas "+
                        "INNER JOIN "+
                            "contas_corrente "+
                        "ON "+
                            "contas.id_conta=contas_corrente.id_conta "+
                        "INNER JOIN "+
                            "clientes "+
                        "ON "+
                            "contas.id_conta=clientes.id_conta_corrente "+
                        "WHERE "+
                            "contas.id_cliente=?";
        private String selectById = 
                        "SELECT "+
                            "contas_corrente.id_conta, "+
                            "saldo, "+
                            "limite, "+
                            "taxa_juros_limite, "+
                            "clientes.id_cliente,"+
                            "nome, "+
                            "cpf, "+
                            "data_nascimento, "+
                            "cartao_credito "+
                        "FROM "+
                            "contas "+
                        "INNER JOIN "+
                            "contas_corrente "+
                        "ON "+
                            "contas.id_conta=contas_corrente.id_conta "+
                        "INNER JOIN "+
                            "clientes "+
                        "ON "+
                            "contas.id_conta=clientes.id_conta_corrente "+
                        "WHERE "+
                            "contas.id_conta=?";
    private String selectAll = 
                        "SELECT "+
                            "contas_corrente.id_conta, "+
                            "saldo, "+
                            "limite, "+
                            "taxa_juros_limite, "+
                            "clientes.id_cliente,"+
                            "nome, "+
                            "cpf, "+
                            "data_nascimento, "+
                            "cartao_credito "+
                        "FROM "+
                            "contas "+
                        "INNER JOIN "+
                            "contas_corrente "+
                        "ON "+
                            "contas.id_conta=contas_corrente.id_conta "+
                        "INNER JOIN "+
                            "clientes "+
                        "ON "+
                            "contas.id_conta=clientes.id_conta_corrente ";   
    private String deleteById = 
                        "DELETE FROM "+
                            "contas " +
                        "WHERE " +
                            "id_conta=?";
    private String deleteAll = 
                        "DELETE " +
                            "contas,contas_corrente "+
                        "FROM "+
                            "contas "+
                        "INNER JOIN "+
                            "contas_corrente "+
                        "ON "+
                            "contas.id_conta=contas_corrente.id_conta ";            
    private final String ressetAIContas = "ALTER TABLE contas AUTO_INCREMENT =1";
    // Ao excluir conta corrente, o cliente deixa de apontar para ela
    // (clientes.id_conta_corrente não tem FK, então não é limpo em cascata).
    private String limpaContaCorrenteCliente =
        "UPDATE " +
            "clientes " +
        "SET " +
            "id_conta_corrente=NULL " +
        "WHERE id_conta_corrente = ?";
    private String limpaTodasContasCorrentesClientes =
        "UPDATE " +
            "clientes " +
        "SET " +
            "id_conta_corrente=NULL " +
        "WHERE id_conta_corrente IS NOT NULL";
    @Override
    public void add(ContaCorrente contaCorrente) throws Exception {
        Cliente cliente = contaCorrente.getCliente();
        if (cliente == null || cliente.getId() <= 0) {
            throw new Exception("O cliente da conta corrente precisa estar salvo no BD antes da conta.");
        }
        try (Connection con = ConnectionFactory.getConnection()) {
            con.setAutoCommit(false);
            try {
                long idConta;
                // 1) registro na tabela pai (contas)
                try (PreparedStatement stmt = con.prepareStatement(insertConta, Statement.RETURN_GENERATED_KEYS)) {
                    stmt.setLong(1, cliente.getId());
                    stmt.setDouble(2, contaCorrente.getSaldo());
                    stmt.executeUpdate();
                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        rs.next();
                        idConta = rs.getLong(1);
                    }
                }
                // 2) registro na tabela filha (contas_corrente) com o mesmo id
                try (PreparedStatement stmt = con.prepareStatement(insertContaCorrente)) {
                    stmt.setLong(1, idConta);
                    stmt.setDouble(2, contaCorrente.getLimite());
                    stmt.setDouble(3, contaCorrente.getTaxaJurosLimite());
                    stmt.executeUpdate();
                }
                // 3) vincula a conta corrente ao cliente
                try (PreparedStatement stmt = con.prepareStatement(updateClienteIdContaCorrente)) {
                    stmt.setLong(1, idConta);
                    stmt.setLong(2, cliente.getId());
                    stmt.executeUpdate();
                }
                con.commit();
                contaCorrente.setId(idConta);
            } catch (Exception ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    @Override
    public List<ContaCorrente> getAll() throws Exception {
        List<ContaCorrente> contas = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(selectAll);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                contas.add(montaContaCorrente(rs));
            }
        }
        return contas;
    }

    @Override
    public ContaCorrente getById(long id) throws Exception {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(selectById)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return montaContaCorrente(rs);
                }
            }
        }
        return null;
    }

    @Override
    public void update(ContaCorrente contaCorrente) throws Exception {
        try (Connection con = ConnectionFactory.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement stmt = con.prepareStatement(updateConta)) {
                    stmt.setDouble(1, contaCorrente.getSaldo());
                    stmt.setLong(2, contaCorrente.getId());
                    stmt.executeUpdate();
                }
                try (PreparedStatement stmt = con.prepareStatement(updateContaCorrente)) {
                    stmt.setDouble(1, contaCorrente.getLimite());
                    stmt.setDouble(2, contaCorrente.getTaxaJurosLimite());
                    stmt.setLong(3, contaCorrente.getId());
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
    public void delete(ContaCorrente contaCorrente) throws Exception {
        try (Connection con = ConnectionFactory.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement stmt = con.prepareStatement(limpaContaCorrenteCliente)) {
                    stmt.setLong(1, contaCorrente.getId());
                    stmt.executeUpdate();
                }
                // contas_corrente é removida em cascata
                try (PreparedStatement stmt = con.prepareStatement(deleteById)) {
                    stmt.setLong(1, contaCorrente.getId());
                    stmt.executeUpdate();
                }
                con.commit();
            } catch (Exception ex) {
                con.rollback();
                throw ex;
            }
        }
        contaCorrente.setId(-1);
    }

    @Override
    public void deleteAll() throws Exception {
        try (Connection con = ConnectionFactory.getConnection();
             Statement stmt = con.createStatement()) {
            // só apaga as contas que são correntes; contas investimento ficam
            stmt.executeUpdate(limpaTodasContasCorrentesClientes);
            stmt.executeUpdate(deleteAll);
            stmt.executeUpdate(ressetAIContas);
        }
    }

    @Override
    public ContaCorrente getContaCorrenteByCliente(Cliente cliente) throws Exception{
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(selectByCliente)) {
            stmt.setLong(1, cliente.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return montaContaCorrente(rs);
                }
            }
        }
        return null;
    }

    /**
     * Monta a conta corrente e o cliente dela a partir da linha atual.
     * O construtor da ContaCorrente já vincula a conta ao cliente.
     */
    private ContaCorrente montaContaCorrente(ResultSet rs) throws Exception {
        Cliente cliente = ClienteDaoSql.montaCliente(rs);
        return new ContaCorrente(
                rs.getDouble("limite"),
                rs.getDouble("taxa_juros_limite"),
                rs.getLong("id_conta"),
                cliente,
                rs.getDouble("saldo"));
    }

}
