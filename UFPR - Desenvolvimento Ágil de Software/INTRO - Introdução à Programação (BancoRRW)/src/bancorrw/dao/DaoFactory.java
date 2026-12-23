/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bancorrw.dao;

import static bancorrw.dao.DaoType.SQL;

/**
 *
 * @author rafae
 */
public class DaoFactory {
    private DaoFactory(){
    }

    public static ClienteDao getClienteDao(DaoType type){
        if (type == SQL) {
            return ClienteDaoSql.getClienteDaoSql();
        }
        throw new RuntimeException("Tipo de DAO não suportado: " + type);
    }

    public static ContaCorrenteDao getContaCorrenteDao(DaoType type){
        if (type == SQL) {
            return ContaCorrenteDaoSql.getContaCorrenteDaoSql();
        }
        throw new RuntimeException("Tipo de DAO não suportado: " + type);
    }

    public static ContaInvestimentoDao getContaInvestimentoDao(DaoType type){
        if (type == SQL) {
            return ContaInvestimentoDaoSql.getContaInvestimentoDaoSql();
        }
        throw new RuntimeException("Tipo de DAO não suportado: " + type);
    }

}
