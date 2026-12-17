package uvm;

import java.nio.file.Path;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/** Parses the actual output XML independently of the dump writer. */
final class DumpChecks {
    private DumpChecks() {
    }

    /** Checks the dump range, order, count and every unsigned value. */
    static void matches(Path path, int start, long... expected)
            throws Exception {
        Element root = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder().parse(path.toFile()).getDocumentElement();
        Checks.equal("memory", root.getTagName(), "Root element");
        Checks.equal(Integer.toString(start), root.getAttribute("start"),
                "Start address");
        Checks.equal(Integer.toString(start + expected.length - 1),
                root.getAttribute("end"), "End address");
        Checks.equal(Integer.toString(Integer.SIZE),
                root.getAttribute("cellBits"), "Cell width");
        NodeList cells = root.getElementsByTagName("cell");
        Checks.equal(expected.length, cells.getLength(), "Cell count");
        for (int index = 0; index < expected.length; index++) {
            Element cell = (Element) cells.item(index);
            Checks.equal(start + index,
                    Integer.parseInt(cell.getAttribute("address")), "Address");
            Checks.equal(expected[index],
                    Long.parseLong(cell.getAttribute("value")), "Value");
            Checks.equal(String.format("0x%08X", expected[index]),
                    cell.getAttribute("hex"), "Hexadecimal value");
        }
    }
}
