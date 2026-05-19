package tour.system;

import javafx.application.Application;
import javafx.stage.Stage;
// ПРАВИЛЬНІ ІМПОРТИ LOG4J2:
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Main extends Application {

    // Створюємо справжній логер
    private static final Logger logger = LogManager.getLogger(Main.class);

    @Override
    public void start(Stage primaryStage) {
        // Записуємо інформацію (Піде в консоль і у файл app.log)
        logger.info("Програма TourApp успішно запущена!");

        try {
            primaryStage.setTitle("Туристична Агенція");
            primaryStage.show();

            // ШТУЧНА ПОМИЛКА ДЛЯ ТЕСТУ
            throw new RuntimeException("Тестовий збій бази даних Firebase!");

        } catch (Exception e) {
            // Це піде у файл + АВТОМАТИЧНО відправиться на Email!
            logger.error("Критична помилка при запуску: ", e);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}