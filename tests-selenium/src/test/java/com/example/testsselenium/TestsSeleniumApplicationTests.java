package com.example.testsselenium;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TestsSeleniumApplicationTests {

    @Value("${app.target-url}")
    private String targetUrl;

    private final List<Measurement> measurements = new ArrayList<>();

    @Test
    void annonseringPagePerformance() {
        runTimed("Annonsera", driver -> {
            driver.get(toUrl("annonsera.asp"));
            wait(driver).until(ExpectedConditions.urlContains("annonsera.asp"));
            wait(driver).until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("body")));
            assertThat(driver.getTitle()).contains("Stugnet");
        });
    }

    @Test
    void wantedListPagePerformance() {
        runTimed("Efterlysningar", driver -> {
            driver.get(toUrl("oenskas_hyra.asp"));
            wait(driver).until(ExpectedConditions.urlContains("oenskas_hyra.asp"));
            WebElement list = wait(driver).until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("body")));
            assertThat(list).isNotNull();
        });
    }

    @Test
    void wantedListFilteredQueryPerformance() {
        runTimed("Efterlysningar ?landskapsid=16", driver -> {
            driver.get(toUrl("oenskas_hyra.asp?landskapsid=16"));
            wait(driver).until(ExpectedConditions.urlContains("landskapsid=16"));
            assertThat(driver.getCurrentUrl()).contains("landskapsid=16");
        });
    }

    @Test
    void wantedListSmålandAnchorPerformance() {
        runTimed("Efterlysningar anchor Småland", driver -> {
            driver.get(toUrl("oenskas_hyra.asp"));
            WebElement link = wait(driver)
                    .until(ExpectedConditions.elementToBeClickable(By.cssSelector("a.linkbluebold[href*='landskapsid=16']")));
            link.click();
            wait(driver).until(ExpectedConditions.urlContains("landskapsid=16"));
            assertThat(driver.getCurrentUrl()).contains("landskapsid=16");
        });
    }

    @Test
    void simpleSearchToResultPerformance() {
        runTimed("Enkel sökning resultat", driver -> {
            driver.get(baseUrl());
            wait(driver).until(ExpectedConditions.visibilityOfElementLocated(By.name("searchform")));

            new Select(driver.findElement(By.name("landskap"))).selectByValue("16");
            new Select(driver.findElement(By.name("minbaddar"))).selectByVisibleText("1");
            new Select(driver.findElement(By.name("vecka"))).selectByVisibleText("18");
            new Select(driver.findElement(By.name("maxpris"))).selectByVisibleText("20000");
            driver.findElement(By.cssSelector("input[type='submit'][value='Sök']")).click();

            wait(driver).until(ExpectedConditions.urlContains("resultat.asp"));
            assertThat(driver.getCurrentUrl()).contains("resultat.asp");
        });
    }

    @AfterAll
    void report() {
        if (measurements.isEmpty()) {
            return;
        }
        String title = "\nSelenium performance summary";
        String header = "+----+--------------------------------------+-----------+";
        System.out.println(title);
        System.out.println(header);
        System.out.printf("| %-2s | %-36s | %-9s |%n", "#", "Scenario", "Duration");
        System.out.println(header);
        for (int i = 0; i < measurements.size(); i++) {
            Measurement m = measurements.get(i);
            System.out.printf("| %-2d | %-36s | %-9d |%n", i + 1, m.label(), m.elapsedMs());
        }
        System.out.println(header);
    }

    private void runTimed(String label, Consumer<ChromeDriver> action) {
        long start = System.nanoTime();
        ChromeDriver driver = new ChromeDriver(defaultOptions());
        try {
            action.accept(driver);
        } finally {
            driver.quit();
        }
        long elapsedMs = elapsedMillis(start);
        measurements.add(new Measurement(label, elapsedMs));
        System.out.printf("Selenium ticker (%s): %d ms%n", label, elapsedMs);
    }

    private ChromeOptions defaultOptions() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--disable-gpu");
        return options;
    }

    private WebDriverWait wait(ChromeDriver driver) {
        return new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    private long elapsedMillis(long startNano) {
        return Duration.ofNanos(System.nanoTime() - startNano).toMillis();
    }

    private String baseUrl() {
        return targetUrl.endsWith("/") ? targetUrl : targetUrl + "/";
    }

    private String toUrl(String relative) {
        if (relative.startsWith("http")) {
            return relative;
        }
        return baseUrl() + relative;
    }

    private record Measurement(String label, long elapsedMs) {
    }
}

