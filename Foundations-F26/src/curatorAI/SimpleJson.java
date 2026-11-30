package curatorAI;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*******
 * <p> Title: SimpleJson Class. </p>
 *
 * <p> Description: A small JSON reader and string quoter, so the Groq assistant can build its
 * requests and read the replies without adding a JSON library to the Eclipse build path. </p>
 *
 * <p> {@link #parse(String)} returns a {@code Map<String, Object>} for an object, a
 * {@code List<Object>} for an array, a String, a Double, a Boolean, or null. </p>
 *
 * <p> Copyright: Cardin Nguyen © 2026 </p>
 *
 * @author Cardin Nguyen
 *
 * @version 1.00	2026-11-28 Initial version for the TP4 Curator epics
 */
public class SimpleJson {

	/** The text being parsed. */
	private final String s;

	/** The current position in the text. */
	private int pos = 0;

	/**
	 * Creates a parser for one piece of text.
	 *
	 * @param s	the JSON text to parse
	 */
	private SimpleJson(String s) { this.s = s; }

	/**
	 * <p> Method: parse(String json) </p>
	 *
	 * @param json	the JSON text
	 *
	 * @return the parsed value
	 *
	 * @throws IllegalArgumentException	if the text is not valid JSON
	 */
	public static Object parse(String json) {
		if (json == null) {
			throw new IllegalArgumentException("No JSON to parse.");
		}
		SimpleJson p = new SimpleJson(json);
		p.skipSpaces();
		Object value = p.readValue();
		p.skipSpaces();
		if (p.pos != p.s.length()) {
			throw p.error("Unexpected text after the JSON value");
		}
		return value;
	}

	/**
	 * <p> Method: quote(String text) </p>
	 *
	 * <p> Description: Turns text into a JSON string literal, escaping quotes, backslashes, and
	 * control characters, so lesson text can be put safely into a request. </p>
	 *
	 * @param text	the text to quote (null becomes "")
	 *
	 * @return the JSON string literal, including the surrounding quotes
	 */
	public static String quote(String text) {
		StringBuilder sb = new StringBuilder("\"");
		if (text != null) {
			for (char c : text.toCharArray()) {
				switch (c) {
				case '"': sb.append("\\\""); break;
				case '\\': sb.append("\\\\"); break;
				case '\n': sb.append("\\n"); break;
				case '\r': sb.append("\\r"); break;
				case '\t': sb.append("\\t"); break;
				case '\b': sb.append("\\b"); break;
				case '\f': sb.append("\\f"); break;
				default:
					if (c < 0x20) {
						sb.append(String.format("\\u%04x", (int) c));
					} else {
						sb.append(c);
					}
				}
			}
		}
		return sb.append('"').toString();
	}

	/**
	 * Reads the value at the current position.
	 *
	 * @return the value
	 */
	private Object readValue() {
		if (pos >= s.length()) {
			throw error("Unexpected end of JSON");
		}
		char c = s.charAt(pos);
		switch (c) {
		case '{': return readObject();
		case '[': return readArray();
		case '"': return readString();
		case 't': expectWord("true"); return Boolean.TRUE;
		case 'f': expectWord("false"); return Boolean.FALSE;
		case 'n': expectWord("null"); return null;
		default:
			if (c == '-' || Character.isDigit(c)) {
				return readNumber();
			}
			throw error("Unexpected character '" + c + "'");
		}
	}

	/**
	 * Reads an object starting at the current '{'.
	 *
	 * @return the object's properties, in order
	 */
	private Map<String, Object> readObject() {
		Map<String, Object> map = new LinkedHashMap<>();
		pos++;	// {
		skipSpaces();
		if (peek() == '}') { pos++; return map; }
		while (true) {
			skipSpaces();
			if (peek() != '"') {
				throw error("Expected a property name");
			}
			String key = readString();
			skipSpaces();
			expect(':');
			skipSpaces();
			map.put(key, readValue());
			skipSpaces();
			char c = next();
			if (c == '}') {
				return map;
			}
			if (c != ',') {
				throw error("Expected ',' or '}'");
			}
		}
	}

	/**
	 * Reads an array starting at the current '['.
	 *
	 * @return the array's items
	 */
	private List<Object> readArray() {
		List<Object> list = new ArrayList<>();
		pos++;	// [
		skipSpaces();
		if (peek() == ']') { pos++; return list; }
		while (true) {
			skipSpaces();
			list.add(readValue());
			skipSpaces();
			char c = next();
			if (c == ']') {
				return list;
			}
			if (c != ',') {
				throw error("Expected ',' or ']'");
			}
		}
	}

	/**
	 * Reads a string starting at the current quote, decoding escapes.
	 *
	 * @return the decoded string
	 */
	private String readString() {
		pos++;	// opening quote
		StringBuilder sb = new StringBuilder();
		while (true) {
			char c = next();
			if (c == '"') {
				return sb.toString();
			}
			if (c != '\\') { sb.append(c); continue; }
			char e = next();
			switch (e) {
			case '"': sb.append('"'); break;
			case '\\': sb.append('\\'); break;
			case '/': sb.append('/'); break;
			case 'b': sb.append('\b'); break;
			case 'f': sb.append('\f'); break;
			case 'n': sb.append('\n'); break;
			case 'r': sb.append('\r'); break;
			case 't': sb.append('\t'); break;
			case 'u':
				if (pos + 4 > s.length()) {
					throw error("Bad unicode escape");
				}
				sb.append((char) Integer.parseInt(s.substring(pos, pos + 4), 16));
				pos += 4;
				break;
			default: throw error("Bad escape '\\" + e + "'");
			}
		}
	}

	/**
	 * Reads a number at the current position.
	 *
	 * @return the number
	 */
	private Double readNumber() {
		int start = pos;
		while (pos < s.length() && "+-0123456789.eE".indexOf(s.charAt(pos)) >= 0) {
			pos++;
		}
		try {
			return Double.valueOf(s.substring(start, pos));
		} catch (NumberFormatException e) {
			throw error("Bad number");
		}
	}

	/**
	 * Reads an exact word such as true, false, or null.
	 *
	 * @param word	the word expected at the current position
	 */
	private void expectWord(String word) {
		if (!s.startsWith(word, pos)) {
			throw error("Expected " + word);
		}
		pos += word.length();
	}

	/**
	 * Reads one expected character.
	 *
	 * @param c	the character expected at the current position
	 */
	private void expect(char c) {
		if (next() != c) {
			throw error("Expected '" + c + "'");
		}
	}

	/**
	 * Looks at the current character without moving past it.
	 *
	 * @return the current character
	 */
	private char peek() {
		if (pos >= s.length()) {
			throw error("Unexpected end of JSON");
		}
		return s.charAt(pos);
	}

	/**
	 * Reads the current character and moves past it.
	 *
	 * @return the character that was read
	 */
	private char next() {
		char c = peek();
		pos++;
		return c;
	}

	/** Moves past any spaces, tabs, and line breaks. */
	private void skipSpaces() {
		while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) {
			pos++;
		}
	}

	/**
	 * Builds a parse error that says where in the text it happened.
	 *
	 * @param message	what went wrong
	 *
	 * @return the exception to throw
	 */
	private IllegalArgumentException error(String message) {
		return new IllegalArgumentException(message + " at position " + pos + ".");
	}
}
