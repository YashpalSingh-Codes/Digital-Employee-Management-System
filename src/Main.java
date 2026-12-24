//import database.DBConnection;
//
//import java.sql.Connection;
//
//public class Main {
//
//    public static void main(String[] args) {
//
//        Connection connection =
//                DBConnection.getConnection();
//
//        if (connection != null) {
//
//            System.out.println(
//                    "Database Connected Successfully!"
//            );
//
//        }
//
//        else {
//
//            System.out.println(
//                    "Connection Failed!"
//            );
//
//        }
//
//    }
//
//}
import javax.swing.SwingUtilities;

import ui.*;

public static void main(String[] args) {

    SwingUtilities.invokeLater(() -> {

        new LoginFrame();
    });

}