package de.inrouder.fitrocket;

import org.junit.Test;
import static org.junit.Assert.*;

public class FitRocketPetRigTest {
    @Test public void interactionTargetsRemainInsideEveryPoseAndGrowthStage(){
        for(int stage=0;stage<5;stage++)for(FitRocketPetMotion.Pose pose:FitRocketPetMotion.Pose.values())for(int frame=0;frame<5;frame++){
            FitRocketPetRig.Head head=FitRocketPetRig.head(stage,pose,frame);
            assertTrue(head.x>0&&head.x<1);assertTrue(head.eyesY>0&&head.eyesY<1);
            assertTrue(head.width>0&&head.width<=1);assertTrue(Float.isFinite(head.angle));
        }
    }
    @Test public void eachWalkingFrameAndMoodUsesItsOwnMeasuredHeadPosition(){
        for(int stage=0;stage<5;stage++){
            java.util.Set<String> walking=new java.util.HashSet<>(),idle=new java.util.HashSet<>();
            for(int i=0;i<5;i++){FitRocketPetRig.Head h=FitRocketPetRig.head(stage,FitRocketPetMotion.Pose.IDLE,i);idle.add(h.x+":"+h.eyesY);assertTrue(h.x>0&&h.x<1&&h.eyesY>0&&h.eyesY<1);}
            for(int i=0;i<4;i++){FitRocketPetRig.Head h=FitRocketPetRig.head(stage,FitRocketPetMotion.Pose.WALK,i);walking.add(h.x+":"+h.eyesY);}
            assertEquals(4,walking.size());assertEquals(5,idle.size());
        }
    }

}
