/* Name: Tasneem Shahnewaz Khan
Course: CNT 4714 – Fall 2026 – Project Four
Assignment title: A Three-Tier Distributed Web-Based Application
Date: Friday December 4, 2026
*/
package project4;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.*;

//import javax.swing.table.*;

import com.mysql.cj.jdbc.MysqlDataSource;

//import java.awt.*;
//import java.awt.event.*;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.*;
import java.util.Properties;

public class AuthenticationServlet extends HttpServlet {
	
	private Connection connection; //Connection object used to connect to MySQL DBMS
	private ResultSet lookupResult; //ResultSet object holds response from search of the usercredentials table
	private PreparedStatement pstatement; // PreparedStatement object
	
	////Location of the system-level properties file, relative to the webapp itselt
	private static final String propertiesFile = "/WEB-INF/conf/system-app.properties";

	//process "post" request from client
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException
	{
		String inBoundUserName = request.getParameter("username"); //user submitted username
		String inboundPassword = request.getParameter("psswd"); //user submitted password
		String credentialsSearchQuery = "select * from usercredentials where login_username = ?"; // this will be the preparedStatement query to authenticate the user credentials
		
		//define local variables to determine username and password match
		boolean usernameMatch = false;
		boolean passwordMatch = false;
		boolean userCredentialsOK = false;
		
		try
		{
			//get a connection to the credentialsDB for the system-app user
			getDBConnection();
			
			//set the prepare statement object
			pstatement = connection.prepareStatement(credentialsSearchQuery);
			
			//set prepared statement parameters
			pstatement.setString(1, inBoundUserName);
			
			//see if user entered credentials appear in the usercredentials table in the credentialDB
			lookupResult = pstatement.executeQuery();
			
			//String userNameFromCredentalsDB = lookupResults.getString("login_username");
			//String userPasswordFromCredentialsDB = lookupResults.getString("login_password);
			//if looupResults is empty no match on user credentials - otherwise match found - good to go
			// if (userNameFromCredentialsDB.equals(inboundUserName) && userPasswordFromCredentialsDB.equals(inBoundPassword)
			if(lookupResult.next())
			{
				String userNameFromCredentialsDB = lookupResult.getString("login_username");
				String userPasswordFromCredentialsDB = lookupResult.getString("login_password");
				
				usernameMatch = userNameFromCredentialsDB.equals(inBoundUserName);
				passwordMatch = userPasswordFromCredentialsDB.equals(inboundPassword);
			}
			
			//both the username and the password must match
			userCredentialsOK = usernameMatch && passwordMatch;
			
		}//end try
		
		catch(SQLException sqlException)
		{
			sqlException.printStackTrace();
		}//end catch
		
		finally
		{
			//getDBConnection() opens a new connection on every login attempt, so close everything we opened
			try
			{
				if (lookupResult != null) lookupResult.close();
				if (pstatement != null) pstatement.close();
				if (connection != null) connection.close();
			}
			catch (SQLException closeException)
			{
				closeException.printStackTrace();
			}
		}//end finally
		
		if(userCredentialsOK)
		{
			//clear the session before login.
			HttpSession session = request.getSession();
		    session.removeAttribute("message");
		    session.removeAttribute("sqlStatement");
		    
			if(inBoundUserName.equals("root"))
			{
				//redirect to root user home page
				//we have an authenticated root user
				response.sendRedirect("/Project-4/Front-End-Pages/rootHome.jsp");
			}
			else if (inBoundUserName.equals("client"))
			{
				//redirect to client user home page
				//we have an authenticated client user
				response.sendRedirect("/Project-4/Front-End-Pages/clientHome.jsp");
			}
//			else if (inBoundUserName.equals("dataentry"))
//			{
//				//redirect to dataentry user home page
//				//we have an authenticated dataentry user
//			}
			else if (inBoundUserName.equals("theaccountant"))
			{
				//redirect to client theaccountant home page
				//we have an authenticated theaccountant user
				response.sendRedirect("/Project-4/Front-End-Pages/accountantHome.jsp");
			}
			else
			{
				//redirect to the error page -
				// we have a credential problem - access denied
				response.sendRedirect("/Project-4/Front-End-Pages/errorpage.html");
			}
			
		}
		else
		{
			//redirect to the error page -
			// we have a credential problem - access denied
			response.sendRedirect("/Project-4/Front-End-Pages/errorpage.html");
		}
	}// end doPost() method
	
	//The getDBConnection() method establishes a connection to the CredentialsDB database. This method is executed on behalf of a
	//system-level application with root user privileges.
	//similar to project 3
	private void getDBConnection() throws ServletException
	{
		Properties properties = new Properties();
		InputStream filein = null;
		
		try
		{
			//here get the file path relative to inside web-app
			filein = getServletContext().getResourceAsStream(propertiesFile);
			
			if(filein == null)
			{
				throw new UnavailableException("Could not find " + propertiesFile + " in the Project-4 webapp");
			}
			properties.load(filein);
			filein.close();
			
			MysqlDataSource dataSource = new MysqlDataSource();
			dataSource.setURL(properties.getProperty("url"));
			dataSource.setUser(properties.getProperty("username"));
			dataSource.setPassword(properties.getProperty("password"));

			connection = dataSource.getConnection();
		
		}// end try
		catch (SQLException sqlException)
		{
			sqlException.printStackTrace();
			throw new UnavailableException(sqlException.getMessage());
		}//end catch
		catch (IOException ioException)
		{
			ioException.printStackTrace();
			throw new UnavailableException(ioException.getMessage());
		}//end catch
	}// end getDBConnection() method
}