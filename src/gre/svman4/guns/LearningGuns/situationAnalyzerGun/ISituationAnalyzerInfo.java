package gre.svman4.guns.LearningGuns.situationAnalyzerGun;

public interface ISituationAnalyzerInfo {

	int getHistorySize();
 int historySize=300;
double distanceWeight = 150;
double velocityWeight=50;
double deltaVelocityWeight = 20;
double deltaHeadingWeight = 100;
double headingWeight=10;
int bestanglesSize=10;
double clusterTolerance=8;
double getDistanceWeight();
double getVelocityWeight();
double getHeadingWeight();
int getBestAnglesSize();
double getDeltaVelocityWeight();
double getDeltaHeadingWeight();
double getClusterTolerance();

} // end of interface 
