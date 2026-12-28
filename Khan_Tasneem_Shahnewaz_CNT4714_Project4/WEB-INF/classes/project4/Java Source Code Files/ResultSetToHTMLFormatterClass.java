/* Name: Tasneem Shahnewaz Khan
Course: CNT 4714 – Fall 2026 – Project Four
Assignment title: A Three-Tier Distributed Web-Based Application
Date: Friday December 4, 2026
*/

package project4;

import java.sql.*;

public class ResultSetToHTMLFormatterClass {
	
	/*
	 * The getHtmlRows() method takes the inbound ResultSet object (a table returned from an SQL database query operation)
	 * and reforms it into an HTML encoded table suitable for return and display in any web-browser
	 * 
	 * IMPORTANT NOTE:**********************************
	 * 			Important to notice that this is a static synchronized method! This is because we only want to allow at most 1 thread
	 * 			to be executing this code at one time to eliminate the possibility of interleaved return results.
	 * *************************************************
	 * */

	public static synchronized String getHtmlRows(ResultSet results) throws SQLException
	{
		// htmlRows is a StringBuffer object that will hold the HTML version of the ResultSet in the outbound direction.
		// Need the metaData belonging to the inbound ResultSet object.
		// Need to know the number of columns in the ResultSet object - number of rows not important.
		StringBuffer htmlRows = new StringBuffer();
		ResultSetMetaData metaData = results.getMetaData();
		int numberOfColumns = metaData.getColumnCount();
		
		// Assumption: A <table> element is already in place in the front-end, so no <table> element is added by this method.
		
		//set the table header row
		//append the HTML table header row to outbound htmlRows object - <th>..</th>
		htmlRows.append("<tr>");
		
		//for (iterate through the number of columns in the ResultSet) {
		for (int i = 1; i <= numberOfColumns; i++) {
		//	append <td>htmlRows.append("<td><b>" + metaData.getColumnName(i) + "</td>");
			htmlRows.append("<th>" + metaData.getColumnLabel(i) + "</th>");
		} //end for loop
		
		//close of header row </th>
		htmlRows.append("</tr>");
		
		//set the remainder of the table - row-by-row
		//set counter if you want css zebra striping row effect
		int rowCounter = 0;
		
		//while (iterate through the ResultSet object row by row) {
		while (results.next()) {
		//	if(mod 2 division for stripping = 0){
			if (rowCounter % 2 == 0) {
		//		append to htmlRows new table row element <tr> - first color
				htmlRows.append("<tr bgcolor=#d0d0d0>");
			}
			else 
			{
		//		append to htmlRows new table row element <tr> - second color
				htmlRows.append("<tr bgcolor=#ffffff>");
			} //end if
		//increment zebra striping counter
			rowCounter++;
			
		// for(iterate through the columns in the ResultSet row one-by one appending new <td>..</td> element) {
			for (int i = 1; i <= numberOfColumns; i++) {
		//	append to htmlRow data from this column in the ResultSet row;
				htmlRows.append("<td>" + results.getString(i) + "</td>");
			}// end for
			
		//append final row close element for last row of the table </tr>
			htmlRows.append("</tr>");
		} //end while
		
		
		//convert htmlRows object to a String and return to caller
		return htmlRows.toString();
		
	} //end getHtmlRows() method

} //end ResultSetToHTMLFormatterClass class
