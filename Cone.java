public class Cone extends Shape {
    //hold the relevant information for the cone
    /*
        takes in radius and cone angle
    */
   private float r, a, h;


   /*
    puts the cone where the middle of the circle is the origin
   */
    public Cone(float radius, float angle, Vector offset){
        super(offset);
        r = radius;
        a = angle;
        h = r/(float)Math.tan(a);
    }

    @Override
    public boolean isInside(Vector p){
        p = adjustToOffset(p);
        float crossSectionRadius = (h-p.z())*(float)Math.tan(a);
        float pRad = (float)Math.sqrt(Math.pow(p.x(),2)+Math.pow(p.y(),2));
        return (pRad < crossSectionRadius && crossSectionRadius <= r);
    }

    @Override 
    public float boundaryValue(Vector p){
        if(p.z() == 0){
            return 0;
        }else{
            return 1;
        }
    }

    public float height(){
        return h;
    }

    @Override 
    public Vector[] size(){
        return new Vector[] {Vector.zero()};
    }
    
}
