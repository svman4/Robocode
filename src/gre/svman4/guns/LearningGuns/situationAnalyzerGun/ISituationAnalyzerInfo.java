package gre.svman4.guns.LearningGuns.situationAnalyzerGun;

public interface ISituationAnalyzerInfo {

	int getHistorySize();
 int historySize=400;
double distanceWeight = 100;
double velocityWeight=50;
double headingWeight=10;
int bestanglesSize=20;
double getDistanceWeight();
double getVelocityWeight();
double getHeadingWeight();
int getBestAnglesSize();

} // end of interface 
