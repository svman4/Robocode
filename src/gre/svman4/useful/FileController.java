/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package gre.svman4.useful;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.logging.Level;
import java.util.logging.Logger;
import robocode.AdvancedRobot;
import robocode.RobocodeFileOutputStream;

/**
 *
 * @author svman4
 */
public class FileController {

    private final String filename;
    private final AdvancedRobot _robot;

    public FileController(AdvancedRobot robot, String filename) {
        _robot = robot;
        this.filename = filename;
    } // end of constructor(AdvancedRobot,String)
    private BufferedReader reader = null;
    private PrintStream writer=null;
    public BufferedReader openFileForRead() {
        try {

            reader = new BufferedReader(new FileReader(_robot.getDataFile(filename)));
        } catch (IOException | NumberFormatException e) {
            return null;
        }
        return reader;
    } // end of readValueFromFile()

    public PrintStream openFileToWrite() {
        try {
            System.out.println(_robot.getDataFile(filename).getAbsolutePath());
            writer= new PrintStream(new RobocodeFileOutputStream(_robot.getDataFile(filename)));
        } catch (IOException ex) {
            Logger.getLogger(FileController.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        }
        return writer;
    } // end of openFileToWrite();
public void clearFile() {
    if (reader!=null) {
        try {
            reader.close();
        } catch (IOException ex) {
            Logger.getLogger(FileController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    if (writer==null ) { 
        try {
            writer= new PrintStream(new RobocodeFileOutputStream(_robot.getDataFile(filename)));
        } catch (IOException ex) {
            Logger.getLogger(FileController.class.getName()).log(Level.SEVERE, null, ex);
            return;
        }
    }
    writer.print("");
} // end of clearFile();
public void appendToFile(String text) { 
    if (reader!=null) {
        try {
            reader.close();
        } catch (IOException ex) {
            Logger.getLogger(FileController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    if (writer==null ) { 
        try {
            writer= new PrintStream(new RobocodeFileOutputStream(_robot.getDataFile(filename)));
        } catch (IOException ex) {
            Logger.getLogger(FileController.class.getName()).log(Level.SEVERE, null, ex);
            return;
        }
    }
    writer.append(text);
}
    public void close() {
        if (reader != null) {
            try {
                reader.close();
            } catch (IOException ex) {
                Logger.getLogger(FileController.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        if (writer!=null) {
            writer.close();
        }
    }

} // end of class FileController
