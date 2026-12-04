/**
 * Selenium tests for the JSF pages (Assignment 2, Testing).
 * Selenium drives a real Google Chrome browser from Java: it opens the
 * pages of the RUNNING application, types into the fields, clicks the
 * links and then checks what the page shows, like a person would.
 * Unlike BouncerTest (one class, no server), these tests check the whole
 * application: JSF pages, BouncerController, validation, the database
 * and the security rules in web.xml.
 *
 * Before running:
 *   1. The application is deployed and running on GlassFish (NetBeans Run).
 *   2. Google Chrome is installed. The first run needs internet: Selenium
 *      Manager downloads the chromedriver that matches Chrome.
 * Run (in the project folder):
 *   mvn test -Dselenium=true -Dtest=BouncerJsfSeleniumTest
 * Options: -Dapp.url=http://host:port/bouncer-ayham  -Dheadless=true
 *
 * Without -Dselenium=true every test here is SKIPPED, so "Clean and
 * Build" never fails on a computer without Chrome or without the server.
 *
 * Login: the pages use Basic authentication, so the user and password
 * are put in the URL (http://user:password@localhost:8080/...). Chrome then
 * sends them in the Authorization header of every request of that test.
 * Each test gets a NEW Chrome, so the login of one test never leaks into
 * another test.
 *
 * Test users (created by StartupData): jsfuser/jsf123 (JSFGroup),
 * apiuser/api123 (APIGroup).
 *
 * @author Sabit Naim
 */
package cst8218.alma0260.bouncergame.presentation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

// Runs only with -Dselenium=true (see the comment at the top).
@EnabledIfSystemProperty(named = "selenium", matches = "true")
public class BouncerJsfSeleniumTest {

    /** Base URL of the deployed application, without the user and password. */
    private static final String APP_URL =
            System.getProperty("app.url", "http://localhost:8080/bouncer-ayham");

    /** Paths of the JSF pages that the tests open. */
    private static final String INDEX_PAGE = "/faces/index.xhtml";
    private static final String LIST_PAGE = "/faces/bouncer/bouncer/List.xhtml";
    private static final String CREATE_PAGE = "/faces/bouncer/bouncer/Create.xhtml";

    /** The browser used by one test (a new one for every test). */
    private WebDriver driver;

    /** Waits up to 10 seconds for a page or an element to appear. */
    private WebDriverWait wait;

    /** Starts a new Chrome window before each test. */
    @BeforeEach
    public void startChrome() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(System.getProperty("headless", "false"))) {
            options.addArguments("--headless=new");
        }
        // Always start with English, so the texts checked below are known.
        options.addArguments("--lang=en-US");
        options.setExperimentalOption("prefs",
                java.util.Map.of("intl.accept_languages", "en-US,en"));
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    /** Closes Chrome after each test, even when the test failed. */
    @AfterEach
    public void closeChrome() {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * Builds the full URL of a page. With a user, the user name and
     * password are added in front of the host, which logs in with Basic
     * authentication. Without a user (null) no login is sent.
     *
     * @param user     user name, or null for no login
     * @param password password of the user
     * @param path     page path, for example /faces/index.xhtml
     * @return the URL to open in Chrome
     */
    private static String url(String user, String password, String path) {
        if (user == null) {
            return APP_URL + path;
        }
        // http://localhost:8080/... -> http://user:password@localhost:8080/...
        return APP_URL.replaceFirst("://", "://" + user + ":" + password + "@") + path;
    }

    /**
     * Finds an input field of the Create page by the id given in
     * Create.xhtml. JSF adds the form id in front (for example
     * j_idt7:y), so the CSS selector looks for an id that ENDS with ":y".
     */
    private WebElement field(String id) {
        return driver.findElement(By.cssSelector("input[id$=':" + id + "']"));
    }

    /**
     * Fills the 4 fields of the Create page, clicks the Save link and
     * waits until the page comes back with a message.
     *
     * @return the text of the message panel (success or error message)
     */
    private String fillCreateFormAndSave(String x, String y, String size, String ySpeed) {
        field("x").clear();
        field("x").sendKeys(x);
        field("y").clear();
        field("y").sendKeys(y);
        field("size").clear();
        field("size").sendKeys(size);
        field("ySpeed").clear();
        field("ySpeed").sendKeys(ySpeed);
        // The first link of the form is the Save link (h:commandLink).
        driver.findElement(By.cssSelector("form a")).click();
        By messages = By.cssSelector("[id$='messagePanel'] table");
        wait.until(ExpectedConditions.visibilityOfElementLocated(messages));
        return driver.findElement(By.cssSelector("[id$='messagePanel']")).getText();
    }

    /**
     * The home page must open WITHOUT a login (spec: "Other users ... can
     * access the JSF index page") and must link to the Bouncer list.
     */
    @Test
    @DisplayName("Index page is public and links to the Bouncer list")
    public void indexPageIsPublic() {
        driver.get(url(null, null, INDEX_PAGE));

        // No 401/403 error page: the page has the link to the list page.
        List<WebElement> listLinks =
                driver.findElements(By.cssSelector("a[href*='bouncer/bouncer/List']"));
        assertFalse(listLinks.isEmpty(), "the index page should link to the Bouncer list");
        assertFalse(driver.getPageSource().contains("HTTP Status 401"),
                "the index page must not ask for a login");
    }

    /**
     * A JSFGroup user creates a Bouncer with valid values. The controller
     * saves it in the database and shows the success message from
     * Bundle.properties ("Bouncer was successfully created.").
     */
    @Test
    @DisplayName("jsfuser can create a Bouncer on the Create page")
    public void jsfUserCanCreateBouncer() {
        driver.get(url("jsfuser", "jsf123", CREATE_PAGE));

        String message = fillCreateFormAndSave("150", "40", "25", "3");

        assertTrue(message.contains("Bouncer was successfully created."),
                "expected the success message but the page showed: " + message);
    }

    /**
     * Validation on the JSF page: y must be between 0 and 500 (@Max on
     * Bouncer.y). With y = 600 the page must show the error and save
     * nothing, so the number of Bouncers on the List page stays the same.
     */
    @Test
    @DisplayName("Out of range y (600) is rejected with an error message")
    public void outOfRangeValueIsRejected() {
        // Count the Bouncers before the try ("1..3/3" -> 3).
        int before = countBouncers();

        driver.get(url("jsfuser", "jsf123", CREATE_PAGE));
        String message = fillCreateFormAndSave("100", "600", "20", "0");

        assertTrue(message.contains("y must be between 0 and 500"),
                "expected the validation message but the page showed: " + message);
        assertEquals(before, countBouncers(), "an invalid Bouncer must not be saved");
    }

    /**
     * Authorization: apiuser is in APIGroup, which may use only the REST
     * API. Opening the JSF CRUD pages must give 403 Forbidden (logged in,
     * but the wrong group), not the list of Bouncers.
     */
    @Test
    @DisplayName("apiuser (APIGroup) gets 403 on the JSF pages")
    public void apiUserCannotOpenJsfPages() {
        driver.get(url("apiuser", "api123", LIST_PAGE));

        String page = driver.getPageSource();
        assertTrue(page.contains("403") || page.contains("Forbidden"),
                "APIGroup must get 403 Forbidden on the JSF pages");
        // List.xhtml puts its table in a form with class jsfcrud_list_form.
        assertTrue(driver.findElements(By.cssSelector("form.jsfcrud_list_form")).isEmpty(),
                "the Bouncer list must not be shown");
    }

    /**
     * Internationalization: choose French in the language selector of the
     * index page, then open the Create page; its texts must come from
     * Bundle_fr.properties (Save link = "Enregistrer").
     * The language selector is the React/French part of the project; if
     * it is not in this build yet the test is skipped, not failed.
     */
    @Test
    @DisplayName("Create page is in French after choosing Francais on the index page")
    public void createPageIsInFrenchAfterChoosingFrench() {
        // The chosen language is kept in the HTTP session (session cookie),
        // and the same Chrome opens the Create page below, so it is kept.
        driver.get(url(null, null, INDEX_PAGE));

        List<WebElement> selectors = driver.findElements(By.tagName("select"));
        assumeFalse(selectors.isEmpty(), "no language selector on the index page in this build");

        // Choose the option whose value or text is French.
        Select language = new Select(selectors.get(0));
        WebElement french = language.getOptions().stream()
                .filter(o -> o.getAttribute("value").startsWith("fr")
                        || o.getText().toLowerCase().startsWith("fran"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("the language selector has no French option"));
        language.selectByVisibleText(french.getText());

        // Some selectors change the page by themselves (onchange submit);
        // others need a button. Click a submit button if there is one.
        List<WebElement> buttons = driver.findElements(
                By.cssSelector("input[type='submit'], button"));
        if (!buttons.isEmpty()) {
            buttons.get(0).click();
        }
        wait.until(ExpectedConditions.stalenessOf(selectors.get(0)));

        driver.get(url("jsfuser", "jsf123", CREATE_PAGE));
        String page = driver.findElement(By.tagName("body")).getText();
        assertTrue(page.contains("Enregistrer"),
                "the Create page should show the French Save link: " + page);
    }

    /**
     * Opens the List page as jsfuser and reads the total number of
     * Bouncers from the pagination text "first..last/total".
     *
     * @return number of Bouncers in the database (0 if the list is empty)
     */
    private int countBouncers() {
        driver.get(url("jsfuser", "jsf123", LIST_PAGE));
        String body = driver.findElement(By.tagName("body")).getText();
        java.util.regex.Matcher m =
                java.util.regex.Pattern.compile("\\d+\\.\\.\\d+/(\\d+)").matcher(body);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }
}
