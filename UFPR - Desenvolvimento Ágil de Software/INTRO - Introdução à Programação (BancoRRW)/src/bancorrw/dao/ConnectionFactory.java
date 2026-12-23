/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bancorrw.dao;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 *
 * @author rafae
 */
public class ConnectionFactory {
    private static Properties properties;
    //Garente que não haverá instâncias da ConnectionFactory
    private ConnectionFactory(){
    }
    public static Connection getConnection() throws
            SQLException, IOException{
        if (properties == null) {
            readProperties();
        }
        return DriverManager.getConnection(
                properties.getProperty("db.url"),
                properties.getProperty("db.user"),
                properties.getProperty("db.pwd"));
    }
    private static void readProperties() throws IOException
    {
        Properties props = new Properties();
        // Procura primeiro no classpath (o NetBeans copia o arquivo para
        // build/classes); se não achar, lê direto da pasta src do projeto.
        InputStream in = ConnectionFactory.class.getResourceAsStream("DataBase.properties");
        if (in == null) {
            in = new FileInputStream("src/bancorrw/dao/DataBase.properties");
        }
        try (InputStream input = in) {
            props.load(input);
        }
        properties = props;
    }
}
