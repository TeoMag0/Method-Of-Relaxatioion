public abstract class Shape {

    private Vector loc;

    public Shape(Vector loc){
        this.loc = loc;
    }

    public abstract boolean isInside(Vector p);
    public abstract float boundaryValue(Vector p);
    public abstract Vector[] size();

    public Vector adjustToOffset(Vector p){
        return new Vector(p.x()-loc.x(),p.y()-loc.y(),p.z()-loc.z());
    }
}
