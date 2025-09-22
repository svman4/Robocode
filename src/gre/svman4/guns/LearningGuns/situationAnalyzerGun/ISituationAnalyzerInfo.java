package gre.svman4.guns.LearningGuns.situationAnalyzerGun;

public interface ISituationAnalyzerInfo {

	int getHistorySize();
 int historySize=1000;
 int bestSituationSize=20;
double distanceWeight = 400;
double velocityWeight=200;
double deltaVelocityWeight = 50;
double deltaHeadingWeight = 100;
double headingWeight=150;

double clusterTolerance=8;
double getDistanceWeight();
double getVelocityWeight();
double getHeadingWeight();
int getBestSituationSize();
double getDeltaVelocityWeight();
double getDeltaHeadingWeight();
double getClusterTolerance();

} // end of interface 
