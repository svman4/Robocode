package gre.svman4.Battles;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import robocode.control.BattleSpecification;
import robocode.control.BattlefieldSpecification;
import robocode.control.RobocodeEngine;
import robocode.control.RobotSpecification;
import robocode.control.events.BattleAdaptor;
import robocode.control.events.BattleCompletedEvent;
import robocode.control.events.BattleErrorEvent;

public class battle {
	final static boolean ROBOCODE_VISIBLE = true;
    public static void main(String[] args) {

        // --- Battle Configuration --- //
        int numberOfRounds = 5; // Default value
        String myRobotName = ""; // To be loaded from XML
        List<String> opponents = new ArrayList<>();
        

        try {
            File configFile = new File("C:/svman4/Robocode/src/gre/svman4/Battles/battle-config.xml");
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(configFile);
            doc.getDocumentElement().normalize();

            // Read myRobot
            myRobotName = doc.getElementsByTagName("myRobot").item(0).getTextContent();

            // Read number of rounds
            numberOfRounds = Integer.parseInt(doc.getElementsByTagName("rounds").item(0).getTextContent());

            // Read opponents
            NodeList opponentNodes = doc.getElementsByTagName("opponent");
            for (int i = 0; i < opponentNodes.getLength(); i++) {
                Node node = opponentNodes.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    opponents.add(node.getTextContent());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            // If config fails to load, exit
            System.exit(1);
        }
        // --- End of Configuration --- //


        // Disable security manager
        System.setProperty("NOSECURITY", "true");
        
        RobocodeEngine engine = new RobocodeEngine(new java.io.File("C:/Robocode"));
        engine.addBattleListener(new BattleObserver());
        
		engine.setVisible(ROBOCODE_VISIBLE);

        RobotSpecification[] repo = engine.getLocalRepository();
        for (RobotSpecification rep:repo) {
        	System.out.println(rep.getName());
        }
        
        BattlefieldSpecification battlefield = new BattlefieldSpecification(800, 600);
        
        // Use the robot from the config file (add wildcard for repository search)
        String myRobotSpec = myRobotName + "*";

        // Run a battle between myRobot and each opponent from the config file
        for (String opponentName : opponents) {
            System.out.println("Next battle: " + myRobotName + " vs. " + opponentName);

            RobotSpecification[] selectedRobots = engine.getLocalRepository(myRobotSpec + "," + opponentName);
            BattleSpecification battleSpec = new BattleSpecification(numberOfRounds, battlefield, selectedRobots);

            engine.runBattle(battleSpec, true);
        }

        engine.close();
        System.exit(0);
    }
}

class BattleObserver extends BattleAdaptor {
    public void onBattleCompleted(BattleCompletedEvent e) {
        System.out.println("-- Battle has completed --");
        System.out.println("Battle results:");
        for (robocode.BattleResults result : e.getSortedResults()) {
            System.out.println("  " + result.getTeamLeaderName() + ": " + result.getScore());
        }
    }

    public void onBattleError(BattleErrorEvent e) {
        System.out.println("Err> " + e.getError());
    }
}
