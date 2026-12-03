import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * CRAP sensor. Reads a JaCoCo XML report and fails when a method is over the threshold.
 *
 * <p>CRAP(m) = comp(m)^2 * (1 - cov(m))^3 + comp(m) (Savoia and Evans, 2007). comp is the
 * cyclomatic complexity from JaCoCo. cov is the lower of instruction and branch coverage.
 *
 * <p>Usage: java scripts/Crap.java target/site/jacoco/jacoco.xml 8
 */
public class Crap {

  record Score(String method, int complexity, double coverage, double crap) {}

  public static void main(String[] args) throws Exception {
    File report = new File(args[0]);
    double threshold = Double.parseDouble(args[1]);
    if (!report.isFile()) {
      System.err.println("CRAP: no JaCoCo report at " + report + ". Run the tests first.");
      System.exit(2);
    }

    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
    factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
    NodeList methods = factory.newDocumentBuilder().parse(report).getElementsByTagName("method");

    List<Score> offenders = new ArrayList<>();
    double worst = 0;
    for (int i = 0; i < methods.getLength(); i++) {
      Score score = score((Element) methods.item(i));
      worst = Math.max(worst, score.crap());
      if (score.crap() > threshold) {
        offenders.add(score);
      }
    }

    if (offenders.isEmpty()) {
      System.out.printf(
          Locale.ROOT, "CRAP: OK. %d methods, worst score %.1f, threshold %.1f%n",
          methods.getLength(), worst, threshold);
      return;
    }
    System.err.printf(Locale.ROOT, "CRAP: FAILED. Threshold is %.1f.%n", threshold);
    for (Score s : offenders) {
      System.err.printf(
          Locale.ROOT, "  %s: CRAP %.1f (complexity %d, coverage %.0f%%)%n",
          s.method(), s.crap(), s.complexity(), s.coverage() * 100);
    }
    System.err.println(
        "Fix: make the method simpler (extract methods with intention-revealing names)"
            + " or cover its branches with tests. Do not change the threshold.");
    System.exit(1);
  }

  private static Score score(Element method) {
    String owner = ((Element) method.getParentNode()).getAttribute("name").replace('/', '.');
    int[] complexity = counter(method, "COMPLEXITY");
    double coverage = Math.min(ratio(counter(method, "INSTRUCTION")), ratio(counter(method, "BRANCH")));
    int comp = complexity[0] + complexity[1];
    double crap = comp * comp * Math.pow(1 - coverage, 3) + comp;
    return new Score(owner + "." + method.getAttribute("name"), comp, coverage, crap);
  }

  /** Returns {missed, covered}, or null when the method has no counter of this type. */
  private static int[] counter(Element method, String type) {
    for (Node n = method.getFirstChild(); n != null; n = n.getNextSibling()) {
      if (n instanceof Element e && type.equals(e.getAttribute("type"))) {
        return new int[] {
          Integer.parseInt(e.getAttribute("missed")), Integer.parseInt(e.getAttribute("covered"))
        };
      }
    }
    return null;
  }

  private static double ratio(int[] counter) {
    if (counter == null || counter[0] + counter[1] == 0) {
      return 1.0;
    }
    return (double) counter[1] / (counter[0] + counter[1]);
  }
}
