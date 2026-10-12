package upd;
import java.sql.Connection;
import java.sql.Statement;
import upd.JDBCUtil;

/**
 * This class is used to update a record in DB table.
 * @author w3schools
 */
public class JDBCTest {
	public static void main(String args[]){
		Connection conn = null;
		Statement statement = null;
		
		String query = "update EMPLOYEE set " +
		"NAME = 'Abhishek' " + 
		"where EMPLOYEE_ID = 1 ";
		
		try{			
			//get connection
			conn = JDBCUtil.getConnection();
			
			//create statement
			statement = conn.createStatement();
			
			//execute query
			statement.executeUpdate(query);
			
			//close connection
			statement.close();
			conn.close();
			
		      System.out.println("Record updated successfully.");
		}catch(Exception e){
			e.printStackTrace();
		}
	}	
}