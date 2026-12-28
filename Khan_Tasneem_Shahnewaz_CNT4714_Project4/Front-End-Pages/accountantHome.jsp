<!--accountantHome.jsp - front-end page for accountant level users-->

<!doctype html>

<%-- start scriptlet --%>
<%
    String message = (String) session.getAttribute("message");
    if (message == null) message = "";
%>
<%-- end scriptlet --%>

<html>
    <head>
        <title>CNT 4714 Fall 2026 - Project 4 Enterprise System</title>
        <link rel ="stylesheet" href="CSS/style.css" type="text/css">
        <style>
            /* local styles - these come AFTER the link to style.css above, so they override it */
            /* page-specific colors for the accountant-level page */
            h1 
            { 
                color: #00ffff; 
            }                                  /* main heading - cyan */
            h2 
            { 
                color: #00ff00; 
            }                                  /* sub heading - green */
            span.accountant 
            { 
                color: #00ffff; 
                font-weight: bold; 
            }  /* the word "accountant-level" */

            /* the gray panel that holds the five report options */
            div.options
            {
                background-color: #666666;
                max-width: 900px;
                margin: 20px auto;
                padding: 8px 30px;
                text-align: left;
            }
            div.options p 
            { 
                margin: 16px 0; 
                font-size: 18px; 
            }
            div.options label 
            { 
                color: #0000ff; 
            }                   /* option name - blue */
            div.options span.desc 
            { 
               color: black; 
            }                 /* what the report returns */
        </style>
        <script>
            // "Clear Results" - clears everything shown in the Execution Results area
            function eraseData()
            {
                document.getElementById("data").innerHTML = "";
            }
        </script>
    </head>

    <body>
        <h1>Welcome to the Fall 2026 Project 4 Enterprise System</h1>
        <h2>A Servlet/JSP-based Multi-tiered Enterprise Application Using A Tomcat Container</h2>
        <hr>
        <p class="main">
            You are connected to the Project 4 Enterprise System database as an <span class="accountant">accountant-level</span> user. <br>
            Please select the operation you would like to perform from the list below. <br>
        </p>
        <form action="AccountantUserApp" method="post">
            <div class="options">
                <p><input type="radio" name="cmd" id="opt1" value="1">
                   <label for="opt1">Get The Maximum Status Value Of All Suppliers</label>
                   <span class="desc">(Returns a maximum value)</span></p>
                <p><input type="radio" name="cmd" id="opt2" value="2">
                   <label for="opt2">Get The Total Weight Of All Parts</label>
                   <span class="desc">(Returns a sum)</span></p>
                <p><input type="radio" name="cmd" id="opt3" value="3">
                   <label for="opt3">Get The Total Number of Shipments</label>
                   <span class="desc">(Returns the current number of shipments in total)</span></p>
                <p><input type="radio" name="cmd" id="opt4" value="4">
                   <label for="opt4">Get The Name And Number Of Workers Of The Job With The Most Workers</label>
                   <span class="desc">(Returns two values)</span></p>
                <p><input type="radio" name="cmd" id="opt5" value="5">
                   <label for="opt5">List The Name And Status Of Every Supplier</label>
                   <span class="desc">(Returns a list of supplier names with their current status)</span></p>
            </div>
            <input type="submit" value="Execute Command"> &nbsp; &nbsp; &nbsp;
            <input type="button" value="Clear Results" onclick="eraseData();">
        </form>
        <p class="main"><br> All execution results will appear below this line. </p>
        <hr>
        <center>
            <div>
                <b class="main">Execution Results:</b> <br>
                <table id="data">
                    <%-- JSP expression to access servlet variable: message (the servlet supplies the <tr> rows) --%>
                    <%=message%>
                </table>
            </div>
        </center>
    </body>
</html>
