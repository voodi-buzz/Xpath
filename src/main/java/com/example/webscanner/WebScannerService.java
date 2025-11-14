
package com.example.webscanner;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@SuppressWarnings("unchecked")
public class WebScannerService {

    private static final String COLLECT_SCRIPT =
            "function getXPath(el) {"
            + "  if (!el) return '';"
            + "  if (el.id) return '//*[@id=\"" + "' + el.id + '" + "\"]';"
            + "  var parts = [];"
            + "  while (el && el.nodeType === 1) {"
            + "    var tag = el.nodeName.toLowerCase();"
            + "    var sib = el.previousSibling;"
            + "    var nth = 1;"
            + "    while (sib) {"
            + "      if (sib.nodeType === 1 && sib.nodeName.toLowerCase() === tag) nth++;"
            + "      sib = sib.previousSibling;"
            + "    }"
            + "    parts.unshift(tag + (nth > 1 ? '[' + nth + ']' : ''));"
            + "    el = el.parentNode;"
            + "  }"
            + "  return '/' + parts.join('/');"
            + "}"
            + "var all = Array.prototype.slice.call(document.querySelectorAll('*'));"
            + "var limit = Math.min(all.length, 5000);"
            + "var out = [];"
            + "for (var i = 0; i < limit; i++) {"
            + "  var e = all[i];"
            + "  var tag = e.tagName;"
            + "  var id = e.id || '';"
            + "  var cls = e.className || '';"
            + "  var name = e.getAttribute('name') || '';"
            + "  var href = e.href || e.getAttribute('src') || '';"
            + "  var text = (e.innerText || '').trim();"
            + "  if (text.length > 300) text = text.substring(0, 300) + '...';"
            + "  var xpath = getXPath(e);"
            + "  out.push({tag: tag, xpath: xpath, id: id, className: cls, name: name, hrefOrSrc: href, text: text});"
            + "}"
            + "return out;";

    public List<ElementInfo> scan(String url, long waitMillis) throws Exception {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        WebDriver driver = new ChromeDriver(options);

        try {
            driver.get(url);
            Thread.sleep(waitMillis);

            Object raw = ((JavascriptExecutor) driver).executeScript(COLLECT_SCRIPT);

            List<ElementInfo> results = new ArrayList<>();

            if (raw instanceof List) {
                for (Map<String, Object> m : (List<Map<String, Object>>) raw) {
                    results.add(new ElementInfo(
                            safe(m.get("tag")),
                            safe(m.get("xpath")),
                            safe(m.get("id")),
                            safe(m.get("className")),
                            safe(m.get("name")),
                            safe(m.get("hrefOrSrc")),
                            safe(m.get("text"))
                    ));
                }
            }

            return results;
        } finally {
            driver.quit();
        }
    }

    private String safe(Object o){
        return o == null ? "" : String.valueOf(o);
    }
}
