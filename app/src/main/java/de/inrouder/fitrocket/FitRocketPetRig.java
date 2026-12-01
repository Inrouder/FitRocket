package de.inrouder.fitrocket;

/** Anatomical attachment slots relative to the visible sprite, shared by all outfits and movement frames. */
public final class FitRocketPetRig {
    // Slots measured on the visible PNG content: x, eye line, cranial width.
    private static final float[][][] IDLE={
        {{0.573f,0.229f,0.700f},{0.610f,0.377f,0.590f},{0.697f,0.324f,0.490f},{0.656f,0.315f,0.500f},{0.500f,0.237f,0.470f}},
        {{0.581f,0.278f,0.700f},{0.612f,0.401f,0.590f},{0.703f,0.364f,0.490f},{0.672f,0.323f,0.500f},{0.506f,0.211f,0.470f}},
        {{0.565f,0.281f,0.700f},{0.612f,0.321f,0.590f},{0.692f,0.315f,0.490f},{0.647f,0.352f,0.500f},{0.494f,0.195f,0.470f}},
        {{0.583f,0.311f,0.700f},{0.642f,0.481f,0.590f},{0.707f,0.388f,0.490f},{0.670f,0.404f,0.500f},{0.511f,0.273f,0.470f}},
        {{0.575f,0.294f,0.700f},{0.606f,0.420f,0.590f},{0.706f,0.385f,0.490f},{0.659f,0.364f,0.500f},{0.500f,0.217f,0.470f}}};
    private static final float[][][] WALK={
        {{0.641f,0.233f,0.660f},{0.697f,0.396f,0.550f},{0.744f,0.358f,0.440f},{0.744f,0.308f,0.440f},{0.710f,0.243f,0.480f}},
        {{0.619f,0.256f,0.660f},{0.688f,0.358f,0.550f},{0.711f,0.319f,0.440f},{0.759f,0.289f,0.440f},{0.690f,0.227f,0.480f}},
        {{0.633f,0.226f,0.660f},{0.710f,0.400f,0.550f},{0.744f,0.333f,0.440f},{0.740f,0.292f,0.440f},{0.694f,0.227f,0.480f}},
        {{0.616f,0.290f,0.660f},{0.678f,0.382f,0.550f},{0.717f,0.335f,0.440f},{0.742f,0.297f,0.440f},{0.696f,0.225f,0.480f}}};
    private static final float[][][] EAT={
        {{0.650f,0.331f,0.660f},{0.658f,0.525f,0.550f},{0.705f,0.579f,0.430f},{0.711f,0.575f,0.430f},{0.659f,0.467f,0.420f}},
        {{0.643f,0.328f,0.660f},{0.640f,0.542f,0.550f},{0.698f,0.544f,0.430f},{0.706f,0.530f,0.430f},{0.657f,0.393f,0.420f}}};
    private static final float[][][] POUNCE={
        {{0.600f,0.271f,0.690f},{0.636f,0.430f,0.560f},{0.716f,0.425f,0.420f},{0.735f,0.440f,0.400f},{0.633f,0.316f,0.410f}},
        {{0.596f,0.260f,0.660f},{0.684f,0.407f,0.550f},{0.729f,0.420f,0.400f},{0.700f,0.443f,0.360f},{0.645f,0.374f,0.350f}}};
    private static final float[][][] PETTED={
        {{0.577f,0.268f,0.690f},{0.655f,0.405f,0.580f},{0.699f,0.383f,0.480f},{0.705f,0.366f,0.470f},{0.558f,0.236f,0.460f}},
        {{0.586f,0.277f,0.640f},{0.636f,0.413f,0.560f},{0.712f,0.414f,0.470f},{0.749f,0.355f,0.430f},{0.689f,0.333f,0.430f}}};
    public static final class Head {
        public final float x,eyesY,width,angle;
        Head(float x,float eyesY,float width,float angle){this.x=x;this.eyesY=eyesY;this.width=width;this.angle=angle;}
    }
    public static final class Mount {
        public final float left,top,width,height,pivotX,pivotY,angle;
        public final boolean behind;
        Mount(float left,float top,float width,float height,float x,float y,float angle,boolean behind){
            this.left=left;this.top=top;this.width=width;this.height=height;this.pivotX=x;this.pivotY=y;this.angle=angle;this.behind=behind;
        }
    }
    private FitRocketPetRig(){}
    public static Head head(int stage,FitRocketPetMotion.Pose pose,int frame){
        if(stage<0||stage>4)throw new IllegalArgumentException("Unbekannte Entwicklungsstufe.");
        int phase=Math.floorMod(frame,2);float[] slot;float angle=0;
        switch(pose){
            case WALK:slot=WALK[Math.floorMod(frame,4)][stage];angle=phase==0?-4:-3;break;
            case EAT:slot=EAT[phase][stage];angle=phase==0?8:5;break;
            case POUNCE:slot=POUNCE[phase][stage];angle=phase==0?0:-4;break;
            case PETTED:slot=PETTED[phase][stage];angle=phase==0?-5:5;break;
            default:slot=IDLE[Math.floorMod(frame,5)][stage];break;
        }
        return new Head(slot[0],slot[1],slot[2],angle);
    }
    /** Ear headbands sit behind the face. Caps/crowns end above the eye line instead of covering it. */
    public static Mount mount(int stage,FitRocketPetMotion.Pose pose,int frame,String item,float bodyWidth,float bodyHeight,float itemAspect){
        if(bodyWidth<=0||bodyHeight<=0||!Float.isFinite(itemAspect)||itemAspect<=0)throw new IllegalArgumentException("Ungültige Pet-Proportionen.");
        int index=FitRocketPet.itemIndex(item);if(index<1||index>3)return null;
        Head head=head(stage,pose,frame);float cranialWidth=bodyWidth*head.width;
        float x=-bodyWidth/2+bodyWidth*head.x,eyes=-bodyHeight+bodyHeight*head.eyesY;
        boolean ears=index==1;float width=cranialWidth*(ears?2.10f:index==2?1.16f:1.02f),height=width/itemAspect;
        float forehead=eyes-cranialWidth*(ears?0.38f:index==2?0.18f:0.22f);
        float top=ears?forehead-height*0.20f:forehead-height;
        return new Mount(x-width/2,top,width,height,x,forehead,head.angle,ears);
    }
}
