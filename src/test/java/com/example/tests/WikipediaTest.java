package com.example.tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

class WikipediaTest {
    private WebDriver driver;
    private WebDriverWait wait;
    private static final String BASE_URL = "https://pl.wikipedia.org";

    private static final By SEARCH_INPUT = By.className("cdx-text-input__input");
    private static final By FIRST_HEADING = By.className("mw-page-title-main");
    private static final By SEARCH_SUGGESTIONS = By.className("cdx-menu");
    private static final By CONTENT = By.id("content");
    private static final By TOC = By.id("vector-toc");
    private static final By BODY_CONTENT = By.id("bodyContent");
    private static final By IMAGE = By.cssSelector("img.mw-file-element");
    private static final By REFERENCES = By.id("Linki_zewnętrzne");
    private static final By BIBLIOGRAPHY = By.id("Bibliografia");

    @BeforeEach
    void setUp() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get(BASE_URL);
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @DisplayName("Powinno wyświetlić pole wyszukiwania na stronie głównej")
    void shouldDisplaySearchBoxOnMainPage() {
        // Act
        WebElement searchInput = wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_INPUT));

        // Assert
        assertThat(searchInput.isDisplayed()).isTrue();
    }

    @Test
    @DisplayName("Powinno przekierować do artykułu po wyszukaniu istniejącego hasła (Java)")
    void shouldRedirectToArticlePageWhenSearchingExistingArticle() {
        // Act
        driver.findElement(SEARCH_INPUT).sendKeys("Java");
        driver.findElement(SEARCH_INPUT).sendKeys(Keys.ENTER);

        // Assert
        wait.until(ExpectedConditions.urlContains("/wiki/Java"));
        assertThat(driver.getCurrentUrl()).contains("/wiki/Java");
    }

    @Test
    @DisplayName("Tytuł artykułu powinien zawierać wyszukiwaną frazę (Java)")
    void shouldArticleTitleContainSearchedPhrase() {
        // Act
        driver.findElement(SEARCH_INPUT).sendKeys("Java");
        driver.findElement(SEARCH_INPUT).sendKeys(Keys.ENTER);

        // Assert
        WebElement heading = wait.until(ExpectedConditions.visibilityOfElementLocated(FIRST_HEADING));
        assertThat(heading.getText()).containsIgnoringCase("Java");
    }

    @Test
    @DisplayName("Powinno wyświetlać podpowiedzi podczas wpisywania w pole wyszukiwania")
    void shouldDisplaySearchSuggestionsWhenTypingInSearchBox() {
        // Act
        driver.findElement(SEARCH_INPUT).sendKeys("Java");

        // Assert
        WebElement suggestions = wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_SUGGESTIONS));
        assertThat(suggestions.isDisplayed()).isTrue();
    }

    @Test
    @DisplayName("Powinno zmienić URL po kliknięciu linku w artykule")
    void shouldChangeUrlWhenClickingLinkInArticle() {
        // Arrange
        driver.findElement(SEARCH_INPUT).sendKeys("Java");
        driver.findElement(SEARCH_INPUT).sendKeys(Keys.ENTER);
        wait.until(ExpectedConditions.visibilityOfElementLocated(CONTENT));
        String originalUrl = driver.getCurrentUrl();

        // Act
        WebElement firstLink = driver.findElement(By.cssSelector("#mw-content-text p a"));
        String linkHref = firstLink.getAttribute("href");
        firstLink.click();

        // Assert
        wait.until(ExpectedConditions.not(ExpectedConditions.urlToBe(originalUrl)));
        assertThat(driver.getCurrentUrl()).isEqualTo(linkHref);
    }

    @Test
    @DisplayName("Powinno wyświetlić spis treści w długim artykule")
    void shouldDisplayTableOfContentsInLongArticle() {
        // Act
        driver.findElement(SEARCH_INPUT).sendKeys("Programowanie komputerów");
        driver.findElement(SEARCH_INPUT).sendKeys(Keys.ENTER);

        // Assert
        WebElement toc = wait.until(ExpectedConditions.visibilityOfElementLocated(TOC));
        assertThat(toc.isDisplayed()).isTrue();
    }

    @Test
    @DisplayName("Nagłówek artykułu powinien odpowiadać wyszukiwanej frazie")
    void shouldArticleHeaderMatchSearchedPhrase() {
        // Act
        driver.findElement(SEARCH_INPUT).sendKeys("Sztuczna inteligencja");
        driver.findElement(SEARCH_INPUT).sendKeys(Keys.ENTER);

        // Assert
        WebElement heading = wait.until(ExpectedConditions.visibilityOfElementLocated(FIRST_HEADING));
        assertThat(heading.getText()).isEqualTo("Sztuczna inteligencja");
    }

    @Test
    @DisplayName("Artykuł powinien zawierać co najmniej jeden obrazek")
    void shouldArticleContainAtLeastOneImage() {
        // Act
        driver.findElement(SEARCH_INPUT).sendKeys("Kot domowy");
        driver.findElement(SEARCH_INPUT).sendKeys(Keys.ENTER);
        wait.until(ExpectedConditions.visibilityOfElementLocated(BODY_CONTENT));

        // Assert
        List<WebElement> images = driver.findElements(IMAGE);
        assertThat(images).isNotEmpty();
    }

    @Test
    @DisplayName("Artykuł powinien zawierać sekcję 'Przypisy' lub 'Bibliografia'")
    void shouldArticleContainReferencesOrBibliographySection() {
        // Act
        driver.findElement(SEARCH_INPUT).sendKeys("Historia Polski");
        driver.findElement(SEARCH_INPUT).sendKeys(Keys.ENTER);
        wait.until(ExpectedConditions.visibilityOfElementLocated(BODY_CONTENT));

        // Assert
        List<WebElement> references = driver.findElements(REFERENCES);
        List<WebElement> bibliography = driver.findElements(BIBLIOGRAPHY);
        assertThat(references.isEmpty() && bibliography.isEmpty()).isFalse();
    }
}