import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SauceDemoTests {

    public static void main(String[] args) {
        // 1. Apagar los logs rojos molestos internos de Selenium y Java
        Logger.getLogger("org.openqa.selenium").setLevel(Level.OFF);
        System.setProperty("webdriver.chrome.silentOutput", "true");

        String[] usuarios = {
                "standard_user",
                "locked_out_user",
                "problem_user",
                "performance_glitch_user",
                "error_user",
                "visual_user"
        };

        System.out.println("\n=======================================================");
        System.out.println("      INICIANDO PRUEBAS AUTOMATIZADAS (SAUCEDEMO)      ");
        System.out.println("=======================================================\n");

        for (String usuario : usuarios) {
            System.out.println("-------------------------------------------------------");
            System.out.println("▶ PROBANDO USUARIO: " + usuario.toUpperCase());

            ChromeOptions options = new ChromeOptions();
            options.addArguments("--start-maximized");
            options.addArguments("--remote-allow-origins=*");
            options.addArguments("--log-level=3"); // Mutea los warnings del navegador Chrome

            // OJO: Si descargaste el driver manual, quita las // de la siguiente línea:
            // System.setProperty("webdriver.chrome.driver", "chromedriver.exe");

            WebDriver driver = new ChromeDriver(options);
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            try {
                driver.get("https://www.saucedemo.com/");

                // Login
                driver.findElement(By.id("user-name")).sendKeys(usuario);
                driver.findElement(By.id("password")).sendKeys("secret_sauce");
                driver.findElement(By.id("login-button")).click();

                // Validar si es el usuario bloqueado
                if (usuario.equals("locked_out_user")) {
                    WebElement errorMsg = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("h3[data-test='error']")));
                    System.out.println("  ✔ RESULTADO: Usuario bloqueado detectado. (" + errorMsg.getText() + ")");
                    continue; 
                }

                // Esperar inventario y validar título
                wait.until(ExpectedConditions.presenceOfElementLocated(By.id("inventory_container")));
                String title = driver.getTitle();
                if (!title.contains("Swag Labs")) {
                    throw new Exception("El título de la página no contiene 'Swag Labs'");
                }

                // Esperar que se desplieguen los productos
                wait.until(ExpectedConditions.presenceOfElementLocated(By.className("inventory_item_name")));

                // Agregar 4 artículos al carrito
                List<WebElement> botonesAgregar = driver.findElements(By.xpath("//button[text()='Add to cart']"));
                for (int i = 0; i < 4 && i < botonesAgregar.size(); i++) {
                    botonesAgregar.get(i).click();
                }

                // Validar carrito
                WebElement cartBadge = wait.until(ExpectedConditions.presenceOfElementLocated(By.className("shopping_cart_badge")));
                String cartText = cartBadge.getText();
                
                // Si el carrito no tiene 4, lanzamos una excepción normal (no un error que estrelle el programa)
                if (!cartText.equals("4")) {
                    throw new Exception("Bug detectado en el carrito. Marcó '" + cartText + "' productos en lugar de 4.");
                }
                
                System.out.println("  ✔ RESULTADO: Éxito. 4 Productos agregados y validados correctamente.");

            } catch (Exception e) {
                // Atrapamos el error aquí para que el ciclo 'for' pueda continuar con el siguiente usuario
                System.out.println("  ✖ RESULTADO: Fallo en la prueba. Motivo: " + e.getMessage());
            } finally {
                driver.quit();
            }
        }
        System.out.println("\n=======================================================");
        System.out.println("           PRUEBAS FINALIZADAS COMPLETAMENTE           ");
        System.out.println("=======================================================\n");
    }
}