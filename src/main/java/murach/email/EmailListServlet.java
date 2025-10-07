package murach.email;

import java.io.*;
import javax.mail.MessagingException;
import javax.servlet.*;
import javax.servlet.http.*;

import murach.business.User;
import murach.data.UserDB;
import murach.util.MailUtilGmail;

public class EmailListServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        // Lấy action từ request
        String action = request.getParameter("action");
        if (action == null) {
            action = "join"; 
        }

        String url = "/index.jsp"; 

        if (action.equals("join")) {
            url = "/index.jsp";
        } 
        else if (action.equals("add")) {

            String firstName = request.getParameter("firstName");
            String lastName = request.getParameter("lastName");
            String email = request.getParameter("email");


            User user = new User(firstName, lastName, email);
            UserDB.insert(user); 
            request.setAttribute("user", user);

            // 3️⃣ Chuẩn bị nội dung email
            String to = user.getEmail();
            String from = "yourgmail@gmail.com";
            String subject = "Welcome to our email list";
            String body = "Dear " + user.getFirstName() + ",\n\n"
                    + "Thanks for joining our email list. We'll make sure to send "
                    +" Tôi là Tâm 23133067 Đang làm chapter 14";

            boolean isBodyHTML = false;

            // 4️⃣ Gửi mail
            try {
                MailUtilGmail.sendMail(to, from, subject, body, isBodyHTML);
                request.setAttribute("message", 
                        "✅ Thanks — an email has been sent to " + to + ".");
            } catch (MessagingException e) {
                e.printStackTrace(); 
                String errorMessage = "❌ Unable to send email.<br>"
                        + "Please check Tomcat logs for details.<br><br>"
                        + "<b>Details:</b> " + e.getMessage() + "<br><br>"
                        + "<pre>TO: " + to + "\nFROM: " + from 
                        + "\nSUBJECT: " + subject + "\n\n" + body + "</pre>";
                request.setAttribute("message", errorMessage);

         
                this.log("Email sending failed:\n" + errorMessage);
            }

            url = "/thanks.jsp";
        }

        getServletContext()
                .getRequestDispatcher(url)
                .forward(request, response);
    }
}
