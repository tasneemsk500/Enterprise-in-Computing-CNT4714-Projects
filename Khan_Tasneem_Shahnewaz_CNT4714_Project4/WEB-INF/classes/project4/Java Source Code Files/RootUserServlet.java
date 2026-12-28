/* Name: Tasneem Shahnewaz Khan
Course: CNT 4714 – Fall 2026 – Project Four
Assignment title: A Three-Tier Distributed Web-Based Application
Date: Friday December 4, 2026
*/
package project4;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

//import java.awt.*;
//import java.awt.event.*;
import java.io.*;

//import javax.swing.table.*;

import com.mysql.cj.jdbc.MysqlDataSource;

import java.sql.*;
import java.util.Properties;


public class RootUserServlet extends HttpServlet {
	
	private Connection connection; //Connection object used to connect to MySQL DBMS
//	private ResultSet lookupResult; //ResultSet object holds response from search of the usercredentials table
//	private PreparedStatement pstatement; // PreparedStatement object
	
	////Location of the root-level properties file, relative to the webapp itself
	private static final String propertiesFile = "/WEB-INF/conf/root.properties";
	
	//false = basic (non-bonus) business logic
	//true  = bonus version of the business logic (only the suppliers directly affected by the update get +5)
	private static final boolean BONUS_VERSION = true;
	
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException
	{
		String sqlCommand = request.getParameter("sqlStatement");
		if (sqlCommand == null) sqlCommand = "";
		String message = "";
		
		//for myself
		String sqlStatement = sqlCommand; //cmd by user
		String sqlType = ""; //first word like select, insert, update, replace etc
		
		Statement statement = null;
		boolean beforeShipmentsExists = false; //bonus version only - the temporary beforeShipments table
		
		try
		{
			getDBConnection(); //get the connection to the database
			statement = connection.createStatement();
			//get the inbound command
			sqlType = sqlCommand.trim().split("\\s+")[0]; //get the first word
			int mysqlReturnVal = 0;
			//handle user query
			if(sqlType.equalsIgnoreCase("select"))
			{
				ResultSet resultSet = statement.executeQuery(sqlStatement);
				message = ResultSetToHTMLFormatterClass.getHtmlRows(resultSet);
			}
			else
			{
				//updating command is issued by user
				
				//the business logic only fires when the command inserts/updates/replaces a row of the shipments table
				boolean businessLogicTriggered = involvesShipments(sqlStatement);
				
				if(businessLogicTriggered && BONUS_VERSION)
				{
					
					statement.executeUpdate("drop table if exists beforeShipments");
					statement.executeUpdate("create table beforeShipments like shipments");
					beforeShipmentsExists = true;
					statement.executeUpdate("insert into beforeShipments select * from shipments");
				}
				
				//run user issued command first
				mysqlReturnVal = statement.executeUpdate(sqlStatement);
				
				if(businessLogicTriggered)
				{
					//business logic fired - run the business logic updating command
					int suppliersUpdated = 0;
					if(BONUS_VERSION)
					{
						suppliersUpdated = bonusBusinessLogic(statement);
					}
					else
					{
						suppliersUpdated = basicBusinessLogic(statement);
					}
					
					//build output message
					message = "<tr bgcolor=#00ff00><td align=center><b>The statement executed successfully.<br>" + mysqlReturnVal + " row(s) affected."
							+ "<br><br>Business Logic Detected! - Updating Supplier Status"
							+ "<br><br>Business Logic updated " + suppliersUpdated + " supplier status marks.</b></td></tr>";
				}//end if for business logic
				else
				{
					//statement executed successfully, business logic was not triggered
					message = "<tr bgcolor=#00ff00><td align=center><b>The statement executed successfully. A total of " + mysqlReturnVal + " row(s) were updated."
							+ "<br><br>Business Logic Not Triggered!</b></td></tr>";
				}//end else
			}
			
			statement.close();
		}
		catch(SQLException e)
		{
			message = "<tr bgcolor=#ff0000><td><font color=#ffffff><b>Error executing the SQL statement:</b><br>" + e.getMessage() + "</font></td></tr>";
		}
		
		finally
		{
			//bonus version
			if(beforeShipmentsExists)
			{
				try
				{
					Statement cleanup = connection.createStatement();
					cleanup.executeUpdate("drop table if exists beforeShipments");
					cleanup.close();
				}
				catch(SQLException e)
				{
					e.printStackTrace();
				}
			}
			
			//a new connection is opened for every request
			//close when done
			try
			{
				if(connection != null) connection.close();
			}
			catch(SQLException e)
			{
				e.printStackTrace();
			}
		}
		
		HttpSession session = request.getSession();
		session.setAttribute("message", message);
		session.setAttribute("sqlStatement", sqlStatement);
		RequestDispatcher dispatcher = getServletContext().getRequestDispatcher("/Front-End-Pages/rootHome.jsp");
		dispatcher.forward(request, response);
	}
	
	//returns true if the user's command inserts into, updates, or replaces rows of the shipments table
	private boolean involvesShipments(String sqlStatement)
	{
		String lower = sqlStatement.trim().toLowerCase();
		return lower.matches("(?s)(insert\\s+(ignore\\s+)?(into\\s+)?|replace\\s+(into\\s+)?|update\\s+(ignore\\s+)?)(\\w+\\.)?shipments\\b.*");
	}//end involvesShipments() method
	
	//BASIC (non-bonus) business logic: every supplier that has ANY shipment with a quantity >= 100 gets +5.
	//returns the number of suppliers whose status was updated
	private int basicBusinessLogic(Statement statement) throws SQLException
	{
		return statement.executeUpdate("update suppliers set status = status + 5 "
				+ "where snum in (select snum from shipments where quantity >= 100)");
	}//end basicBusinessLogic() method
	
	//BONUS business logic: only suppliers directly affected by the user's command get +5, i.e. those with a shipment
	//that is >= 100 now but was NOT >= 100 in the beforeShipments snapshot.
	//returns the number of suppliers whose status was updated
	private int bonusBusinessLogic(Statement statement) throws SQLException
	{
		int suppliersUpdated = statement.executeUpdate("update suppliers set status = status + 5 "
				+ "where suppliers.snum in (select distinct snum from shipments where shipments.quantity >= 100 "
				+ "and not exists (select * from beforeShipments "
				+ "where shipments.snum = beforeShipments.snum "
				+ "and shipments.pnum = beforeShipments.pnum "
				+ "and shipments.jnum = beforeShipments.jnum "
				+ "and beforeShipments.quantity >= 100))");
		
		//issue this command last
		statement.executeUpdate("drop table if exists beforeShipments");
		return suppliersUpdated;
	}//end bonusBusinessLogic() method
	
	//The getDBConnection() method establishes a connection to the database specified in either
	//the linked properties file.
	private void getDBConnection() throws ServletException
	{
		//TECHNIQUE 1: using a properties file
		//---------------------------------------
		
		Properties properties = new Properties();
		InputStream filein = null;
		MysqlDataSource dataSource = null;
		//read a properties file
		try
		{
			filein = getServletContext().getResourceAsStream(propertiesFile);
			if(filein == null)
			{
				throw new IOException("Could not find " + propertiesFile + " in the Project-4 webapp");
			}
			properties.load(filein);
			filein.close();
			dataSource = new MysqlDataSource();
			dataSource.setURL(properties.getProperty("url"));
			dataSource.setUser(properties.getProperty("username"));
			dataSource.setPassword(properties.getProperty("password"));
			connection = dataSource.getConnection();
		}//end try
		catch(SQLException e)
		{
			e.printStackTrace();
			throw new ServletException("Could not connect to the database: " + e.getMessage());
		}
		catch(IOException e)
		{
			e.printStackTrace();
			throw new ServletException(e.getMessage());
		}
		
		//end load connection details from properties file
		
	}//end getDBConnection() method

}