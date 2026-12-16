public class Circle extends Shape{
    
    private float r;


    public Circle(float radius){
        super(Vector.zero());
        r = radius;
    }

    @Override
    public boolean isInside(Vector p){
        float pRad = (float)Math.sqrt(Math.pow(p.x(),2)+Math.pow(p.y(),2));
        return pRad <= r;
    }

    @Override 
    public float boundaryValue(Vector p){
        float pRad = (float)Math.sqrt(Math.pow(p.x(),2)+Math.pow(p.y(),2));
        return p.x()/pRad;
    }

    @Override 
    public Vector[] size(){
        return new Vector[] {Vector.zero()};
    }
}
