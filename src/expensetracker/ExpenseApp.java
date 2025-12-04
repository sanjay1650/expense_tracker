package expensetracker;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ExpenseApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        MainController controller = new MainController();
        Scene scene = new Scene(controller.getView(), 900, 600);

        primaryStage.setTitle("Expense Tracker");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
