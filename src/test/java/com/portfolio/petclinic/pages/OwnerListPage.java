package com.portfolio.petclinic.pages;

import com.portfolio.petclinic.config.ConfigReader;
import com.portfolio.petclinic.models.Owner;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Quotes;

import java.util.List;

/**
 * The owners table.
 */
public class OwnerListPage extends BasePage {

    private static final By OWNERS_TABLE = By.id("ownersTable");

    public OwnerListPage(WebDriver driver) {
        super(driver);
        // The table only exists on this page, so seeing it means the list has loaded.
        waitForVisible(OWNERS_TABLE);
    }

    /** Goes straight to the list of all owners. */
    public static OwnerListPage open(WebDriver driver) {
        driver.get(ConfigReader.get("ui.base.url") + "/owners");
        return new OwnerListPage(driver);
    }

    /** Looks at the loaded table once. All rows appear together, so no extra wait is needed. */
    public boolean hasOwner(String lastName) {
        return !driver.findElements(rowOf(lastName)).isEmpty();
    }

    /**
     * Reads the table row of the owner with this last name (our test data has unique last names).
     */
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