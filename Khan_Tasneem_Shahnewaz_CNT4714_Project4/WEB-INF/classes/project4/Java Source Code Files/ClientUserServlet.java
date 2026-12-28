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


public class ClientUserServlet extends HttpServlet {
	
	private Connection connection; //Connection object used to connect to MySQL DBMS
//	private ResultSet lookupResult; //ResultSet object holds response from search of the usercredentials table
//	private PreparedStatement pstatement; // PreparedStatement object
	
	////Location of the client-level properties file, relative to the webapp itself
	private static final String propertiesFile = "/WEB-INF/conf/client.properties";
	
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException
	{
		String sqlCommand = request.getParameter("sqlStatement");	
		String message = "";
		
		//for myself
		String sqlStatement = sqlCommand; //cmd by user
		String sqlType = ""; //first word like select, insert, update, replace etc
		
		try
		{
			getDBConnection(); //get the connection to the database
			Statement statement = connection.createStatement();
			//get the inbound command
			sqlType = sqlCommand.trim().split("\\s+")[0]; //get the first word
			//int mysqlReturnVal = 0;
			int mysqlReturnVal = 0;
			//handle user query
			if(sqlType.equalsIgnoreCase("select"))
			{
				ResultSet resultSet = statement.executeQuery(sqlStatement);
				message = ResultSetToHTMLFormatterClass.getHtmlRows(resultSet);
			}
			else
			{
				//updating command is issued by user - client user does not have that permission
				
				mysqlReturnVal = statement.executeUpdate(sqlStatement);
				message = "<tr bgcolor=#00ff00><td><b>The statement executed successfully.</b><br><b>" + mysqlReturnVal + " row(s) affected.</b></td></tr>";
				
				//if(sqlCommand involves shipments table) //business logic to fire
//				{
//					//run first three bonus version commands
				//updateReturnValues = simpleBusinessLogic(connection, statement, sqlCommand);
				//run bonus version business logic updating command
				
//				if(updateReturnValues[0] != 0)
//				{
//					//update valid - business logic fired
				//build output message
//				}//end if for business logic
//				}
//			else
//			{
//				//statement executed successfully but no rows are updated
//			}//end else
			}
			
			statement.close();
		}
		catch(SQLException e)
		{
			message = "<tr bgcolor=#ff0000><td><font color=#ffffff><b>Error executing the SQL statement:</b><br>" + e.getMessage() + "</font></td></tr>";
		}
		
		finally
		{
			//a new connection is opened for every request
			//close it when done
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
		RequestDispatcher dispatcher = getServletContext().getRequestDispatcher("/Front-End-Pages/clientHome.jsp");
		dispatcher.forward(request, response);
	}
	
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
//			dataSource.setURL(properties.getProperty("MYSQL_DB_URL"));
			dataSource.setURL(properties.getProperty("url"));
//			dataSource.setUser(properties.getProperty("MYSQL_DB_USERNAME"));
			dataSource.setUser(properties.getProperty("username"));
//			dataSource.setPassword(properties.getProperty("MYSQL_DB_PASSWORD"));
			dataSource.setPassword(properties.getProperty("password"));
			connection = dataSource.getConnection();
			//statement = connection.createStatement();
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