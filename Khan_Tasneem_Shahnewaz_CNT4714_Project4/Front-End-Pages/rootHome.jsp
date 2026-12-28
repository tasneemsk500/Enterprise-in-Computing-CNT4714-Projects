<!--rootGome.jsp - front-end page for root level users-->

<!doctype html>

<%-- start scriptlet --%>
<%
    String sqlStatement = (String) session.getAttribute("sqlStatement");
    if (sqlStatement == null) sqlStatement = "";
    String message = (String) session.getAttribute("message");
    if (message == null) message = "";
%>
<%-- end scriptlet --%>

<html>
    <head>
        <title>CNT 4714 Fall 2026 - Project 4 Enterprise System - Root</title>
        <link rel ="stylesheet" href="CSS/style.css" type="text/css">
        <style>
            /* <!-- local styles if needed to override external styles above --> */
            <!--
            h1 
            { 
                color: #00ff00; 
            }            /* main heading - red */
            h2 
            { 
                color: #ffa500; 
            }            /* sub heading - cyan */
            span.root 
            { 
                color: #00ff00; 
            }   /* the word "client-level" */
            -->
        </style>

        <script>
            // "Reset Form" - clears the SQL command box
            function eraseText()
            {
                document.getElementById("cmd").value = "";
            }

            // "Clear Results" - clears everything shown in the Execution Results area
            function eraseData()
            {
                document.getElementById("data").innerHTML = "";
            }
        </script>

    </head>
    <!-- Developmental notes and leave behinds -->
    <!-- <body bgcolor="#999999" -->
    <!-- <body bgcolor="#00FF22" -->
    <!-- <body bgcolor="#00FFFF" -->


    <body>
        <h1>Welcome to the Fall 2026 Project 4 Enterprise System</h1>
        <h2>A Servlet/JSP-based Multi-tiered Enterprise Application Using A Tomcat Container</h2>
        <hr>
        <p class="main"> 
            You are connected to the Project 4 Enterprise System database as a <span class="root">root-level</span> user. <br>
            Please enter any SQL query or update command in the box below. <br>
        </p>
        <form action="RootUserApp" method="post">
            <textarea id="cmd" name="sqlStatement" cols=60 rows=8><%=sqlStatement%></textarea><br>
            <br>
            <input type="submit" value="Execute Command"> &nbsp; &nbsp; &nbsp;
            <!-- <input type="reset" value="Reset Form" onclick="javascript:eraseText();"> &nbsp; &nbsp; &nbsp; -->
            <input type="button" value="Reset Form" onclick="eraseText();"> &nbsp; &nbsp; &nbsp;
            <input type ="button" value="Clear Results" onclick="javascript:eraseData();">
        </form>
        <p class="main"><br> All execution results will appear below this line. </p>
        <hr>
        <center>
            <div>
                <b class="main">Execution Results:</b> <br>
                <%-- JSP expression to access servlet variable: message --%>
                <table id="data">
                    <%=message%>
                </table>
            </div>
        </center>
    </body>
</html>