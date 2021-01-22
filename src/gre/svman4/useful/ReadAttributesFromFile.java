/**
 * 24 Δεκ 2020 - 9:19:15 μ.μ.
 * 
 */
package gre.svman4.useful;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Scanner;
import robocode.AdvancedRobot;

/**
 * @author Manos Gerakianakis
 *
 */
public class ReadAttributesFromFile {

	/**
	 * 
	 * @param robot
	 * @param info
	 * @param filenameForRead
	 * @return True - Αν η ενημέρωση ολοκληρώθηκε επιτυχώς
	 */
	public static boolean read(	AdvancedRobot robot, HashMap<String, String> info,
															String filenameForRead) {

		File infofile = robot.getDataFile(filenameForRead);
		boolean successFlag = true;
		Scanner myReader = null;
		int lineReadCount = 0;
		try {
			System.out.println("Read data from " + infofile.getCanonicalPath());
			myReader = new Scanner(infofile);
			while (myReader.hasNextLine()) {
				String data = myReader.nextLine();
				if (data.isBlank() ||data.charAt(0)=='#') {
					continue;
				}
				lineReadCount++;
				
				String splited[] = data.split("=");
				if (splited.length != 2) {
					System.err.println("Splitting error on read file");
					successFlag = false;
					break;
				}
				info.put(splited[0], splited[1]);

			}
			myReader.close();
			if (lineReadCount <= 0) {
				successFlag = false;
			}
		} catch ( IOException exc) {
			successFlag = false;
		}
		return successFlag;
	} // end of read

} // end of class ReadAttributesFromFile
