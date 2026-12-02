import java.io.File;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/** Prints the mutants that the tests did not kill, from the PIT XML report. */
public class Survivors {

  public static void main(String[] args) throws Exception {
    NodeList mutations =
        DocumentBuilderFactory.newInstance()
            .newDocumentBuilder()
            .parse(new File(args[0]))
            .getElementsByTagName("mutation");
    for (int i = 0; i < mutations.getLength(); i++) {
      Element m = (Element) mutations.item(i);
      String status = m.getAttribute("status");
      if (status.equals("SURVIVED") || status.equals("NO_COVERAGE")) {
        System.err.printf(
            "  %s at %s.%s (line %s): %s%n",
            status, text(m, "mutatedClass"), text(m, "mutatedMethod"), text(m, "lineNumber"),
            text(m, "description"));
      }
    }
    System.err.println(
        "Fix: each line above is a change to the code that no test detects."
            + " Add a test that fails for that change. Do not change the threshold.");
  }

  private static String text(Element mutation, String tag) {
    return mutation.getElementsByTagName(tag).item(0).getTextContent();
  }
}
