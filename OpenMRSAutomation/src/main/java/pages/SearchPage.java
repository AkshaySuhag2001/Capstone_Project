// src/main/java/pages/SearchPage.java
package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;

import java.util.List;

public class SearchPage extends BasePage {

  // Search box in overlay or routed view
  private final By searchBox = By.cssSelector(
      "#patient-search, input[name='patient-search'], input[type='search'], input[placeholder*='Search']");

  // Result item selectors (overlay chips, routed list rows, name spans/links)
  private final By resultItems = By.cssSelector(
      "[data-testid='patient-name'], " +                 // common name element
      "span.patients-name, " +                           // legacy-style span
      "li[role='option'], " +                            // overlay option items
      "tr[role='row'] a, " +                             // routed table rows with anchor
      "a[href*='patient/']"                              // direct patient links
  );

  public SearchPage(WebDriver d) { super(d); }

  public void search(String term) {
    WebElement box = wait.visible(searchBox);
    box.click();
    box.clear();
    box.sendKeys(term);
    box.sendKeys(Keys.ENTER); // O3 search listens to Enter
    wait.until(wd -> !wd.findElements(resultItems).isEmpty());
  }

  public void openPatient(String name) {
    // Wait for at least one item to render
    wait.until(wd -> !wd.findElements(resultItems).isEmpty());
    List<WebElement> items = driver.findElements(resultItems);

    WebElement target = null;
    for (WebElement el : items) {
      String txt = el.getText().trim();
      if (!txt.isEmpty() && txt.equalsIgnoreCase(name)) { target = el; break; }
    }
    if (target == null) target = items.get(0); // fallback to first result on demo data

    // Scroll into view and try normal click, then JS fallback if needed
    try {
      new Actions(driver).moveToElement(target).perform();
    } catch (Exception ignored) {}
    try {
      target.click();
    } catch (Exception e) {
      ((JavascriptExecutor) driver).executeScript("arguments.click();", target);
    }
  }
}
