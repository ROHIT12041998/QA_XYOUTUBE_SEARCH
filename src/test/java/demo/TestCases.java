package demo;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.xmlbeans.impl.xb.xsdschema.Public;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.interactions.MoveTargetOutOfBoundsException;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterTest;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.io.File;
import java.io.FileInputStream;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;

import org.testng.annotations.BeforeTest;

import java.util.Set;
import java.util.logging.Level;

import demo.utils.ExcelDataProvider;
// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;

public class TestCases extends ExcelDataProvider{ // Lets us read the data
        ChromeDriver driver;

        /*
         * TODO: Write your tests here with testng @Test annotation.
         * Follow `testCase01` `testCase02`... format or what is provided in
         * instructions
         */
        @Test
        public void testCase01() {
            // 1. Setup Wait (10 second timeout)
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            JavascriptExecutor js = (JavascriptExecutor) driver;

            driver.get("https://www.youtube.com");

            // 2. Click the Menu (using a more stable ID 'guide-button')
            WebElement menu = wait.until(ExpectedConditions.elementToBeClickable(By.id("guide-button")));
            menu.click();

            // 3. Wait for 'About' to exist in the sidebar
            // We use the href because it is more unique than generic text
            WebElement aboutLink = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//a[@href='https://www.youtube.com/about/']")));

            // 4. Scroll to 'About' and click
            // YouTube's sidebar is a scrollable container; JS scroll is the most reliable here
            js.executeScript("arguments[0].scrollIntoView(true);", aboutLink);
            wait.until(ExpectedConditions.elementToBeClickable(aboutLink)).click();

            // 5. Verification
            wait.until(ExpectedConditions.titleContains("About"));
            WebElement header = driver.findElement(By.tagName("h1"));
            System.out.println("Page Header: " + header.getText());
        }
        /*
         * Do not change the provided methods unless necessary, they will help in
         * automation and assessment
         */
        @BeforeTest
        public void startBrowser() {
                System.setProperty("java.util.logging.config.file", "logging.properties");

                // NOT NEEDED FOR SELENIUM MANAGER
                // WebDriverManager.chromedriver().timeout(30).setup();

                ChromeOptions options = new ChromeOptions();
                LoggingPreferences logs = new LoggingPreferences();

                logs.enable(LogType.BROWSER, Level.ALL);
                logs.enable(LogType.DRIVER, Level.ALL);
                options.setCapability("goog:loggingPrefs", logs);
                options.addArguments("--remote-allow-origins=*");

                System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log");

                driver = new ChromeDriver(options);

                driver.manage().window().maximize();
        }

    @Test
    public void testCase02() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        SoftAssert softAssert = new SoftAssert();
        Actions actions = new Actions(driver);

        driver.get("https://www.youtube.com");

        // 1. Open Sidebar Menu
        WebElement menu = wait.until(ExpectedConditions.elementToBeClickable(By.id("guide-button")));
        menu.click();

        // 2. Navigate to Films (Movies)
        // Using title='Films' or title='Movies' depending on region; href is safer:
        WebElement MovieLink = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[@title='Movies']")));
        js.executeScript("arguments[0].scrollIntoView(true);", MovieLink);
        MovieLink.click();

        // 3. Locate the "Top Selling" shelf and its right-arrow button
        // We wait for the shelf to load
        WebElement topSellingShelf = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[contains(text(),'Top selling')]")));

        // 4. Scroll to the extreme right of the shelf
        // We find the 'Next' button for that specific shelf and click it until it's hidden
        WebElement nextButton = driver.findElement(By.xpath("//*[@id=\"right-arrow\"]/ytd-button-renderer/yt-button-shape/button"));

        // Keep looping as long as the button is visible
        while (nextButton.isDisplayed()) {
            nextButton.click();


        }
        WebElement shelf = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//span[contains(text(),'Top selling')]/ancestor::ytd-shelf-renderer")));
// Once the loop condition is false (button is gone),
// the code naturally "continues" to the next lines below.
        System.out.println("Reached the end. Continuing...");
        // 5. Locate ALL movies in that specific shelf
        List<WebElement> movies = shelf.findElements(By.xpath(".//ytd-grid-movie-renderer"));
        WebElement lastMovie = movies.get(movies.size() - 1);

// 6. Get Metadata (Genre)
// This usually returns "Drama • 2013"
        String movieInfo = lastMovie.findElement(By.cssSelector(".grid-movie-renderer-metadata")).getText();

// 7. Get Rating (The Fix)
// We specifically target the badge container at the bottom,
// and we exclude the "Buy or Rent" badge to get the rating (U, U/A, A, etc.)
        WebElement ratingElement = lastMovie.findElement(By.xpath(".//ytd-badge-supported-renderer[contains(@class, 'badges')]//badge-shape[not(contains(., 'Buy'))]//div[@class='yt-badge-shape__text']"));
        String rating = ratingElement.getText();

        System.out.println("Last Movie Info: " + movieInfo);
        System.out.println("Last Movie Rating: " + rating);

// 8. Assertions
        softAssert.assertTrue(rating.contains("A") || rating.contains("U/A") || rating.contains("U"),
                "Expected a valid rating but found: " + rating);

        softAssert.assertTrue(movieInfo.matches(".*(Drama|Comedy|Action|Thriller|Horror|Animation).*"),
                "Genre metadata seems missing: " + movieInfo);

        softAssert.assertAll();
    }

    @Test
    public void testCase03() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        SoftAssert softAssert = new SoftAssert();
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // 1. Navigate to YouTube Music Tab
        driver.get("https://www.youtube.com");
        WebElement menu = wait.until(ExpectedConditions.elementToBeClickable(By.id("guide-button")));
        menu.click();

        WebElement musicLink = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//yt-formatted-string[text()='Music']")));
        musicLink.click();

        // 2. Locate the 1st Section (Shelf)
        // We use a robust XPath to find the first rich shelf container
        WebElement firstShelf = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("(//ytd-rich-shelf-renderer)[2]")));

        // 3. Scroll the shelf to the "Most Right"
        // We find the 'Next' button specifically within this shelf
        while (true) {
            try {
                WebElement nextButton = firstShelf.findElement(By.xpath(".//*[@id='right-arrow']//button"));
                if (nextButton.isDisplayed()) {
                    nextButton.click();
                    Thread.sleep(800); // Wait for the slide animation
                } else {
                    break;
                }
            } catch (Exception e) {
                break; // Button not found or no longer clickable
            }
        }

        // 4. Extract the Last Playlist Info
        // We look for all items in this shelf and pick the last one
        List<WebElement> visiblePlaylists = firstShelf.findElements(By.xpath(".//ytd-rich-item-renderer[not(@hidden)]//yt-lockup-view-model"));
        WebElement mostRightPlaylist = visiblePlaylists.get(visiblePlaylists.size() - 1);

        String name = mostRightPlaylist.findElement(By.xpath(".//a[contains(@class, 'yt-lockup-metadata-view-model__title')]")).getText();
        String countText = mostRightPlaylist.findElement(By.xpath(".//div[contains(@class, 'yt-badge-shape__text')]")).getText();

        int trackCount = Integer.parseInt(countText.replaceAll("[^0-9]", ""));

        System.out.println("Playlist: " + name + " | Tracks: " + trackCount);

        softAssert.assertTrue(trackCount <= 50, "Playlist '" + name + "' exceeds 50 tracks!");
        // Clean string to get integer: "60 songs" -> 60
    }
    @Test
    public void testCase04() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        SoftAssert softAssert = new SoftAssert();
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // 1. Navigate to YouTube
        driver.get("https://www.youtube.com");

        // 2. Open the Guide Menu
        WebElement menu = wait.until(ExpectedConditions.elementToBeClickable(By.id("guide-button")));
        menu.click();

        // 3. Click "Show more" if visible to find the News section
        try {
            WebElement showMore = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//ytd-guide-collapsible-entry-renderer//tp-yt-paper-item[.//yt-formatted-string[text()='Show more']]")));
            showMore.click();
        } catch (Exception e) {
            System.out.println("Show more link not found or already expanded.");
        }

        // 4. Navigate to the News Tab
        WebElement newsLink = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//yt-formatted-string[text()='News']")));
        newsLink.click();

        // 5. Locate and Scroll to "Latest news posts" section
        // We wait for the specific text header to appear
        WebElement sectionHeader = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'Latest news posts')]")));

        // Use 'center' to ensure the header isn't tucked under the top navigation bar
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", sectionHeader);

        // 6. Identify the container (shelf) and the news items
        // ytd-post-renderer is the standard tag for news/community posts
        WebElement newsShelf = sectionHeader.findElement(By.xpath("./ancestor::ytd-rich-section-renderer"));
        List<WebElement> newsItems = newsShelf.findElements(By.xpath(".//ytd-post-renderer"));

        int totalLikes = 0;
        int limit = Math.min(3, newsItems.size());

        System.out.println("--- Extracting first " + limit + " News Posts ---");

        for (int i = 0; i < limit; i++) {
            WebElement item = newsItems.get(i);

            // YouTube News Specific Locators:
            // Title = The Author/Source name
            // Body = The post content (id: home-content-text)
            String title = item.findElement(By.id("author-text")).getText().trim();
            String body = item.findElement(By.id("home-content-text")).getText().trim();

            String likesText = "0";
            try {
                // Selector for the like count text
                likesText = item.findElement(By.id("vote-count-middle")).getText();
            } catch (NoSuchElementException e) {
                // Default remains "0" if no likes element exists
            }

            int likes = parseYouTubeNumbers(likesText);
            totalLikes += likes;

            // Output Results
            System.out.println("Post #" + (i + 1));
            System.out.println("Title: " + title);
            System.out.println("Body: " + (body.length() > 100 ? body.substring(0, 100) + "..." : body));
            System.out.println("Likes: " + likes);
            System.out.println("---------------------------------");
        }

        System.out.println("SUM OF LIKES (First 3): " + totalLikes);

        // Optional Assert: Ensure we actually found posts
        softAssert.assertTrue(newsItems.size() > 0, "No news posts were found in the section!");
        softAssert.assertAll();
    }

    @Test
    public void testCase05() throws Exception {
        long TARGET_VIEWS = 100000000L; // 10 Crore
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Use try-with-resources to ensure the file closes even if an error occurs
        try (FileInputStream file = new FileInputStream(new File("src/test/resources/data.xlsx"));
             Workbook workbook = new XSSFWorkbook(file)) {

            Sheet sheet = workbook.getSheetAt(0);

            // Start 'i' at 1 to skip the header (Row 0 is the 1st row in POI)
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);

                // Skip empty rows
                if (row == null || row.getCell(0) == null) continue;

                String searchTerm = row.getCell(0).getStringCellValue();
                System.out.println("Starting search for: " + searchTerm);

                driver.get("https://www.youtube.com");
                WebElement searchBox = wait.until(ExpectedConditions.elementToBeClickable(By.name("search_query")));
                searchBox.clear();
                searchBox.sendKeys(searchTerm + Keys.ENTER);

                long cumulativeViews = 0;
                Set<String> processedVideoUrls = new HashSet<>();

                while (cumulativeViews < TARGET_VIEWS) {
                    // Wait for results to load
                    wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.xpath("//ytd-video-renderer")));
                    List<WebElement> videos = driver.findElements(By.xpath("//ytd-video-renderer"));

                    for (WebElement video : videos) {
                        try {
                            String videoUrl = video.findElement(By.xpath(".//a[@id='video-title']")).getAttribute("href");

                            if (!processedVideoUrls.contains(videoUrl)) {
                                // YouTube's metadata line structure
                                String viewText = video.findElement(By.xpath(".//*[@id='metadata-line']/span[1]")).getText();

                                long views = parseYouTubeViews(viewText);
                                cumulativeViews += views;
                                processedVideoUrls.add(videoUrl);

                                if (cumulativeViews >= TARGET_VIEWS) break;
                            }
                        } catch (Exception e) {
                            // Skip videos where metadata isn't fully rendered yet
                        }
                    }

                    if (cumulativeViews < TARGET_VIEWS) {
                        js.executeScript("window.scrollBy(0, 2000);");
                        Thread.sleep(2000); // Standard wait for lazy loading
                    }
                }
                System.out.println("Target reached for [" + searchTerm + "]. Total: " + cumulativeViews);
            }
        }
    }

    /**
     * Helper to convert YouTube shorthand numbers (1.2K, 5M) to Integers
     */

    private long parseYouTubeViews(String text) {
        if (text == null || text.isEmpty() || !text.contains("views")) return 0;

        String cleanText = text.replace(" views", "").replace(",", "").toUpperCase();
        try {
            if (cleanText.contains("K")) {
                return (long) (Double.parseDouble(cleanText.replace("K", "")) * 1_000);
            } else if (cleanText.contains("M")) {
                return (long) (Double.parseDouble(cleanText.replace("M", "")) * 1_000_000);
            } else if (cleanText.contains("B")) {
                return (long) (Double.parseDouble(cleanText.replace("B", "")) * 1_000_000_000);
            }
            return Long.parseLong(cleanText.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return 0;
        }
    }
    private int parseYouTubeNumbers(String text) {
        if (text == null || text.isBlank() || text.equalsIgnoreCase("like")) {
            return 0;
        }

        // Clean string: "1.2K likes" -> "1.2K"
        String cleanedText = text.toUpperCase().split(" ")[0].replace(",", "");

        try {
            if (cleanedText.contains("K")) {
                return (int) (Double.parseDouble(cleanedText.replace("K", "")) * 1000);
            } else if (cleanedText.contains("M")) {
                return (int) (Double.parseDouble(cleanedText.replace("M", "")) * 1000000);
            }
            return Integer.parseInt(cleanedText.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return 0;
        }
    }

        @AfterTest
        public void endTest() {
                driver.close();
                driver.quit();

        }
}