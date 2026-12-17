package uvm;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

/** Writes an inclusive memory range to UTF-8 XML. */
public final class MemoryDump {
    private MemoryDump() {
    }

    /** Checks the range and writes both addresses and unsigned cell values. */
    public static void save(Memory memory, Path output, int start, int end)
            throws IOException {
        validateRange(start, end);
        Files.createDirectories(output.toAbsolutePath().getParent());
        try (OutputStream stream = Files.newOutputStream(output)) {
            XMLStreamWriter writer = XMLOutputFactory.newFactory()
                    .createXMLStreamWriter(stream, "UTF-8");
            try {
                writeDocument(writer, memory, start, end);
            } finally {
                writer.close();
            }
        } catch (XMLStreamException error) {
            throw new IOException("Cannot write XML", error);
        }
    }

    /** Validates the requested inclusive interval before execution. */
    public static void validateRange(int start, int end) {
        Memory.checkAddress(start);
        Memory.checkAddress(end);
        if (start > end) {
            throw new IllegalArgumentException("Range start is after end");
        }
    }

    /** Emits the XML document with one element per memory address. */
    private static void writeDocument(XMLStreamWriter writer, Memory memory,
                                      int start, int end)
            throws XMLStreamException {
        writer.writeStartDocument("UTF-8", "1.0");
        writer.writeCharacters("\n");
        writer.writeStartElement("memory");
        writer.writeAttribute("start", Integer.toString(start));
        writer.writeAttribute("end", Integer.toString(end));
        writer.writeAttribute("cellBits", Integer.toString(Memory.CELL_BITS));
        for (int address = start; address <= end; address++) {
            writeCell(writer, address, memory.read(address));
        }
        writer.writeCharacters("\n");
        writer.writeEndElement();
        writer.writeCharacters("\n");
        writer.writeEndDocument();
    }

    /** Emits a cell as an unsigned decimal and hexadecimal value. */
    private static void writeCell(XMLStreamWriter writer, int address,
                                  int value) throws XMLStreamException {
        writer.writeCharacters("\n  ");
        writer.writeEmptyElement("cell");
        writer.writeAttribute("address", Integer.toString(address));
        writer.writeAttribute("value", Integer.toUnsignedString(value));
        writer.writeAttribute("hex", String.format("0x%08X", value));
    }
}
