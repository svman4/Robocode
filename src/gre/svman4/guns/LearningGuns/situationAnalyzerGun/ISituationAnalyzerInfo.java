package gre.svman4.guns.LearningGuns.situationAnalyzerGun;

public interface ISituationAnalyzerInfo {

	int getHistorySize();
 int historySize=400;
double distanceWeight = 100;
double velocityWeight=50;
double deltaVelocityWeight = 20;
double deltaHeadingWeight = 15;
double headingWeight=10;
int bestanglesSize=10;

double getDistanceWeight();
double getVelocityWeight();
double getHeadingWeight();
int getBestAnglesSize();
double getDeltaVelocityWeight();
double getDeltaHeadingWeight();

} // end of interface 
