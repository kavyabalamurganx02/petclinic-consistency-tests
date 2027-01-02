package com.portfolio.petclinic.pages;

import com.portfolio.petclinic.config.ConfigReader;
import com.portfolio.petclinic.models.Owner;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Quotes;

import java.util.List;

/**
 * The owners table.
 */
public class OwnerListPage extends BasePage {

    private static final By OWNERS_TABLE = By.id("ownersTable");
    private static final By OWNER_NAMES = By.cssSelector("#ownersTable td.ownerFullName");
    private static final By SEARCH_FIELD = By.cssSelector("#search-owner-form #lastName");
    private static final By FIND_OWNER_BUTTON = By.cssSelector("#search-owner-form button[type='submit']");
    private static final By NO_OWNERS_MESSAGE =
            By.xpath("//div[starts-with(normalize-space(text()),'No owners with LastName')]");

    public OwnerListPage(WebDriver driver) {
        super(driver);
        // The table only exists on this page, so seeing it means the list has loaded.
        waitForVisible(OWNERS_TABLE);
    }

    /** Goes straight to the list of all owners. */
    @Step("UI: open the owner list")
    public static OwnerListPage open(WebDriver driver) {
        driver.get(ConfigReader.get("ui.base.url") + "/owners");
        return new OwnerListPage(driver);
    }

    /** Types into the search box and presses "Find Owner". The result arrives a moment later. */
    @Step("UI: search for \"{text}\"")
    public OwnerListPage search(String text) {
        type(SEARCH_FIELD, text);
        click(FIND_OWNER_BUTTON);
        return this;
    }

    /**
     * Waits until the table holds only owners whose last name starts with the text, and returns
     * their full names. Our test owners have no space in the first name, so " " + text marks
     * the start of the last name.
     */
    @Step("UI: wait for owners named \"{lastNameStart}...\"")
    public List<String> waitForNamesStartingWith(String lastNameStart) {
        // Angular may replace the rows while they are being read; then simply read them again.
        return wait.ignoring(StaleElementReferenceException.class).until(d -> {
            List<String> names = d.findElements(OWNER_NAMES).stream().map(WebElement::getText).toList();
            boolean searchIsDone = !names.isEmpty()
                    && names.stream().allMatch(name -> name.contains(" " + lastNameStart));
            return searchIsDone ? names : null;   // null means: keep waiting
        });
    }

    /** The "No owners with LastName starting with ..." text. Fails if it does not appear. */
    @Step("UI: read the \"No owners\" message")
    public String getNoOwnersMessage() {
        return textOf(NO_OWNERS_MESSAGE);
    }

    /** Looks at the loaded table once. All rows appear together, so no extra wait is needed. */
    @Step("UI: is \"{lastName}\" in the list?")
    public boolean hasOwner(String lastName) {
        return !driver.findElements(rowOf(lastName)).isEmpty();
    }

    /** Scrolls the list until this owner is on the screen, for anyone watching and for screenshots. */
    @Step("UI: scroll to the owner \"{lastName}\"")
    public void scrollToOwner(String lastName) {
        scrollTo(waitForVisible(rowOf(lastName)));
    }

    /**
     * Reads the table row of the owner with this last name (our test data has unique last names).
     */
    @Step("UI: read the table row of \"{lastName}\"")
    public Owner readOwnerRow(String lastName) {
        WebElement row = waitForVisible(rowOf(lastName));
        List<WebElement> cells = row.findElements(By.xpath("./td"));

        String[] fullName = cells.get(0).getText().split(" ", 2);
        Owner owner = new Owner();
        owner.setFirstName(fullName[0]);
        owner.setLastName(fullName[1]);
        owner.setAddress(cells.get(1).getText());
        owner.setCity(cells.get(2).getText());
        owner.setTelephone(cells.get(3).getText());
        return owner;
    }

    @Step("UI: open the owner \"{lastName}\"")
    public OwnerDetailPage openOwner(String lastName) {
        click(By.xpath(rowXpath(lastName) + "/td[contains(@class,'ownerFullName')]/a"));
        return new OwnerDetailPage(driver);
    }

    private By rowOf(String lastName) {
        return By.xpath(rowXpath(lastName));
    }

    /** Quotes.escape keeps the XPath valid when a name contains an apostrophe, e.g. O'Neil. */
    private String rowXpath(String lastName) {
        return "//div[@id='ownersTable']//tbody/tr"
                + "[td[contains(@class,'ownerFullName')]/a[contains(normalize-space(.)," + Quotes.escape(lastName) + ")]]";
    }
}