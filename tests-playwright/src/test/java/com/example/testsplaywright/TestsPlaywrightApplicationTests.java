package com.example.testsplaywright;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitUntilState;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TestsPlaywrightApplicationTests {

    @Value("${app.target-url}")
    private String targetUrl;

    private final List<Measurement> measurements = new ArrayList<>();

    @Test
    void annonseringPagePerformance() {
        runTimed("Annonsera", page -> {
            page.navigate(toUrl("annonsera.asp"), navOptions());
            page.waitForURL("**/annonsera.asp");
            assertThat(page.title()).contains("Stugnet");
        });
    }

    @Test
    void wantedListPagePerformance() {
        runTimed("Efterlysningar", page -> {
            page.navigate(toUrl("oenskas_hyra.asp"), navOptions());
            page.waitForURL("**/oenskas_hyra.asp");
            assertThat(page.url()).contains("oenskas_hyra.asp");
        });
    }

    @Test
    void wantedListFilteredQueryPerformance() {
        runTimed("Efterlysningar ?landskapsid=16", page -> {
            page.navigate(toUrl("oenskas_hyra.asp?landskapsid=16"), navOptions());
            waitForLoad(page);
            assertThat(page.url()).contains("landskapsid=16");
        });
    }

    @Test
    void wantedListSmålandAnchorPerformance() {
        runTimed("Efterlysningar anchor Småland", page -> {
            page.navigate(toUrl("oenskas_hyra.asp"), navOptions());
            page.waitForLoadState(LoadState.NETWORKIDLE);
            var smalandLink = page.locator("a.linkbluebold[href*='landskapsid=16']").first();
            smalandLink.waitFor();
            
            // Click and wait for navigation to complete
            page.waitForNavigation(() -> {
                smalandLink.click();
            });
            
            assertThat(page.url()).contains("landskapsid=16");
        });
    }

    @Test
    void simpleSearchToResultPerformance() {
        runTimed("Enkel sökning resultat", page -> {
            page.navigate(baseUrl(), navOptions());
            page.waitForSelector("form[name='searchform']");
            page.selectOption("select[name='landskap']", "16");
            page.selectOption("select[name='minbaddar']", "1");
            page.selectOption("select[name='vecka']", "18");
            page.selectOption("select[name='maxpris']", "20000");
            page.click("input[type='submit'][value='Sök']");
            page.waitForURL("**/resultat.asp**");
            assertThat(page.url()).contains("resultat.asp");
        });
    }

    @AfterAll
    void report() {
        if (measurements.isEmpty()) {
            return;
        }
        String title = "\nPlaywright performance summary";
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

    private void runTimed(String label, Consumer<Page> action) {
        long start = System.nanoTime();
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(true));
            Page page = browser.newPage();
            action.accept(page);
            long elapsedMs = elapsedMillis(start);
            measurements.add(new Measurement(label, elapsedMs));
            System.out.printf("Playwright ticker (%s): %d ms%n", label, elapsedMs);
        }
    }

    private Page.NavigateOptions navOptions() {
        return new Page.NavigateOptions()
                .setTimeout(60000)
                .setWaitUntil(WaitUntilState.DOMCONTENTLOADED);
    }

    private long elapsedMillis(long startNano) {
        return Duration.ofNanos(System.nanoTime() - startNano).toMillis();
    }

    private void waitForLoad(Page page) {
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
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

