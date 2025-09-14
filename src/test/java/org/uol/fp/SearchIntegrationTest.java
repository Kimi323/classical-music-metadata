package org.uol.fp;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.uol.fp.model.General;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class SearchIntegrationTest {

    private WebDriver driver;

    @Autowired
    private MongoTemplate mongoTemplate;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();

        // create test data in MongoDB
        General work1 = new General();
        General.Titles titles = new General.Titles();
        titles.setDe("Det uudslukkelige");
        titles.setEn("The Inextinguishable"); // note spelling correction
        work1.setTitles(titles);
        work1.setComposer("Carl Nielsen");
        work1.setClassification(List.of("Instrumental music", "Symphony"));
        General.Creation creation = new General.Creation();
        creation.setStart(1914);
        creation.setEnd(1916);
        work1.setCreation(creation);

        General.Performance p1 = new General.Performance();
        p1.setDate("1916-02-01");
        p1.setVenue("The Music Society (Musikforeningen)");
        p1.setPlace("Odd Fellow Palæet, Copenhagen");
        General.Performance p2 = new General.Performance();
        p2.setDate("1916-04-14");
        p2.setVenue(""); // empty venue
        p2.setPlace("Copenhagen");
        work1.setPerformances(List.of(p1, p2));

        mongoTemplate.save(work1);

        // === Work 2: Frederick Delius ===
        General work2 = new General();

        General.Titles deliusTitles = new General.Titles();
        deliusTitles.setDe("3 Symphonische Dichtungen");
        deliusTitles.setEn("Three Small Tone Poems");
        work2.setTitles(deliusTitles);
        work2.setComposer("Frederick Delius");
        work2.setClassification(List.of("Instrumental music", "Orchestral music"));

        General.Creation work2Creation = new General.Creation();
        work2Creation.setStart(1889);
        work2Creation.setEnd(1890);
        work2.setCreation(work2Creation);

        General.Performance work2p1 = new General.Performance();
        work2p1.setDate("1946-11-18");
        work2p1.setVenue("Central Hall, Westminster");
        work2p1.setPlace("London");
        work2.setPerformances(List.of(work2p1));

        mongoTemplate.save(work2);
    }

    @AfterEach
    void tearDown() {
        driver.quit();
        mongoTemplate.dropCollection(General.class);
    }

    @Test
    void testSearchByComposer() {
        driver.get("http://localhost:8080/home.html");

        // Type composer
        WebElement composerInput = driver.findElement(By.id("composer"));
        composerInput.sendKeys("Carl Nielsen");

        // Click Search
        driver.findElement(By.cssSelector(".btn-success")).click();

        // Wait for results
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("#resultBody tr")));

        // check url
        String currentUrl = driver.getCurrentUrl();
        assertTrue(currentUrl.contains("composer=Carl+Nielsen"));

        // Assert UI shows expected row
        String tableText = driver.findElement(By.id("resultBody")).getText();
        assertTrue(tableText.contains("The Inextinguishable"));
    }

    @Test
    void testSearchByTitle() {
        driver.get("http://localhost:8080/home.html");

        // Type composer
        WebElement composerInput = driver.findElement(By.id("title"));
        composerInput.sendKeys("Three Small Tone Poems");

        // Click Search
        driver.findElement(By.cssSelector(".btn-success")).click();

        // Wait for results
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("#resultBody tr")));

        // check url
        String currentUrl = driver.getCurrentUrl();
        assertTrue(currentUrl.contains("title=Three+Small+Tone+Poems"));

        // Assert UI shows expected row
        String tableText = driver.findElement(By.id("resultBody")).getText();
        assertTrue(tableText.contains("Three Small Tone Poems"));
    }

    @Test
    void testSearchByTitlePartialMatch() {
        driver.get("http://localhost:8080/home.html");

        // Type composer
        WebElement composerInput = driver.findElement(By.id("title"));
        // partial match, non-capitalized
        composerInput.sendKeys("tone poems");
        // Click Search
        driver.findElement(By.cssSelector(".btn-success")).click();

        // Wait for results
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("#resultBody tr")));

        // check url
        String currentUrl = driver.getCurrentUrl();
        assertTrue(currentUrl.contains("title=tone+poems"));

        // Assert UI shows expected row
        String tableText = driver.findElement(By.id("resultBody")).getText();
        assertTrue(tableText.contains("Three Small Tone Poems"));
    }

    @Test
    void testCreationStartYear() {
        driver.get("http://localhost:8080/home.html");

        // Type composer
        WebElement composerInput = driver.findElement(By.id("startYear"));
        composerInput.sendKeys("1889");

        // Click Search
        driver.findElement(By.cssSelector(".btn-success")).click();

        // Wait for results
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("#resultBody tr")));

        // check url
        String currentUrl = driver.getCurrentUrl();
        assertTrue(currentUrl.contains("startYear=1889"));

        // check number of rows returned
        List<WebElement> rows = driver.findElements(By.cssSelector("#resultBody tr"));
        int expectedRows = 2;
        assertEquals(expectedRows, rows.size(), "Number of results should match");

        // check contents of each row
        String row1 = rows.get(0).getText();
        assertTrue(row1.contains("The Inextinguishable"));

        String row2 = rows.get(1).getText();
        assertTrue(row2.contains("Three Small Tone Poems"));
    }

    @Test
    void testCreationStartYear2() {
        driver.get("http://localhost:8080/home.html");

        // Type composer
        WebElement composerInput = driver.findElement(By.id("startYear"));
        composerInput.sendKeys("1900");

        // Click Search
        driver.findElement(By.cssSelector(".btn-success")).click();

        // Wait for results
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("#resultBody tr")));

        // check url
        String currentUrl = driver.getCurrentUrl();
        assertTrue(currentUrl.contains("startYear=1900"));

        // check number of rows returned
        List<WebElement> rows = driver.findElements(By.cssSelector("#resultBody tr"));
        int expectedRows = 1;
        assertEquals(expectedRows, rows.size(), "Number of results should match");

        // check contents of each row
        String row1 = rows.get(0).getText();
        assertTrue(row1.contains("The Inextinguishable"));
    }

    @Test
    void testCreationStartYear3() {
        driver.get("http://localhost:8080/home.html");

        // Type composer
        WebElement composerInput = driver.findElement(By.id("startYear"));
        composerInput.sendKeys("1960");

        // Click Search
        driver.findElement(By.cssSelector(".btn-success")).click();

        // Wait for results
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("#resultBody tr")));

        // check url
        String currentUrl = driver.getCurrentUrl();
        assertTrue(currentUrl.contains("startYear=1960"));

        // check number of rows returned
        List<WebElement> rows = driver.findElements(By.cssSelector("#resultBody tr"));
        int expectedRows = 1;
        assertEquals(expectedRows, rows.size(), "Number of results should match");

        // check contents of each row
        String row1 = rows.get(0).getText();
        assertTrue(row1.contains("No results found"));
    }

    @Test
    void testCreationEndYear() {
        driver.get("http://localhost:8080/home.html");

        // Type composer
        WebElement composerInput = driver.findElement(By.id("endYear"));
        composerInput.sendKeys("1960");

        // Click Search
        driver.findElement(By.cssSelector(".btn-success")).click();

        // Wait for results
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("#resultBody tr")));

        // check url
        String currentUrl = driver.getCurrentUrl();
        assertTrue(currentUrl.contains("endYear=1960"));

        // check number of rows returned
        List<WebElement> rows = driver.findElements(By.cssSelector("#resultBody tr"));
        int expectedRows = 2;
        assertEquals(expectedRows, rows.size(), "Number of results should match");

        // check contents of each row
        String row1 = rows.get(0).getText();
        assertTrue(row1.contains("The Inextinguishable"));

        String row2 = rows.get(1).getText();
        assertTrue(row2.contains("Three Small Tone Poems"));
    }

    @Test
    void testCreationEndYear2() {
        driver.get("http://localhost:8080/home.html");

        // Type composer
        WebElement composerInput = driver.findElement(By.id("endYear"));
        composerInput.sendKeys("1900");

        // Click Search
        driver.findElement(By.cssSelector(".btn-success")).click();

        // Wait for results
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("#resultBody tr")));

        // check url
        String currentUrl = driver.getCurrentUrl();
        assertTrue(currentUrl.contains("endYear=1900"));

        // check number of rows returned
        List<WebElement> rows = driver.findElements(By.cssSelector("#resultBody tr"));
        int expectedRows = 1;
        assertEquals(expectedRows, rows.size(), "Number of results should match");

        String row1 = rows.get(0).getText();
        assertTrue(row1.contains("Three Small Tone Poems"));
    }

    @Test
    void testEndYear_NoData() {
        driver.get("http://localhost:8080/home.html");

        // Type composer
        WebElement composerInput = driver.findElement(By.id("endYear"));
        composerInput.sendKeys("1860");

        // Click Search
        driver.findElement(By.cssSelector(".btn-success")).click();

        // Wait for results
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("#resultBody tr")));

        // check url
        String currentUrl = driver.getCurrentUrl();
        assertTrue(currentUrl.contains("endYear=1860"));

        // check number of rows returned
        List<WebElement> rows = driver.findElements(By.cssSelector("#resultBody tr"));
        int expectedRows = 1;
        assertEquals(expectedRows, rows.size(), "Number of results should match");

        // check contents of each row
        String row1 = rows.get(0).getText();
        assertTrue(row1.contains("No results found"));
    }

    @Test
    void testStartAndEndYear() {
        driver.get("http://localhost:8080/home.html");

        // Type start year
        WebElement startYearInput = driver.findElement(By.id("startYear"));
        startYearInput.sendKeys("1914");

        // Type end year
        WebElement endYearInput = driver.findElement(By.id("endYear"));
        endYearInput.sendKeys("1916");

        // Click Search
        driver.findElement(By.cssSelector(".btn-success")).click();

        // Wait for table rows to appear
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("#resultBody tr")));

        // Check URL has both params
        String currentUrl = driver.getCurrentUrl();
        assertTrue(currentUrl.contains("startYear=1914"), "URL should include startYear");
        assertTrue(currentUrl.contains("endYear=1916"), "URL should include endYear");

        // Verify number of rows
        List<WebElement> rows = driver.findElements(By.cssSelector("#resultBody tr"));
        int expectedRows = 1;
        assertEquals(expectedRows, rows.size(), "Number of results should match");

        // Verify contents of the row
        String row1 = rows.get(0).getText();
        assertTrue(row1.contains("The Inextinguishable"));
    }

    @Test
    void testSingleGenre() {
        driver.get("http://localhost:8080/home.html");

        // Select Single
        WebElement checkbox1 = driver.findElement(By.cssSelector("input[name='genre'][value='Orchestral music']"));
        if (!checkbox1.isSelected()) checkbox1.click();

        // Click Search
        driver.findElement(By.cssSelector(".btn-success")).click();

        // Wait for results
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("#resultBody tr")));
        String currentUrl = driver.getCurrentUrl();
        assertTrue(currentUrl.contains("genre=Orchestral+music"));

        // verify result
        List<WebElement> rows = driver.findElements(By.cssSelector("#resultBody tr"));
        int expectedRows = 1;
        assertEquals(expectedRows, rows.size(), "Number of results should match");
        String row1 = rows.get(0).getText();
        assertTrue(row1.contains("Orchestral music"));
    }

    @Test
    void testMultiGenre() {
        driver.get("http://localhost:8080/home.html");

        // Select multiple
        WebElement checkbox1 = driver.findElement(By.cssSelector("input[name='genre'][value='Orchestral music']"));
        WebElement checkbox2 = driver.findElement(By.cssSelector("input[name='genre'][value='Symphony']"));
        if (!checkbox1.isSelected()) checkbox1.click();
        if (!checkbox2.isSelected()) checkbox2.click();

        // Click Search
        driver.findElement(By.cssSelector(".btn-success")).click();

        // Wait for results
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("#resultBody tr")));

        // Verify URL has genre=Concerto
        String currentUrl = driver.getCurrentUrl();
        assertTrue(currentUrl.contains("genre=Symphony&genre=Orchestral+music"));

        // verify result
        List<WebElement> rows = driver.findElements(By.cssSelector("#resultBody tr"));
        int expectedRows = 2;
        assertEquals(expectedRows, rows.size());
        assertTrue(rows.get(0).getText().contains("Symphony"));
        assertTrue(rows.get(1).getText().contains("Orchestral music"));
    }

    // test performance date
    @Test
    void testPerformanceDate() {
        driver.get("http://localhost:8080/home.html");

        // Type composer
        WebElement composerInput = driver.findElement(By.id("performanceDate"));
        composerInput.sendKeys("1946");

        // Click Search
        driver.findElement(By.cssSelector(".btn-success")).click();

        // Wait for results
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("#resultBody tr")));

        // check url
        String currentUrl = driver.getCurrentUrl();
        assertTrue(currentUrl.contains("performanceDate=1946"));

        // check number of rows returned
        List<WebElement> rows = driver.findElements(By.cssSelector("#resultBody tr"));
        int expectedRows = 1;
        assertEquals(expectedRows, rows.size(), "Number of results should match");
    }

    // test performance venue
    @Test
    void testPerformanceVenue() {
        driver.get("http://localhost:8080/home.html");

        // Type composer
        WebElement composerInput = driver.findElement(By.id("performanceVenue"));
        composerInput.sendKeys("Central Hall");

        // Click Search
        driver.findElement(By.cssSelector(".btn-success")).click();

        // Wait for results
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("#resultBody tr")));

        // check url
        String currentUrl = driver.getCurrentUrl();
        assertTrue(currentUrl.contains("performanceVenue=Central+Hall"));

        // check number of rows returned
        List<WebElement> rows = driver.findElements(By.cssSelector("#resultBody tr"));
        int expectedRows = 1;
        assertEquals(expectedRows, rows.size(), "Number of results should match");
        assertTrue(rows.get(0).getText().contains("Delius"));
    }

    // test performance venue
    @Test
    void testPerformancePlace() {
        driver.get("http://localhost:8080/home.html");

        // Type composer
        WebElement composerInput = driver.findElement(By.id("performancePlace"));
        composerInput.sendKeys("Copenhagen");

        // Click Search
        driver.findElement(By.cssSelector(".btn-success")).click();

        // Wait for results
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("#resultBody tr")));

        // check url
        String currentUrl = driver.getCurrentUrl();
        assertTrue(currentUrl.contains("performancePlace=Copenhagen"));

        // check number of rows returned
        List<WebElement> rows = driver.findElements(By.cssSelector("#resultBody tr"));
        int expectedRows = 1;
        assertEquals(expectedRows, rows.size(), "Number of results should match");
        assertTrue(rows.get(0).getText().contains("Carl"));
    }

    @Test
    void testEmptyCriteriaShowsAlert() {
        driver.get("http://localhost:8080/home.html");

        // Click Search without entering anything
        WebElement searchButton = driver.findElement(By.cssSelector(".btn-success"));
        searchButton.click();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());

        // check alert text
        String alertText = alert.getText();
        assertEquals("Please specify at least one search criteria", alertText);

        // Accept alert
        alert.accept();

        // Assert that status message is still "Please specify search criteria"
        String statusMessage = driver.findElement(By.id("statusMessage")).getText();
        assertEquals("Please specify search criteria", statusMessage);
    }

}

