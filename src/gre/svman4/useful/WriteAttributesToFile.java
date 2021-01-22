/**
 * 24 Δεκ 2020 - 10:37:17 μ.μ.
 * 
 */
package gre.svman4.useful;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import robocode.RobocodeFileWriter;

/**
 * @author Manos Gerakianakis
 *
 */
public class WriteAttributesToFile {

	/**
	 * @param info
	 * @param file
	 */
	public static void write(HashMap<String, Number> info, File file) {
		try {
			RobocodeFileWriter writer = new RobocodeFileWriter(file);

			for (String key : info.keySet()) {

				Number n = info.get(key);

				String valueString;
				if (n instanceof Double) {
					valueString = String.format("%.12f", n);
				} else {
					valueString = String.valueOf(n);
				}
				writer.append(key + "=" + valueString + "\n");
			}
			writer.close();
		} catch (IOException exc) {
			// TODO Auto-generated catch block
			exc.printStackTrace();
		}
	} // end of write
} // end of class WriteAttributesToFile
