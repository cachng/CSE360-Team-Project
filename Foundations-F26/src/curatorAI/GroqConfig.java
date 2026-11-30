package curatorAI;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/*******
 * <p> Title: GroqConfig Class. </p>
 *
 * <p> Description: Where the Groq API key and model come from.  The key is looked up in this
 * order, so a teammate can use their own key without editing code:</p>
 * <ol>
 *   <li> the GROQ_API_KEY environment variable (Eclipse: Run Configurations &gt; Environment); </li>
 *   <li> the file ~/.cse360/groq_api_key.txt; </li>
 *   <li> the project key in {@link #PROJECT_KEY}. </li>
 * </ol>
 *
 * <p> To change the project key (for example after regenerating it at console.groq.com),
 * replace {@link #PROJECT_KEY}.  Without any key, the Curator's AI buttons show a message
 * saying that no key is set. </p>
 *
 * <p> Copyright: Cardin Nguyen © 2026 </p>
 *
 * @author Cardin Nguyen
 *
 * @version 1.00	2026-11-28 Initial version for the TP4 Curator epics
 */
public class GroqConfig {

	/** The team project's Groq API key (free tier). */
	public static final String PROJECT_KEY = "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";

	/**
	 * The Groq model used.  Groq no longer offers Llama 3.3 (llama-3.3-70b-versatile returns
	 * "model_not_found"), so this uses OpenAI's open-weight GPT-OSS 120B, the most capable
	 * general chat model available to this key on Groq.  To see the models a key can use,
	 * send GET https://api.groq.com/openai/v1/models with the key.
	 */
	public static final String MODEL = "openai/gpt-oss-120b";

	/** A short name for the model, shown to the Curator. */
	public static final String MODEL_NAME = "Groq GPT-OSS 120B";

	/** Groq's OpenAI-compatible chat completions endpoint. */
	public static final String ENDPOINT = "https://api.groq.com/openai/v1/chat/completions";

	/** Not used: this class only has static members. */
	private GroqConfig() {}

	/**
	 * <p> Method: getApiKey() </p>
	 * @return the first key found in the order above, or "" if there is none
	 */
	public static String getApiKey() {
		String env = System.getenv("GROQ_API_KEY");
		if (env != null && !env.isBlank()) {
			return env.trim();
		}
		try {
			Path file = Paths.get(System.getProperty("user.home"), ".cse360", "groq_api_key.txt");
			if (Files.exists(file)) {
				String fromFile = Files.readString(file).trim();
				if (!fromFile.isEmpty()) {
					return fromFile;
				}
			}
		} catch (Exception e) {
			// An unreadable file just means we move on to the project key
		}
		return PROJECT_KEY == null ? "" : PROJECT_KEY.trim();
	}
}
