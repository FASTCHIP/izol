package io.github.fastchip.izol;

import java.io.File;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.Test;
import org.w3c.dom.Element;
import static org.junit.Assert.*;

public class ExampleUnitTest {
    @Test public void localizedResourcesCannotBlankAdminOrAppLabel() throws Exception {
        File base = new File("src/main/res");
        File[] dirs = base.listFiles(f -> f.isDirectory() && f.getName().startsWith("values"));
        assertNotNull(dirs);
        int labels = 0;
        for (File dir : dirs) {
            for (File file : dir.listFiles(f -> f.getName().endsWith(".xml"))) {
                org.w3c.dom.NodeList list = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                        .parse(file).getElementsByTagName("string");
                for (int i = 0; i < list.getLength(); i++) {
                    Element s = (Element) list.item(i);
                    String name = s.getAttribute("name");
                    if (name.equals("app_name") || name.equals("device_admin_label")) {
                        assertEquals(file.toString(), "values", dir.getName());
                        assertEquals("izol", s.getTextContent().trim());
                        labels++;
                    }
                }
            }
        }
        assertEquals(2, labels);
    }
}
